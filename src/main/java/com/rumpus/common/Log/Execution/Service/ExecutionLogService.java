
package com.rumpus.common.Log.Execution.Service;

import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.rumpus.common.Log.CommonLogging;
import com.rumpus.common.Log.ICommonLogger;
import com.rumpus.common.Log.Execution.Dao.IExecutionLogDao;
import com.rumpus.common.Log.Execution.DTO.ExecutionLogResponse;
import com.rumpus.common.Log.Execution.ExecutionLogEntry.ExecutionLogEntry;

/**
 * Service implementation for retrieving execution log entries.
 *
 * Execution logs are append-only records. This service provides
 * read-only access to persisted execution logs.
 *
 * @see IExecutionLogService
 * @see IExecutionLogDao
 */
@Service
@Transactional(readOnly = true)
public class ExecutionLogService implements IExecutionLogService {

    private static final ICommonLogger LOGGER = CommonLogging.createLogger(ExecutionLogService.class);

    // =========================================================================
    // Dependencies
    // =========================================================================

    private final IExecutionLogDao executionLogDao;

    // =========================================================================
    // Constructor
    // =========================================================================

    public ExecutionLogService(IExecutionLogDao executionLogDao) {

        if (executionLogDao == null) {
            throw new IllegalArgumentException(
                    "Execution log DAO must not be null.");
        }

        this.executionLogDao = executionLogDao;
    }

    // =========================================================================
    // Queries
    // =========================================================================

    /**
     * Retrieve a paginated collection of execution logs as response DTOs.
     *
     * @param executionId execution UUID
     * @param pageable    pagination configuration
     * @return page of execution log responses
     */
    @Override
    public Page<ExecutionLogResponse> getExecutionLogs(
            UUID executionId,
            Pageable pageable) {

        LOGGER.infoLevel("ExecutionLogService::getExecutionLogs()");

        validateQuery(executionId, pageable);

        final Page<ExecutionLogEntry> entries = this.executionLogDao.findAllByExecutionId(
                executionId,
                pageable);

        LOGGER.debugLevel(
                "Execution log entries retrieved: "
                        + entries.getNumberOfElements()
                        + ", executionId="
                        + executionId);

        return entries.map(this::toResponse);
    }

    /**
     * Retrieve a paginated collection of execution logs as persistence models.
     *
     * Intended for internal application use.
     *
     * @param executionId execution UUID
     * @param pageable    pagination configuration
     * @return page of execution log models
     */
    @Override
    public Page<ExecutionLogEntry> getExecutionLogsAsModels(
            UUID executionId,
            Pageable pageable) {

        LOGGER.infoLevel(
                "ExecutionLogService::getExecutionLogsAsModels()");

        validateQuery(executionId, pageable);

        final Page<ExecutionLogEntry> entries = this.executionLogDao.findAllByExecutionId(
                executionId,
                pageable);

        LOGGER.debugLevel(
                "Execution log models retrieved: "
                        + entries.getNumberOfElements()
                        + ", executionId="
                        + executionId);

        return entries;
    }

    // =========================================================================
    // Mapping
    // =========================================================================

    /**
     * Convert an execution log persistence model into an API response DTO.
     *
     * @param entry execution log model
     * @return execution log response
     */
    private ExecutionLogResponse toResponse(ExecutionLogEntry entry) {

        if (entry == null) {
            throw new IllegalArgumentException(
                    "Execution log entry must not be null.");
        }

        return new ExecutionLogResponse(
                entry.getId(),
                entry.getExecutionId(),
                entry.getTimestamp(),
                entry.getLevel(),
                entry.getLoggerName(),
                entry.getThreadName(),
                entry.getMessage(),
                entry.getThrowable());
    }

    // =========================================================================
    // Validation
    // =========================================================================

    /**
     * Validate execution log query parameters.
     *
     * @param executionId execution UUID
     * @param pageable    pagination configuration
     */
    private void validateQuery(
            UUID executionId,
            Pageable pageable) {

        if (executionId == null) {
            throw new IllegalArgumentException(
                    "Execution ID must not be null.");
        }

        if (pageable == null) {
            throw new IllegalArgumentException(
                    "Pageable must not be null.");
        }
    }
}
