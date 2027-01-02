
package com.rumpus.common.Log.Execution.Service;

import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.rumpus.common.Log.Execution.DTO.ExecutionLogResponse;
import com.rumpus.common.Log.Execution.ExecutionLogEntry.ExecutionLogEntry;

/**
 * Service for retrieving execution log entries.
 *
 * Execution logs are append-only and are not created or modified
 * through this service.
 */
public interface IExecutionLogService {

    /**
     * Retrieve a paginated collection of execution logs.
     *
     * @param executionId execution UUID
     * @param pageable    pagination configuration
     * @return page of execution log responses
     */
    Page<ExecutionLogResponse> getExecutionLogs(
            UUID executionId,
            Pageable pageable);

    /**
     * Retrieve execution logs as persistence models.
     *
     * Intended for internal application use.
     *
     * @param executionId execution UUID
     * @param pageable    pagination configuration
     * @return page of execution log models
     */
    Page<ExecutionLogEntry> getExecutionLogsAsModels(
            UUID executionId,
            Pageable pageable);
}
