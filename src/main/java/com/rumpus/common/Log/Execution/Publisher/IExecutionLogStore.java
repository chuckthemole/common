package com.rumpus.common.Log.Execution.Publisher;

import com.rumpus.common.Log.Execution.ExecutionLogEntry.ExecutionLogEntry;

/**
 * Persistence boundary for execution log entries.
 *
 * Implementations should perform the actual database operation.
 * Calls are made by the publisher's background worker, never by the
 * original logging thread.
 */
public interface IExecutionLogStore {

    /**
     * Persists a single execution log entry.
     *
     * @param entry entry to persist
     */
    void save(ExecutionLogEntry entry);
}