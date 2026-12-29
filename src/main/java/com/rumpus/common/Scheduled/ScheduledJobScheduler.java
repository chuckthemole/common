package com.rumpus.common.Scheduled;

import jakarta.annotation.PreDestroy;

import org.springframework.scheduling.TaskScheduler;
import org.springframework.scheduling.support.CronTrigger;

import com.rumpus.common.Config.Scheduled.ScheduledProperties;
import com.rumpus.common.Log.CommonLogging;
import com.rumpus.common.Log.ICommonLogger;
import com.rumpus.common.Scheduled.ScheduledJob.ScheduleType;
import com.rumpus.common.Scheduled.ScheduledJob.ScheduledJob;
import com.rumpus.common.Scheduled.ScheduledJobExecution.ScheduledJobExecution;
import com.rumpus.common.Scheduled.Service.IScheduledJobExecutionService;

import java.util.Collection;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.TimeZone;
import java.time.ZoneId;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ScheduledFuture;

/**
 * Manages the registration and execution of configured scheduled jobs.
 *
 * This class is responsible for scheduling only. Actual job logic belongs in
 * individual IScheduledJobHandler implementations.
 *
 * Job configurations can be refreshed at runtime without restarting the
 * application.
 */
public class ScheduledJobScheduler {

    public static final ICommonLogger LOGGER = CommonLogging
            .createLogger(ScheduledJobScheduler.class);

    private static final String PREFIX = "[ScheduledJobScheduler]";

    // =========================================================================
    // Dependencies
    // =========================================================================

    private final TaskScheduler taskScheduler;

    private final ScheduledJobRegistry handlerRegistry;

    private final IScheduledJobExecutionService executionService;

    private final ScheduledProperties properties;

    // =========================================================================
    // State
    // =========================================================================

    /**
     * Currently registered scheduled tasks.
     *
     * Key: jobKey Value: Spring scheduled future
     */
    private final Map<String, ScheduledFuture<?>> scheduledJobs = new ConcurrentHashMap<>();

    /**
     * Jobs currently executing.
     *
     * Used to prevent overlapping executions when allowConcurrent is false.
     */
    private final Set<String> runningJobs = ConcurrentHashMap.newKeySet();

    // =========================================================================
    // Constructor
    // =========================================================================

    public ScheduledJobScheduler(
            TaskScheduler taskScheduler,
            ScheduledJobRegistry handlerRegistry,
            IScheduledJobExecutionService executionService,
            ScheduledProperties properties) {
        this.taskScheduler = taskScheduler;
        this.handlerRegistry = handlerRegistry;
        this.executionService = executionService;
        this.properties = properties;
    }

    // =========================================================================
    // Registration
    // =========================================================================

    /**
     * Replaces the currently registered schedules.
     *
     * Disabled jobs are ignored.
     *
     * This method should be called after loading job configurations from the
     * database and whenever scheduling configuration changes.
     */
    public synchronized void refresh(
            Collection<ScheduledJob> jobs) {
        LOGGER.infoLevel("{} Refreshing scheduled jobs", PREFIX);

        if (!properties.isEnabled()) {
            LOGGER.infoLevel("Scheduled jobs are disabled; skipping registration");
            return;
        }

        cancelAll();

        if (jobs == null || jobs.isEmpty()) {
            LOGGER.infoLevel("{} No scheduled jobs to register", PREFIX);
            return;
        }

        int registered = 0;

        for (ScheduledJob job : jobs) {
            if (job == null) {
                continue;
            }

            if (!job.isEnabled()) {
                LOGGER.debugLevel(
                        "{} Skipping disabled job: {}",
                        PREFIX,
                        job.getJobKey());

                continue;
            }

            try {
                register(job);
                registered++;

            } catch (Exception ex) {
                LOGGER.errorLevel(
                        "{} Failed to register job: {}",
                        PREFIX,
                        job.getJobKey(),
                        ex.toString());
            }
        }

        LOGGER.infoLevel(
                "{} Registered {} of {} configured jobs",
                PREFIX,
                String.valueOf(registered),
                String.valueOf(jobs.size()));
    }

    /**
     * Registers an individual job with Spring's TaskScheduler.
     */
    private void register(ScheduledJob job) {
        job.validate();

        if (job.getScheduleType() != ScheduleType.CRON) {
            throw new UnsupportedOperationException(
                    "Unsupported schedule type: " + job.getScheduleType());
        }

        if (scheduledJobs.containsKey(job.getJobKey())) {
            throw new IllegalStateException(
                    "Job is already registered: " + job.getJobKey());
        }

        // Validate the timezone before registering the trigger.
        ZoneId zoneId = ZoneId.of(job.getTimezone());

        CronTrigger trigger = new CronTrigger(
                job.getCronExpression(),
                TimeZone.getTimeZone(zoneId));

        ScheduledFuture<?> future = taskScheduler.schedule(
                () -> execute(job),
                trigger);

        if (future == null) {
            throw new IllegalStateException(
                    "Spring did not create a scheduled task for: "
                            + job.getJobKey());
        }

        scheduledJobs.put(job.getJobKey(), future);

        LOGGER.infoLevel(
                "{} Registered job '{}' with cron '{}' in timezone '{}'",
                PREFIX,
                job.getJobKey(),
                job.getCronExpression(),
                job.getTimezone());
    }

