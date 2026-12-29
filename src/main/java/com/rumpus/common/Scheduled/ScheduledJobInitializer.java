package com.rumpus.common.Scheduled;

import java.util.List;

import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import com.rumpus.common.Config.Scheduled.ScheduledProperties;
import com.rumpus.common.Log.CommonLogging;
import com.rumpus.common.Log.ICommonLogger;
import com.rumpus.common.Scheduled.ScheduledJob.ScheduledJob;
import com.rumpus.common.Scheduled.Service.IScheduledJobService;

/**
 * Initializes scheduled jobs after the application has started.
 *
 * Loads persisted job configurations and registers them with
 * ScheduledJobScheduler when scheduled jobs are enabled.
 */
@Component
public class ScheduledJobInitializer {

    private static final ICommonLogger LOGGER = CommonLogging.createLogger(ScheduledJobInitializer.class);

    private final IScheduledJobService scheduledJobService;
    private final ScheduledJobScheduler scheduler;
    private final ScheduledProperties properties;

    public ScheduledJobInitializer(
            IScheduledJobService scheduledJobService,
            ScheduledJobScheduler scheduler,
            ScheduledProperties properties) {

        this.scheduledJobService = scheduledJobService;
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

            scheduler.refresh(jobs);

            LOGGER.infoLevel(
                    "Scheduled job initialization completed: {} jobs loaded",
                    String.valueOf(jobs.size()));

        } catch (Exception ex) {
            LOGGER.errorLevel(
                    "Failed to initialize scheduled jobs: {}",
                    ex.toString());
        }
    }
}