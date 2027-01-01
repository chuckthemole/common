package com.rumpus.common.Scheduled.DTO;

import java.util.Map;

import com.rumpus.common.Scheduled.ScheduledJobExecution.ScheduledJobExecution.Status;

/**
 * Aggregate statistics for scheduled job executions.
 */
public class ScheduledJobExecutionStatisticsResponse {

    private final long total;
    private final Map<Status, Long> statusCounts;
    private final long unresolved;
    private final long completed;

    public ScheduledJobExecutionStatisticsResponse(
            long total,
            Map<Status, Long> statusCounts,
            long unresolved,
            long completed) {

        this.total = total;
        this.statusCounts = statusCounts;
        this.unresolved = unresolved;
        this.completed = completed;
    }

    public long getTotal() {
        return total;
    }

    public Map<Status, Long> getStatusCounts() {
        return statusCounts;
    }

    public long getUnresolved() {
        return unresolved;
    }

    public long getCompleted() {
        return completed;
    }
}