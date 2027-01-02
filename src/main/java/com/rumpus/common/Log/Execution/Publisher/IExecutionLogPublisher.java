package com.rumpus.common.Log.Execution.Publisher;

import com.rumpus.common.Log.Execution.ExecutionLogEntry.ExecutionLogEntry;

/**
 * Publishes execution log entries to asynchronous processing pipelines.
 *
 * Implementations must not perform blocking work on the calling thread.
 */
public interface IExecutionLogPublisher {

    /**
     * Attempts to enqueue an execution log entry.
     *
     * @param entry log entry to publish
     * @return true if accepted by both persistence and streaming queues;
     *         false if one or both queues rejected the entry
     */
    boolean publish(ExecutionLogEntry entry);
}