
package com.rumpus.common.Controller.Scheduled;

import java.util.List;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.rumpus.common.Scheduled.DTO.ScheduledJobCreateRequest;
import com.rumpus.common.Scheduled.DTO.ScheduledJobExecutionCreateRequest;
import com.rumpus.common.Scheduled.DTO.ScheduledJobResponse;
import com.rumpus.common.Scheduled.DTO.ScheduledJobUpdateRequest;
import com.rumpus.common.Scheduled.ScheduledJobExecution.ScheduledJobExecution.Status;
import com.rumpus.common.Scheduled.DTO.ScheduledJobExecutionResponse;
import com.rumpus.common.Scheduled.DTO.ScheduledJobExecutionStatisticsResponse;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

import jakarta.validation.Valid;

import org.springdoc.core.annotations.ParameterObject;

/**
 * REST API contract for managing scheduled jobs and their executions.
 *
 * Defines HTTP endpoints, request parameters, validation, and OpenAPI
 * documentation for scheduled job management and execution monitoring.
 *
 * Implementations are responsible for delegating requests to the appropriate
 * application services.
 */
@Tag(name = "Scheduled Jobs", description = "Operations for managing scheduled jobs and monitoring their executions.")
@RequestMapping("/api/scheduled-jobs")
public interface IScheduledJobController {

    // -------------------------------------------------------------------------
    // Scheduled Jobs
    // -------------------------------------------------------------------------

