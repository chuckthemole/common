package com.rumpus.common.Controller.Logging;

import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

import com.rumpus.common.Log.CommonLogging;
import com.rumpus.common.Log.ICommonLogger;
import com.rumpus.common.Log.Execution.DTO.ExecutionLogResponse;
import com.rumpus.common.Log.Execution.Service.IExecutionLogService;

/**
 * REST controller implementation for retrieving scheduled job execution logs.
 *
 * Delegates execution log retrieval to the execution log service.
 */
@RestController
public class ExecutionLogController implements IExecutionLogController {

    private static final ICommonLogger LOGGER = CommonLogging.createLogger(ExecutionLogController.class);

    private final IExecutionLogService executionLogService;

    /**
     * Creates the execution log controller.
     *
     * @param executionLogService
     *                            execution log application service
     */
    public ExecutionLogController(
            IExecutionLogService executionLogService) {
        if (executionLogService == null) {
            throw new IllegalArgumentException(
                    "Execution log service cannot be null.");
        }

        this.executionLogService = executionLogService;
    }

    // -------------------------------------------------------------------------
    // Execution Logs
    // -------------------------------------------------------------------------

    /**
     * Retrieves paginated log entries for a scheduled job execution.
     *
     * @param executionId
     *                    scheduled job execution UUID
     * @param pageable
     *                    pagination configuration
     * @return a page of execution log responses
     */
    @Override
    public ResponseEntity<Page<ExecutionLogResponse>> getExecutionLogs(
            UUID executionId,
            Pageable pageable) {
        LOGGER.infoLevel(
                "Retrieving execution logs.");

        LOGGER.debugLevel(
                "Execution ID: " + executionId);

        final Page<ExecutionLogResponse> response = this.executionLogService.getExecutionLogs(
                executionId,
                pageable);

        LOGGER.infoLevel(
                "Successfully retrieved execution logs.");

        LOGGER.debugLevel(
                "Retrieved " + response.getNumberOfElements()
                        + " execution log entries.");

        return ResponseEntity.ok(response);
    }
}