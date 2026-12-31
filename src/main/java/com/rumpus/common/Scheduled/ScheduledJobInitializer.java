package com.rumpus.common.Scheduled;

import java.time.Duration;
import java.util.List;
import java.util.Map;

import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;

import com.rumpus.common.Config.Scheduled.ScheduledProperties;
import com.rumpus.common.Log.CommonLogging;
import com.rumpus.common.Log.ICommonLogger;
import com.rumpus.common.Scheduled.ScheduledJob.ScheduledJob;
import com.rumpus.common.Scheduled.Service.IScheduledJobExecutionService;
import com.rumpus.common.Scheduled.Service.IScheduledJobService;

/**
 * Initializes scheduled jobs after the application has started.
 *
 * Loads persisted job configurations and registers them with
 * ScheduledJobScheduler when scheduled jobs are enabled.
 */
public class ScheduledJobInitializer {

    private static final ICommonLogger LOGGER = CommonLogging
            .createLogger(ScheduledJobInitializer.class);

    private static final Duration STALE_THRESHOLD = Duration.ofMinutes(5);

    private final IScheduledJobService scheduledJobService;
    private final IScheduledJobExecutionService scheduledJobExecutionService;
    private final ScheduledJobScheduler scheduler;
    private final ScheduledProperties properties;

    public ScheduledJobInitializer(
            IScheduledJobService scheduledJobService,
            IScheduledJobExecutionService scheduledJobExecutionService,
            ScheduledJobScheduler scheduler,
            ScheduledProperties properties) {

        this.scheduledJobService = scheduledJobService;
        this.scheduledJobExecutionService = scheduledJobExecutionService;
        this.scheduler = scheduler;
        this.properties = properties;
    }

    /**
     * Loads and registers enabled scheduled jobs after application startup.
     */
    @EventListener(ApplicationReadyEvent.class)
    public void initialize() {

        LOGGER.infoLevel("Initializing scheduled jobs");

        // Skip initialization when scheduled jobs are disabled.
        if (!properties.isEnabled()) {
            LOGGER.infoLevel("Scheduled jobs are disabled by configuration");
            return;
        }

        try {
            List<ScheduledJob> jobs = scheduledJobService.getEnabledJobsAsModels();

            LOGGER.infoLevel("Running scheduled execution recovery.");

            try {

                Map<String, Object> recoveryResult = this.scheduledJobExecutionService
                        .recoverStaleExecutions(STALE_THRESHOLD);

                LOGGER.infoLevel(
                        "Startup execution recovery completed: ",
                        recoveryResult.toString());

            } catch (Exception ex) {

                LOGGER.errorLevel(
                        "Startup execution recovery failed: ",
                        ex.toString());
            }

            scheduler.refresh(jobs);

            LOGGER.infoLevel(
                    "Scheduled job initialization completed: ",
                    String.valueOf(jobs.size()),
                    " jobs loaded");

        } catch (Exception ex) {
            LOGGER.errorLevel(
                    "Failed to initialize scheduled jobs: ",
                    ex.toString());
        }
    }
}
