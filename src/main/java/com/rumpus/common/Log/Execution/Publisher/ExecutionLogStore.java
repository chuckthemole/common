
package com.rumpus.common.Log.Execution.Publisher;

import java.util.Objects;

import com.rumpus.common.Log.CommonLogging;
import com.rumpus.common.Log.ICommonLogger;
import com.rumpus.common.Log.Execution.Dao.IExecutionLogDao;
import com.rumpus.common.Log.Execution.ExecutionLogEntry.ExecutionLogEntry;

/**
 * Persistence adapter for execution log entries.
 * 
 * Delegates persistence to {@link IExecutionLogDao}.
 *
 * This implementation is called by the execution log publisher's
 * background persistence worker, not by the original logging thread.
 *
 * @see IExecutionLogStore
 * @see IExecutionLogDao
 */
public class ExecutionLogStore implements IExecutionLogStore {

    private static final ICommonLogger LOGGER = CommonLogging.createLogger(ExecutionLogStore.class);

    // =========================================================================
    // Dependencies
    // =========================================================================

    private final IExecutionLogDao executionLogDao;

    // =========================================================================
    // Constructor
    // =========================================================================

    public ExecutionLogStore(IExecutionLogDao executionLogDao) {

        this.executionLogDao = Objects.requireNonNull(
                executionLogDao,
                "Execution log DAO must not be null.");
    }

    // =========================================================================
    // Persistence
    // =========================================================================

    /**
     * Persist an execution log entry.
     *
     * @param entry entry to persist
     */
    @Override
    public void save(ExecutionLogEntry entry) {

        Objects.requireNonNull(
                entry,
                "Execution log entry must not be null.");

        LOGGER.debugLevel(
                "Persisting execution log entry: " + entry.getId());

        this.executionLogDao.add(entry);

        LOGGER.debugLevel(
                "Execution log entry persisted: " + entry.getId());
    }
}
