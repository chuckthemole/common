package com.rumpus.common.Scheduled.ScheduledJobExecutor;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class ScheduledJobExecutionTracker
        implements
            IScheduledJobExecutionTracker {

    private final Map<UUID, String> trackedExecutions = new ConcurrentHashMap<>();

    @Override
    public void register(UUID executionId, String jobKey) {

        if (executionId == null || jobKey == null || jobKey.isBlank()) {
            throw new IllegalArgumentException(
                    "Execution ID and job key are required.");
        }

        String previous = this.trackedExecutions.putIfAbsent(
                executionId,
                jobKey);

        if (previous != null) {
            throw new IllegalStateException(
                    "Execution is already tracked: " + executionId);
        }
    }

    @Override
    public void unregister(UUID executionId) {

        if (executionId != null) {
            this.trackedExecutions.remove(executionId);
        }
    }

    @Override
    public boolean isTracked(UUID executionId) {

        return executionId != null
                && this.trackedExecutions.containsKey(executionId);
    }

    @Override
    public boolean isTracked(UUID executionId, String jobKey) {

        return executionId != null
                && jobKey != null
                && jobKey.equals(this.trackedExecutions.get(executionId));
    }

    @Override
    public int getTrackedCount() {
        return this.trackedExecutions.size();
    }
}
