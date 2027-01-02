package com.rumpus.common.Controller.Logging;

import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

import org.springdoc.core.annotations.ParameterObject;

import com.rumpus.common.Log.Execution.DTO.ExecutionLogResponse;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

/**
 * REST API contract for retrieving scheduled job execution logs.
 *
 * Defines HTTP endpoints, request parameters, and OpenAPI documentation
 * for accessing historical execution log entries.
 *
 * Implementations are responsible for delegating requests to the
 * appropriate application services.
 */
@Tag(name = "Execution Logs", description = "Operations for retrieving scheduled job execution logs.")
@RequestMapping("/api/scheduled-jobs/executions")
public interface IExecutionLogController {

    // -------------------------------------------------------------------------
    // Execution Logs
    // -------------------------------------------------------------------------

    /**
     * Retrieves log entries associated with a scheduled job execution.
     *
     * Results are paginated and returned in chronological order.
     *
     * @param executionId
     *                    UUID of the scheduled job execution
     * @param pageable
     *                    pagination configuration
     * @return a page of execution log entries
     */
    @Operation(summary = "Retrieve execution logs", description = "Retrieves paginated log entries associated with a specific scheduled job execution.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Execution logs successfully retrieved.", content = @Content(mediaType = "application/json", schema = @Schema(implementation = Page.class))),
            @ApiResponse(responseCode = "400", description = "Invalid execution ID or pagination parameters.", content = @Content),
            @ApiResponse(responseCode = "500", description = "An unexpected server error occurred.", content = @Content)
    })
    @GetMapping("/{executionId}/logs")
    ResponseEntity<Page<ExecutionLogResponse>> getExecutionLogs(
            @Parameter(description = "UUID of the scheduled job execution.", required = true, in = ParameterIn.PATH, example = "550e8400-e29b-41d4-a716-446655440000") @PathVariable UUID executionId,

            @ParameterObject @PageableDefault(size = 100) Pageable pageable);
}