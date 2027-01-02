package com.rumpus.common.Log.Execution.Dao;

import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.rumpus.common.Dao.IDao;
import com.rumpus.common.Log.Execution.ExecutionLogEntry.ExecutionLogEntry;

/**
 * DAO for persisting and retrieving scheduled execution log entries.
 *
 * Execution logs are append-only records. The primary query is retrieving
 * a paginated collection of log entries belonging to a specific execution.
 */
public interface IExecutionLogDao extends IDao<ExecutionLogEntry, UUID> {

    /**
     * Retrieves a page of log entries belonging to an execution.
     *
     * Results should be ordered chronologically, oldest first, so that
     * historical logs and live log streaming can be presented consistently.
     *
     * @param executionId the execution identifier
     * @param pageable    pagination and sorting configuration
     * @return a page of execution log entries
     */
    Page<ExecutionLogEntry> findAllByExecutionId(
            UUID executionId,
            Pageable pageable);
}