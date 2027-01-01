package com.rumpus.common.Scheduled.JobHandler;

import java.util.EnumMap;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

import com.rumpus.common.Log.CommonLogging;
import com.rumpus.common.Log.ICommonLogger;
import com.rumpus.common.Scheduled.ScheduledJob.ScheduledJob;
import com.rumpus.common.Scheduled.ScheduledJobExecution.ScheduledJobExecution.Status;
import com.rumpus.common.Scheduled.Service.IScheduledJobExecutionService;

public class ScheduledJobExecutionCleanupHandler implements IScheduledJobHandler {

    private static final ICommonLogger LOGGER = CommonLogging.createLogger(
            ScheduledJobExecutionCleanupHandler.class);

    private static final String PREFIX = "[ScheduledJobExecutionCleanupHandler]";

    private static final String JOB_KEY = "scheduled-job-execution-cleanup";

    private static final int DEFAULT_BATCH_SIZE = 500;

    private static final Map<Status, Integer> DEFAULT_RETENTION_DAYS = Map.of(
            Status.SUCCESS, 30,
            Status.FAILED, 90,
            Status.SKIPPED, 30,
            Status.CANCELLED, 30);

    private final IScheduledJobExecutionService executionService;

    public ScheduledJobExecutionCleanupHandler(
            IScheduledJobExecutionService executionService) {

        this.executionService = Objects.requireNonNull(
                executionService,
                "executionService cannot be null");
    }

    @Override
    public String getJobKey() {
        return ScheduledJobExecutionCleanupHandler.JOB_KEY;
    }

    @Override
    public Map<String, Object> execute(ScheduledJob job) throws Exception {

        Objects.requireNonNull(job, "job cannot be null");

        LOGGER.infoLevel(
                PREFIX + " Starting scheduled execution cleanup for job: ",
                job.getJobKey());

        Map<String, Object> properties = job.getConfig();

        Map<Status, Integer> retentionDays = this.getRetentionDays(properties);

        int batchSize = this.getBatchSize(properties);

        LOGGER.debugLevel(
                PREFIX + " Cleanup configuration. Retention: ",
                retentionDays.toString(),
                ", Batch size: ",
                String.valueOf(batchSize));

        Map<Status, Integer> deletedCounts = this.executionService.deleteExpired(
                retentionDays,
                batchSize);

        int totalDeleted = deletedCounts.values()
                .stream()
                .mapToInt(Integer::intValue)
                .sum();

        Map<String, Object> result = new HashMap<>();

        result.put("jobKey", JOB_KEY);
        result.put("totalDeleted", totalDeleted);
        result.put("batchSize", batchSize);
        result.put("deletedByStatus", this.toStatusMap(deletedCounts));
        result.put("retentionDays", this.toStatusMap(retentionDays));

        LOGGER.infoLevel(
                PREFIX + " Cleanup completed. Total executions deleted: ",
                String.valueOf(totalDeleted));

        return result;
    }

    /**
     * Reads retention settings from the scheduled job properties.
     * Falls back to defaults when no retention configuration is provided.
     */
    private Map<Status, Integer> getRetentionDays(
            Map<String, Object> properties) {

        Map<Status, Integer> retentionDays = new EnumMap<>(Status.class);

        // Start with defaults.
        retentionDays.putAll(DEFAULT_RETENTION_DAYS);

        if (properties == null || !properties.containsKey("retentionDays")) {
            return retentionDays;
        }

        Object configuredRetention = properties.get("retentionDays");

        if (!(configuredRetention instanceof Map<?, ?> configuredMap)) {
            throw new IllegalArgumentException(
                    "Job property 'retentionDays' must be a JSON object.");
        }

        for (Map.Entry<?, ?> entry : configuredMap.entrySet()) {

            if (!(entry.getKey() instanceof String statusName)) {
                throw new IllegalArgumentException(
                        "Retention status keys must be strings.");
            }

            Status status;

            try {
                status = Status.valueOf(statusName.toUpperCase());
            } catch (IllegalArgumentException e) {
                throw new IllegalArgumentException(
                        "Unknown execution status in retentionDays: " + statusName,
                        e);
            }

            if (!(entry.getValue() instanceof Number days)) {
                throw new IllegalArgumentException(
                        "Retention days must be numeric for status: " + statusName);
            }

            int retention = days.intValue();

            if (retention < 0 || days.doubleValue() != retention) {
                throw new IllegalArgumentException(
                        "Retention days must be a non-negative integer for status: "
                                + statusName);
            }

            retentionDays.put(status, retention);
        }

        return retentionDays;
    }

    /**
     * Reads the configured batch size or uses the default.
     */
    private int getBatchSize(Map<String, Object> properties) {

        if (properties == null || !properties.containsKey("batchSize")) {
            return DEFAULT_BATCH_SIZE;
        }

        Object configuredBatchSize = properties.get("batchSize");

        if (!(configuredBatchSize instanceof Number batchSize)) {
            throw new IllegalArgumentException(
                    "Job property 'batchSize' must be numeric.");
        }

        int value = batchSize.intValue();

        if (value <= 0 || batchSize.doubleValue() != value) {
            throw new IllegalArgumentException(
                    "Job property 'batchSize' must be a positive integer.");
        }

        return value;
    }

    /**
     * Converts enum-keyed results into string-keyed maps suitable for JSON
     * serialization and execution result storage.
     */
    private Map<String, Integer> toStatusMap(Map<Status, Integer> counts) {

        Map<String, Integer> result = new HashMap<>();

        for (Map.Entry<Status, Integer> entry : counts.entrySet()) {
            result.put(entry.getKey().name(), entry.getValue());
        }

        return result;
    }
}