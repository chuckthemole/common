package com.rumpus.common.Scheduled;

import jakarta.annotation.PreDestroy;

import org.springframework.scheduling.TaskScheduler;
import org.springframework.scheduling.support.CronTrigger;
import org.springframework.stereotype.Component;

import com.rumpus.common.Log.CommonLogging;
import com.rumpus.common.Log.ICommonLogger;

import java.util.Collection;
import java.util.Map;
import java.util.Set;
import java.util.TimeZone;
import java.time.ZoneId;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ScheduledFuture;

/**
 * Manages the registration and execution of configured scheduled jobs.
 *
 * This class is responsible for scheduling only. Actual job logic belongs in
 * individual ScheduledJobHandler implementations.
 *
 * Job configurations can be refreshed at runtime without restarting the
 * application.
 */
@Component
public class ScheduledJobScheduler {

    public static final ICommonLogger LOGGER = CommonLogging
            .createLogger(ScheduledJobScheduler.class);

    private static final String PREFIX = "[ScheduledJobScheduler]";

    // =========================================================================
    // Dependencies
    // =========================================================================

    private final TaskScheduler taskScheduler;

    private final JobHandlerRegistry handlerRegistry;

    private final ExecutionStore executionStore;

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
            JobHandlerRegistry handlerRegistry,
            ExecutionStore executionStore) {
        this.taskScheduler = taskScheduler;
        this.handlerRegistry = handlerRegistry;
        this.executionStore = executionStore;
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
        }

        try {
            ScheduledJobExecution execution = new ScheduledJobExecution(job);

            // Persist the execution before attempting to run it.
            try {
                executionStore.save(execution);
            } catch (Exception ex) {
                LOGGER.errorLevel(
                        "{} Could not persist execution start: {}",
                        PREFIX,
                        jobKey,
                        ex.toString());
                return;
            }

            try {
                ScheduledJobHandler handler = handlerRegistry.getHandler(jobKey);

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
                executionStore.update(execution);
            } catch (Exception ex) {
                LOGGER.errorLevel(
                        "{} Could not persist final execution state: {}",
                        PREFIX,
                        jobKey,
                        ex.toString());
            }

        } finally {
            if (acquiredExecutionLock) {
                runningJobs.remove(jobKey);
            }
        }
    }

    /**
     * Records an execution that was skipped because another execution of the same
     * job is still running.
     */
    private void recordSkippedExecution(
            ScheduledJob job,
            String reason) {
        ScheduledJobExecution execution = new ScheduledJobExecution(job);

        execution.markSkipped(reason);

        try {
            executionStore.save(execution);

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

    // =========================================================================
    // Contracts
    // =========================================================================

    /**
     * Contract implemented by individual scheduled jobs.
     *
     * Implementations should return a structured summary of their work.
     */
    @FunctionalInterface
    public interface ScheduledJobHandler {

        Map<String, Object> execute(ScheduledJob job) throws Exception;
    }

    /**
     * Resolves a job implementation using its stable jobKey.
     */
    public interface JobHandlerRegistry {

        ScheduledJobHandler getHandler(String jobKey);
    }

    /**
     * Persistence contract for execution history.
     *
     * The implementation will eventually use ScheduledJobExecutionDao.
     */
    public interface ExecutionStore {

        void save(ScheduledJobExecution execution);

        void update(ScheduledJobExecution execution);
    }
}