    /**
     * Replaces an existing scheduled job registration.
     *
     * Cancels the previous registration before registering
     * the updated job configuration.
     *
     * @param job updated scheduled job
     */
    public synchronized void update(ScheduledJob job) {
        Objects.requireNonNull(job, "Scheduled job cannot be null");

        String jobKey = job.getJobKey();

        LOGGER.infoLevel(
                "Updating scheduled job registration: {",
                jobKey, "}");

        // Cancel the previous registration.
        this.cancel(jobKey);

        // Only register enabled jobs.
        if (!job.isEnabled()) {
            LOGGER.infoLevel(
                    "Scheduled job is disabled; registration removed: {",
                    jobKey, "}");
            return;
        }

        // Register using the updated configuration.
        this.register(job);
    }

    // =========================================================================
    // Execution
    // =========================================================================

    /**
     * Executes a registered job and records its outcome.
     */
    private void execute(ScheduledJob job) {

        String jobKey = job.getJobKey();

        LOGGER.debugLevel("{} Triggered job: {}", PREFIX, jobKey);

        boolean acquiredExecutionLock = false;

        // Prevent overlapping executions when concurrency is disabled.
        if (!job.isAllowConcurrent()) {

            acquiredExecutionLock = runningJobs.add(jobKey);

            if (!acquiredExecutionLock) {

                LOGGER.warnLevel(
                        "{} Skipping overlapping execution: {}",
                        PREFIX,
                        jobKey);

                recordSkippedExecution(
                        job,
                        "Previous execution is still running");

                return;
            }

            LOGGER.debugLevel(
                    "{} Acquired execution lock for job: {}",
                    PREFIX,
                    jobKey);
        }

        try {

            ScheduledJobExecution execution = new ScheduledJobExecution(job);

            // Persist the initial execution state before running the handler.
            try {

                executionService.createExecution(execution);

                if (execution.getId() == null) {
                    throw new IllegalStateException(
                            "Execution was persisted without receiving an ID: "
                                    + jobKey);
                }

            } catch (Exception ex) {

                LOGGER.errorLevel(
                        "{} Could not persist execution start: {}",
                        PREFIX,
                        jobKey,
                        ex.toString());

                return;
            }

            // Execute the registered handler.
            try {

                IScheduledJobHandler handler = handlerRegistry.getHandler(jobKey);

                if (handler == null) {
                    throw new IllegalStateException(
                            "No handler registered for job: " + jobKey);
                }

                Map<String, Object> result = handler.execute(job);

                execution.markSuccess(result);

                LOGGER.infoLevel(
                        "{} Job completed successfully: {} ({} ms)",
                        PREFIX,
                        jobKey,
                        String.valueOf(execution.getDurationMs()));

            } catch (Exception ex) {

                execution.markFailed(ex);

                LOGGER.errorLevel(
                        "{} Job execution failed: {}",
                        PREFIX,
                        jobKey,
                        ex.toString());
            }

            // Persist the final execution state.
            try {

                executionService.updateExecution(execution);

            } catch (Exception ex) {

                LOGGER.errorLevel(
                        "{} Could not persist final execution state: {}",
                        PREFIX,
                        jobKey,
                        ex.toString());
            }

        } finally {

            // Always release the lock, including when persistence or execution fails.
            if (acquiredExecutionLock) {

                runningJobs.remove(jobKey);

                LOGGER.debugLevel(
                        "{} Released execution lock for job: {}",
                        PREFIX,
                        jobKey);
            }
        }
    }

    /**
     * Records an execution that was skipped because another execution of the same
     * job is still running.
     *
     * Skipped executions are persisted immediately in their final state.
     */
    private void recordSkippedExecution(
            ScheduledJob job,
            String reason) {

        ScheduledJobExecution execution = new ScheduledJobExecution(job);

        execution.markSkipped(reason);

        try {

            executionService.createExecution(execution);

            LOGGER.debugLevel(
                    "{} Recorded skipped execution for job: {}",
                    PREFIX,
                    job.getJobKey());

        } catch (Exception ex) {

            LOGGER.errorLevel(
                    "{} Failed to record skipped execution: {}",
                    PREFIX,
                    job.getJobKey(),
                    ex.toString());
        }
    }

    // =========================================================================
    // Cancellation
    // =========================================================================

    /**
     * Cancels all currently registered schedules.
     *
     * Existing executions are not interrupted.
     */
    public synchronized void cancelAll() {
        if (scheduledJobs.isEmpty()) {
            return;
        }

        LOGGER.infoLevel(
                "{} Cancelling {} scheduled jobs",
                PREFIX,
                String.valueOf(scheduledJobs.size()));

        scheduledJobs.forEach((jobKey, future) -> {
            if (future != null) {
                future.cancel(false);

                LOGGER.debugLevel(
                        "{} Cancelled scheduled job: {}",
                        PREFIX,
                        jobKey);
            }
        });

        scheduledJobs.clear();
    }

    /**
     * Cancels a single registered job.
     */
    public synchronized boolean cancel(String jobKey) {
        ScheduledFuture<?> future = scheduledJobs.remove(jobKey);

        if (future == null) {
            return false;
        }

        future.cancel(false);

        LOGGER.infoLevel(
                "{} Cancelled scheduled job: {}",
                PREFIX,
                jobKey);

        return true;
    }

    /**
     * Returns the number of currently registered schedules.
     */
    public int getRegisteredJobCount() {
        return scheduledJobs.size();
    }

    // =========================================================================
    // Shutdown
    // =========================================================================

    @PreDestroy
    public void shutdown() {
        LOGGER.infoLevel("{} Shutting down scheduler", PREFIX);
        cancelAll();
    }
}
