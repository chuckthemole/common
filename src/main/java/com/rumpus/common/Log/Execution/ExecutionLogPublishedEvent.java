package com.rumpus.common.Log.Execution;

import java.util.Objects;

import com.rumpus.common.Log.Execution.ExecutionLogEntry.ExecutionLogEntry;

/**
 * Application event indicating that an execution log entry is available
 * for live subscribers.
 */
public record ExecutionLogPublishedEvent(
        ExecutionLogEntry entry) {
    public ExecutionLogPublishedEvent {
        Objects.requireNonNull(entry, "Execution log entry cannot be null.");
    }
}