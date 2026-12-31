package com.rumpus.common.Scheduled.JobHandler;

import java.time.Duration;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;

import com.rumpus.common.Log.CommonLogging;
import com.rumpus.common.Log.ICommonLogger;
import com.rumpus.common.Scheduled.ScheduledJob.ScheduledJob;
import com.rumpus.common.Scheduled.Service.IScheduledJobExecutionService;

public class ScheduledJobExecutionRecoveryHandler
        implements
            IScheduledJobHandler {

    private static final ICommonLogger LOGGER = CommonLogging.createLogger(
            ScheduledJobExecutionRecoveryHandler.class);

    private static final String PREFIX = "[ScheduledJobExecutionRecoveryHandler]";

    private static final String JOB_KEY = "scheduled-job-recovery-handler";
    private static final Duration STALE_THRESHOLD = Duration.ofMinutes(5);

    private final IScheduledJobExecutionService recoveryService;

    public ScheduledJobExecutionRecoveryHandler(
            IScheduledJobExecutionService recoveryService) {

        this.recoveryService = recoveryService;
    }

    @Override
    public String getJobKey() {
        return JOB_KEY;
    }

    @Override
    public Map<String, Object> execute(ScheduledJob job) throws Exception {

        Instant startedAt = Instant.now();

        LOGGER.infoLevel(
                PREFIX,
                "Starting scheduled execution recovery.");

        Map<String, Object> result = new LinkedHashMap<>();

        result.put("jobKey", job.getJobKey());
        result.put("startedAt", startedAt.toString());

        try {

            Map<String, Object> recoveryResults = this.recoveryService
                    .recoverStaleExecutions(STALE_THRESHOLD);

            result.putAll(recoveryResults);

            result.put("successful", true);
            result.put("completedAt", Instant.now().toString());

            LOGGER.infoLevel(
                    PREFIX,
                    "Scheduled execution recovery completed.");

            return result;

        } catch (Exception ex) {

            LOGGER.errorLevel(
                    PREFIX,
                    "Scheduled execution recovery failed: ",
                    ex.toString());

            throw ex;
        }
    }
}