    /**
     * Creates a new scheduled job.
     *
     * @param request
     *                scheduled job creation request
     * @return the created scheduled job
     */
    @Operation(summary = "Create a scheduled job", description = "Registers a new scheduled job and returns the created resource.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Scheduled job successfully created.", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ScheduledJobResponse.class))),
            @ApiResponse(responseCode = "400", description = "Invalid scheduled job data.", content = @Content),
            @ApiResponse(responseCode = "409", description = "A scheduled job with the same job key already exists.", content = @Content),
            @ApiResponse(responseCode = "500", description = "An unexpected server error occurred.", content = @Content)
    })
    @PostMapping
    ResponseEntity<ScheduledJobResponse> createJob(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(description = "Scheduled job details to create.", required = true, content = @Content(schema = @Schema(implementation = ScheduledJobCreateRequest.class))) @Valid @RequestBody ScheduledJobCreateRequest request);

    /**
     * Retrieves scheduled jobs using pagination and sorting.
     *
     * @param pageable
     *                 pagination and sorting configuration
     * @return a page of scheduled job responses
     */
    @Operation(summary = "Retrieve scheduled jobs", description = "Retrieves scheduled jobs using pagination and sorting.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Scheduled jobs successfully retrieved.", content = @Content(mediaType = "application/json", schema = @Schema(implementation = Page.class))),
            @ApiResponse(responseCode = "400", description = "Invalid pagination or sorting parameters.", content = @Content),
            @ApiResponse(responseCode = "500", description = "An unexpected server error occurred.", content = @Content)
    })
    @GetMapping
    ResponseEntity<Page<ScheduledJobResponse>> getAllJobs(
            @ParameterObject @PageableDefault(size = 50, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable);

    /**
     * Retrieves a scheduled job by its UUID.
     *
     * @param id
     *           scheduled job UUID
     * @return the requested scheduled job
     */
    @Operation(summary = "Retrieve a scheduled job", description = "Retrieves a scheduled job using its UUID.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Scheduled job successfully retrieved.", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ScheduledJobResponse.class))),
            @ApiResponse(responseCode = "400", description = "Invalid scheduled job ID.", content = @Content),
            @ApiResponse(responseCode = "404", description = "Scheduled job not found.", content = @Content),
            @ApiResponse(responseCode = "500", description = "An unexpected server error occurred.", content = @Content)
    })
    @GetMapping("/{id}")
    ResponseEntity<ScheduledJobResponse> getJobById(
            @Parameter(description = "UUID of the scheduled job.", required = true, in = ParameterIn.PATH, example = "550e8400-e29b-41d4-a716-446655440000") @PathVariable UUID id);

    /**
     * Retrieves a scheduled job using its application-level job key.
     *
     * @param jobKey
     *               stable scheduled job identifier
     * @return the requested scheduled job
     */
    @Operation(summary = "Retrieve a scheduled job by job key", description = "Retrieves a scheduled job using its unique application-level job key.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Scheduled job successfully retrieved.", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ScheduledJobResponse.class))),
            @ApiResponse(responseCode = "404", description = "Scheduled job not found.", content = @Content),
            @ApiResponse(responseCode = "500", description = "An unexpected server error occurred.", content = @Content)
    })
    @GetMapping("/key/{jobKey}")
    ResponseEntity<ScheduledJobResponse> getJobByJobKey(
            @Parameter(description = "Stable application-level job key.", required = true, in = ParameterIn.PATH, example = "event-log-archive") @PathVariable String jobKey);

    /**
     * Updates mutable properties of an existing scheduled job.
     *
     * @param id
     *                scheduled job UUID
     * @param request
     *                scheduled job update request
     * @return the updated scheduled job
     */
    @Operation(summary = "Update a scheduled job", description = "Partially updates the mutable properties of an existing scheduled job.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Scheduled job successfully updated.", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ScheduledJobResponse.class))),
            @ApiResponse(responseCode = "400", description = "Invalid scheduled job update data.", content = @Content),
            @ApiResponse(responseCode = "404", description = "Scheduled job not found.", content = @Content),
            @ApiResponse(responseCode = "500", description = "An unexpected server error occurred.", content = @Content)
    })
    @PatchMapping("/{id}")
    ResponseEntity<ScheduledJobResponse> updateJob(
            @Parameter(description = "UUID of the scheduled job to update.", required = true, in = ParameterIn.PATH) @PathVariable UUID id,

            @io.swagger.v3.oas.annotations.parameters.RequestBody(description = "Mutable scheduled job properties to update.", required = true, content = @Content(schema = @Schema(implementation = ScheduledJobUpdateRequest.class))) @Valid @RequestBody ScheduledJobUpdateRequest request);

    /**
     * Enables or disables a scheduled job.
     *
     * @param id
     *                scheduled job UUID
     * @param enabled
     *                whether the job should be enabled
     * @return the updated scheduled job
     */
    @Operation(summary = "Enable or disable a scheduled job", description = "Changes whether a scheduled job is eligible for execution.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Scheduled job enabled state successfully updated.", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ScheduledJobResponse.class))),
            @ApiResponse(responseCode = "400", description = "Invalid scheduled job ID or enabled value.", content = @Content),
            @ApiResponse(responseCode = "404", description = "Scheduled job not found.", content = @Content),
            @ApiResponse(responseCode = "500", description = "An unexpected server error occurred.", content = @Content)
    })
    @PatchMapping("/{id}/enabled")
    ResponseEntity<ScheduledJobResponse> setJobEnabled(
            @Parameter(description = "UUID of the scheduled job.", required = true, in = ParameterIn.PATH) @PathVariable UUID id,

            @Parameter(description = "Whether the scheduled job should be enabled.", required = true, in = ParameterIn.QUERY, example = "true") @RequestParam boolean enabled);

    /**
     * Deletes a scheduled job.
     *
     * @param id
     *           scheduled job UUID
     * @return HTTP 204 if deleted
     */
    @Operation(summary = "Delete a scheduled job", description = "Deletes a scheduled job using its UUID.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Scheduled job successfully deleted.", content = @Content),
            @ApiResponse(responseCode = "404", description = "Scheduled job not found.", content = @Content),
            @ApiResponse(responseCode = "500", description = "An unexpected server error occurred.", content = @Content)
    })
    @DeleteMapping("/{id}")
    ResponseEntity<Void> deleteJob(
            @Parameter(description = "UUID of the scheduled job.", required = true, in = ParameterIn.PATH) @PathVariable UUID id);

    // -------------------------------------------------------------------------
    // Scheduled Job Executions
    // -------------------------------------------------------------------------

    /**
     * Administratively creates a scheduled job execution.
     *
     * Intended for administrative operations, testing, and manual execution
     * management. This endpoint creates an execution record associated with the
     * scheduled job identified in the request. It does not itself execute the job's
     * underlying task.
     *
     * Normal execution records should be created by the scheduler when a scheduled
     * job is triggered.
     *
     * @param request
     *                execution creation request
     * @return the newly created scheduled job execution
     */
    @Operation(summary = "Administratively create a scheduled job execution", description = "Creates a scheduled job execution record for an existing job. "
            + "This endpoint is intended for administrative operations and testing. "
            + "It does not trigger the underlying scheduled task; normal execution "
            + "records are created by the scheduler.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Scheduled job execution successfully created.", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ScheduledJobExecutionResponse.class))),
            @ApiResponse(responseCode = "400", description = "Invalid scheduled job execution data.", content = @Content),
            @ApiResponse(responseCode = "404", description = "Scheduled job not found.", content = @Content),
            @ApiResponse(responseCode = "500", description = "An unexpected server error occurred.", content = @Content)
    })
    @PostMapping("/executions")
    ResponseEntity<ScheduledJobExecutionResponse> createExecution(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(description = "Execution details to create administratively.", required = true, content = @Content(schema = @Schema(implementation = ScheduledJobExecutionCreateRequest.class))) @Valid @RequestBody ScheduledJobExecutionCreateRequest request);

    /**
     *
     * @param jobId
     * @return the newly created scheduled job execution
     */
    @Operation(summary = "Run a scheduled job", description = "Manually triggers a scheduled job immediately.")
    @ApiResponses({
            @ApiResponse(responseCode = "202", description = "Job execution accepted."),
            @ApiResponse(responseCode = "404", description = "Scheduled job not found."),
            @ApiResponse(responseCode = "409", description = "Job cannot currently be executed."),
            @ApiResponse(responseCode = "500", description = "Unexpected server error.")
    })
    @PostMapping("/{jobId}/run")
    ResponseEntity<ScheduledJobExecutionResponse> runJob(@PathVariable UUID jobId);

    /**
     *
     * @param executionId
     * @return the execution response
     */
    @Operation(summary = "Cancel a scheduled job execution", description = "Requests cancellation of a currently running job execution.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Cancellation request accepted."),
            @ApiResponse(responseCode = "404", description = "Execution not found."),
            @ApiResponse(responseCode = "409", description = "Execution cannot be cancelled.")
    })
    @PostMapping("/executions/{executionId}/cancel")
    ResponseEntity<ScheduledJobExecutionResponse> cancelExecution(@PathVariable UUID executionId);

    /**
     * Retrieves scheduled job executions using pagination and sorting.
     *
     * @param status
     *                 filter executions by status
     * @param pageable
     *                 pagination and sorting configuration
     * @return a page of scheduled job executions
     */
    @Operation(summary = "Retrieve all scheduled job executions", description = "Retrieves scheduled job execution history using pagination and sorting.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Scheduled job executions successfully retrieved."),
            @ApiResponse(responseCode = "400", description = "Invalid pagination or sorting parameters."),
            @ApiResponse(responseCode = "500", description = "An unexpected server error occurred.")
    })
    @GetMapping("/executions")
    ResponseEntity<Page<ScheduledJobExecutionResponse>> getAllExecutions(
            @Parameter(description = "Filter executions by status.", required = false, in = ParameterIn.QUERY) @RequestParam(required = false) Status status,
            @ParameterObject @PageableDefault(size = 50, sort = "startedAt", direction = Sort.Direction.DESC) Pageable pageable);

    /**
     * Retrieves execution history for a scheduled job.
     *
     * @param jobId
     *              scheduled job UUID
     * @return executions associated with the scheduled job
     */
    @Operation(summary = "Retrieve scheduled job executions", description = "Retrieves execution history associated with a specific scheduled job.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Scheduled job executions successfully retrieved.", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ScheduledJobExecutionResponse.class))),
            @ApiResponse(responseCode = "404", description = "Scheduled job not found.", content = @Content),
            @ApiResponse(responseCode = "500", description = "An unexpected server error occurred.", content = @Content)
    })
    @GetMapping("/{jobId}/executions")
    ResponseEntity<List<ScheduledJobExecutionResponse>> getExecutionsByJobId(
            @Parameter(description = "UUID of the scheduled job.", required = true, in = ParameterIn.PATH) @PathVariable UUID jobId);

    /**
     * Retrieves executions matching a particular status.
     *
     * @param status
     *               execution status
     * @return matching executions
     */
    @Operation(summary = "Retrieve executions by status", description = "Retrieves scheduled job executions matching the specified execution status.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Matching executions successfully retrieved.", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ScheduledJobExecutionResponse.class))),
            @ApiResponse(responseCode = "400", description = "Invalid execution status.", content = @Content),
            @ApiResponse(responseCode = "500", description = "An unexpected server error occurred.", content = @Content)
    })
    @GetMapping("/executions/status/{status}")
    ResponseEntity<List<ScheduledJobExecutionResponse>> getExecutionsByStatus(
            @Parameter(description = "Execution status.", required = true, in = ParameterIn.PATH) @PathVariable Status status);

    /**
     * Retrieves all currently running executions.
     *
     * @return currently running executions
     */
    @Operation(summary = "Retrieve running executions", description = "Retrieves all scheduled job executions that are currently running.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Running executions successfully retrieved.", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ScheduledJobExecutionResponse.class))),
            @ApiResponse(responseCode = "500", description = "An unexpected server error occurred.", content = @Content)
    })
    @GetMapping("/executions/running")
    ResponseEntity<List<ScheduledJobExecutionResponse>> getRunningExecutions();

    /**
     * Retrieves a scheduled job execution by its UUID.
     *
     * @param executionId
     *                    execution UUID
     * @return the requested execution
     */
    @Operation(summary = "Retrieve a scheduled job execution", description = "Retrieves an individual scheduled job execution using its UUID.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Execution successfully retrieved.", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ScheduledJobExecutionResponse.class))),
            @ApiResponse(responseCode = "404", description = "Execution not found.", content = @Content),
            @ApiResponse(responseCode = "500", description = "An unexpected server error occurred.", content = @Content)
    })
    @GetMapping("/executions/{executionId}")
    ResponseEntity<ScheduledJobExecutionResponse> getExecutionById(
            @Parameter(description = "UUID of the execution.", required = true, in = ParameterIn.PATH) @PathVariable UUID executionId);

    /**
     * Retrieves aggregate statistics for scheduled job executions.
     *
     * Statistics are calculated across all execution records and are independent
     * of pagination used by the execution history endpoint.
     *
     * @return aggregate execution statistics
     */
    @Operation(summary = "Retrieve scheduled job execution statistics", description = "Retrieves aggregate counts for all scheduled job executions, "
            + "including counts grouped by execution status, unresolved executions, "
            + "and completed executions.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Execution statistics successfully retrieved.", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ScheduledJobExecutionStatisticsResponse.class))),
            @ApiResponse(responseCode = "500", description = "An unexpected server error occurred.", content = @Content)
    })
    @GetMapping("/executions/statistics")
    ResponseEntity<ScheduledJobExecutionStatisticsResponse> getExecutionStatistics();
}
