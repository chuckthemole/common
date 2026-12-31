package com.rumpus.common.Scheduled.ScheduledJobExecutor;

import java.util.UUID;

public interface IScheduledJobExecutionTracker {

    void register(UUID executionId, String jobKey);

    void unregister(UUID executionId);

    boolean isTracked(UUID executionId);

    boolean isTracked(UUID executionId, String jobKey);

    int getTrackedCount();
}
