package com.rumpus.common.Scheduled.Service;

import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.rumpus.common.Scheduled.DTO.ScheduledJobExecutionCreateRequest;
import com.rumpus.common.Scheduled.DTO.ScheduledJobExecutionResponse;
import com.rumpus.common.Scheduled.DTO.ScheduledJobExecutionStatisticsResponse;
import com.rumpus.common.Scheduled.DTO.ScheduledJobExecutionUpdateRequest;
import com.rumpus.common.Scheduled.ScheduledJob.ScheduledJob;
import com.rumpus.common.Scheduled.ScheduledJobExecution.ScheduledJobExecution;
import com.rumpus.common.Scheduled.ScheduledJobExecution.ScheduledJobExecution.Status;
import com.rumpus.common.Service.DtoService.IDtoService;

public interface IScheduledJobExecutionService
        extends
        IDtoService<ScheduledJobExecution, UUID, ScheduledJobExecutionCreateRequest, ScheduledJobExecutionUpdateRequest, ScheduledJobExecutionResponse> {

    /**
     *
     * @param execution
     * @return response
     */
    ScheduledJobExecutionResponse createExecution(ScheduledJobExecution execution);

    /**
     *
     * @param execution
     * @return response
     */
    ScheduledJobExecutionResponse updateExecution(ScheduledJobExecution execution);

    /**
     *
     * @param jobId
     *              {@link ScheduledJob} id
     * @return execution response associate with the scheduled job
     */
    ScheduledJobExecutionResponse createForJob(UUID jobId);

    /**
     * Manually trigger a scheduled job immediately.
     *
     * Creates an execution record and submits the job for execution.
     *
     * @param jobId
     *              scheduled job ID
     * @return execution response
     */
    ScheduledJobExecutionResponse runJob(UUID jobId);

    /**
     * Request cancellation of a scheduled job execution.
     *
     * Cancellation may be cooperative and is not necessarily immediate.
     *
     * @param executionId
     *                    execution ID
     * @return updated execution response
     */
    ScheduledJobExecutionResponse cancelExecution(UUID executionId);

    /**
     * Identifies and recovers scheduled job executions that remain marked as
     * {@link Status#RUNNING} but are no longer tracked by the current executor.
     *
     * <p>
     * An execution is considered stale when:
     * <ul>
     * <li>Its persisted status is {@code RUNNING}.</li>
     * <li>It is not registered with the execution tracker.</li>
     * <li>Its start time (or creation time, if the start time is unavailable) is
     * older than the supplied stale threshold.</li>
     * </ul>
     *
     * <p>
     * Recovered executions are marked {@code CANCELLED}, assigned a completion
     * timestamp and duration, and persisted with an explanatory error message.
     *
     * <p>
     * The threshold provides a grace period for executions that have been persisted
     * but have not yet been registered with the executor.
     *
     * @param staleThreshold
     *                       minimum age an untracked execution must reach before it
     *                       is
     *                       considered stale; must not be null, zero, or negative
     * @return a summary containing execution counts, recovered execution IDs,
     *         failed execution IDs, recovery timestamps, and an overall success
     *         indicator
     * @throws IllegalArgumentException
     *                                  if the stale threshold is null or invalid
     */
    Map<String, Object> recoverStaleExecutions(Duration staleThreshold);

    /**
     * Deletes completed executions older than the configured retention period.
     *
     * @param retentionDays retention period in days, keyed by execution status
     * @param batchSize     maximum number of records deleted per batch
     * @return total number of executions deleted, keyed by status
     */
    Map<Status, Integer> deleteExpired(
            Map<Status, Integer> retentionDays,
            int batchSize);

    /**
     * Retrieve all executions for a scheduled job.
     *
     * @param jobId
     *              scheduled job ID
     * @return executions associated with the job
     */
    List<ScheduledJobExecutionResponse> findByJobId(UUID jobId);

    /**
     * Retrieve all executions with the specified status.
     *
     * @param status
     *               execution status
     * @return executions matching the status
     */
    List<ScheduledJobExecutionResponse> findByStatus(Status status);

    /**
     * Retrieve all currently running executions.
     *
     * @return currently running executions
     */
    List<ScheduledJobExecutionResponse> findRunning();

    /**
     * Retrieves aggregate statistics for scheduled job executions.
     *
     * Statistics are calculated across all execution records currently retained
     * in the database, grouped by execution status.
     *
     * Includes total, unresolved, and completed execution counts.
     *
     * @return aggregate scheduled job execution statistics
     */
    ScheduledJobExecutionStatisticsResponse getExecutionStatistics();

    /**
     * Retrieves scheduled job execution responses using pagination and
     * optional execution status filtering.
     *
     * When status is null, all executions are returned.
     *
     * @param status
     *                 optional execution status filter; null includes all statuses
     * @param pageable
     *                 pagination and sorting configuration
     * @return a page of scheduled job execution responses
     */
    Page<ScheduledJobExecutionResponse> getAllResponses(
            Status status,
            Pageable pageable);
}
