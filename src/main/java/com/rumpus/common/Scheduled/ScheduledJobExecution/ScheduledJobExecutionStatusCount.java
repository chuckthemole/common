package com.rumpus.common.Scheduled.ScheduledJobExecution;

import java.util.Objects;

import com.rumpus.common.Scheduled.ScheduledJobExecution.ScheduledJobExecution.Status;

/**
 * Represents an aggregate execution count for a single status.
 */
public record ScheduledJobExecutionStatusCount(
        Status status,
        long count) {

    public ScheduledJobExecutionStatusCount {

        Objects.requireNonNull(status, "status cannot be null");

        if (count < 0) {
            throw new IllegalArgumentException("count cannot be negative");
        }
    }
}