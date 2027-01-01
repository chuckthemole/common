package com.rumpus.common.Scheduled.Service;

import java.time.Duration;
import java.time.Instant;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

import org.springframework.core.task.TaskRejectedException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.rumpus.common.Log.CommonLogging;
import com.rumpus.common.Log.ICommonLogger;
import com.rumpus.common.Scheduled.DTO.ScheduledJobExecutionCreateRequest;
import com.rumpus.common.Scheduled.DTO.ScheduledJobExecutionResponse;
import com.rumpus.common.Scheduled.DTO.ScheduledJobExecutionStatisticsResponse;
import com.rumpus.common.Scheduled.DTO.ScheduledJobExecutionUpdateRequest;
import com.rumpus.common.Scheduled.DTO.Factory.ScheduledJobExecutionResponseFactory;
import com.rumpus.common.Scheduled.Dao.IScheduledJobDao;
import com.rumpus.common.Scheduled.Dao.IScheduledJobExecutionDao;
import com.rumpus.common.Scheduled.ScheduledJob.ScheduledJob;
import com.rumpus.common.Scheduled.ScheduledJobExecution.ScheduledJobExecution;
import com.rumpus.common.Scheduled.ScheduledJobExecution.ScheduledJobExecution.Status;
import com.rumpus.common.Scheduled.ScheduledJobExecutor.IScheduledJobExecutionTracker;
import com.rumpus.common.Scheduled.ScheduledJobExecutor.IScheduledJobExecutor;
import com.rumpus.common.Service.DtoService.AbstractDtoService;

import jakarta.persistence.EntityNotFoundException;

@Service
public class ScheduledJobExecutionService
        extends
        AbstractDtoService<ScheduledJobExecution, UUID, IScheduledJobExecutionDao, ScheduledJobExecutionCreateRequest, ScheduledJobExecutionUpdateRequest, ScheduledJobExecutionResponse>
        implements
        IScheduledJobExecutionService {

    private static final ICommonLogger LOGGER = CommonLogging
            .createLogger(ScheduledJobExecutionService.class);

    private static final String PREFIX = "[ScheduledJobExecutionService]";

    private static final ScheduledJobExecutionResponseFactory RESPONSE_FACTORY = new ScheduledJobExecutionResponseFactory();

    // =========================================================================
    // Dependencies
    // =========================================================================

    private final IScheduledJobDao scheduledJobDao;

    private final IScheduledJobExecutor executionExecutor;

    private final IScheduledJobExecutionTracker executionTracker;

    public ScheduledJobExecutionService(
            IScheduledJobExecutionDao scheduledJobExecutionDao,
            IScheduledJobDao scheduledJobDao,
            IScheduledJobExecutor executionExecutor,
            IScheduledJobExecutionTracker executionTracker) {

        super(scheduledJobExecutionDao, RESPONSE_FACTORY);

        this.scheduledJobDao = scheduledJobDao;
        this.executionExecutor = executionExecutor;
        this.executionTracker = executionTracker;
    }

    // =========================================================================
    // CRUD
    // =========================================================================

    @Override
    public ScheduledJobExecutionResponse createExecution(
            ScheduledJobExecution execution) {

        LOGGER.infoLevel(PREFIX, "Creating execution record.");

        return this.createFromModel(execution);
    }

    @Override
    public ScheduledJobExecutionResponse updateExecution(
            ScheduledJobExecution execution) {

        LOGGER.debugLevel(
                PREFIX,
                "Updating execution: ",
                execution.getId().toString());

        return this.updateFromModel(execution.getId(), execution);
    }

    @Override
    public ScheduledJobExecutionResponse createForJob(UUID jobId) {

        LOGGER.infoLevel(
                PREFIX,
                "Creating execution record for job: ",
                jobId.toString());

        ScheduledJob job = this.getJobOrThrow(jobId);

        ScheduledJobExecution execution = new ScheduledJobExecution(job);

        ScheduledJobExecution persistedExecution = this.dao.add(execution);

        return this.toResponse(persistedExecution);
    }

    // =========================================================================
    // Execution
    // =========================================================================

    /**
     * Creates an execution record and submits the job to the executor.
     *
     * The execution is persisted before submission so it has a database ID and can
     * be tracked independently of the worker thread.
     *
     * @param jobId
     *              scheduled job ID
     * @return initial execution response
     */
    @Override
    public ScheduledJobExecutionResponse runJob(UUID jobId) {

        LOGGER.infoLevel(
                PREFIX,
                "Starting job execution for job: ",
                jobId.toString());

        ScheduledJob job = this.getJobOrThrow(jobId);

        // Create and persist the execution before submitting it.
        ScheduledJobExecution execution = new ScheduledJobExecution(job);

        ScheduledJobExecution persistedExecution = this.dao.add(execution);

        UUID executionId = persistedExecution.getId();

        LOGGER.infoLevel(
                PREFIX,
                "Created execution: ",
                executionId.toString(),
                " for job: ",
                job.getJobKey());

        try {

            /*
             * Submit the persisted execution to the executor.
             *
             * The callback is invoked when the worker finishes, and is responsible for
             * persisting the final execution state.
             */
            this.executionExecutor.execute(
                    job,
                    persistedExecution,
                    completedExecution -> {

                        LOGGER.debugLevel(
                                PREFIX,
                                "Persisting completed execution: ",
                                completedExecution.getId().toString());

                        this.updateExecution(completedExecution);
                    });

        } catch (TaskRejectedException ex) {

            /*
             * The executor records submission failure and invokes the completion callback
             * before propagating this exception.
             *
             * Return the persisted failed execution instead of losing the execution ID
             * behind an HTTP error.
             */
            LOGGER.warnLevel(
                    PREFIX,
                    "Execution was rejected by the task executor: ",
                    executionId.toString(),
                    ex.toString());
        }

        return this.toResponse(persistedExecution);
    }

    /**
     * Requests cancellation of an active execution.
     *
     * Cancellation is delegated to the executor. The worker is responsible for
     * recording its final CANCELLED status when it actually exits.
     *
     * @param executionId
     *                    execution ID
     * @return current execution response
     */
    @Override
    public ScheduledJobExecutionResponse cancelExecution(UUID executionId) {

        LOGGER.infoLevel(
                PREFIX,
                "Requesting cancellation for execution: ",
                executionId.toString());

        ScheduledJobExecution execution = this.dao.getById(executionId)
                .orElseThrow(() -> {
                    String message = "Scheduled job execution not found with ID: "
                            + executionId;

                    LOGGER.warnLevel(PREFIX, message);

                    return new EntityNotFoundException(message);
                });

        if (execution.getStatus() != Status.RUNNING) {

            String message = "Cannot cancel execution with status: "
                    + execution.getStatus();

            LOGGER.warnLevel(
                    PREFIX,
                    message,
                    " execution: ",
                    executionId.toString());

            throw new IllegalStateException(message);
        }

        boolean cancellationRequested = this.executionExecutor.cancelExecution(executionId);

        if (!cancellationRequested) {

            String message = "Execution is not currently tracked by the executor: "
                    + executionId;

            LOGGER.warnLevel(PREFIX, message);

            throw new IllegalStateException(message);
        }

        LOGGER.infoLevel(
                PREFIX,
                "Cancellation requested successfully for execution: ",
                executionId.toString());

        /*
         * Do not mark the entity CANCELLED here.
         *
         * The worker may still be executing. Its completion callback will persist
         * CANCELLED after the worker actually exits.
         */
        return this.toResponse(execution);
    }

    @Override
    public Map<String, Object> recoverStaleExecutions(Duration staleThreshold) {

        Objects.requireNonNull(
                staleThreshold,
                "Stale execution threshold cannot be null.");

        if (staleThreshold.isZero() || staleThreshold.isNegative()) {
            throw new IllegalArgumentException(
                    "Stale execution threshold must be positive.");
        }

        Instant recoveryStartedAt = Instant.now();

        LOGGER.infoLevel(
                PREFIX,
                "Starting stale execution recovery.");

        Map<String, Object> result = new LinkedHashMap<>();

        List<String> recoveredExecutionIds = new ArrayList<>();
        List<String> failedExecutionIds = new ArrayList<>();

        int checkedCount = 0;
        int trackedCount = 0;
        int tooRecentCount = 0;
        int missingTimestampCount = 0;

        int recoveredCount = 0;
        int failedCount = 0;

        Instant staleCutoff = recoveryStartedAt.minus(
                staleThreshold);

        /*
         * Retrieve executions currently marked RUNNING in the database.
         */
        List<ScheduledJobExecution> runningExecutions = this.dao.findRunning();

        LOGGER.infoLevel(
                PREFIX,
                "Found ",
                String.valueOf(runningExecutions.size()),
                " running executions to inspect.");

        for (ScheduledJobExecution execution : runningExecutions) {

            checkedCount++;

            UUID executionId = execution.getId();

            if (executionId == null) {

                LOGGER.warnLevel(
                        PREFIX,
                        "Skipping execution with a null ID.");

                failedCount++;
                continue;
            }

            /*
             * First check whether the execution is still registered with the current
             * application's executor.
             */
            if (this.executionTracker.isTracked(executionId)) {

                trackedCount++;

                LOGGER.debugLevel(
                        PREFIX,
                        "Execution is actively tracked; skipping recovery: ",
                        executionId.toString());

                continue;
            }

            /*
             * Determine when the execution started.
             *
             * Fall back to createdAt if startedAt is unavailable.
             */
            Instant executionStartedAt = execution.getStartedAt();

            if (executionStartedAt == null) {
                executionStartedAt = execution.getCreatedAt();
            }

            /*
             * Without a timestamp, we cannot safely determine whether the execution is
             * stale.
             */
            if (executionStartedAt == null) {

                missingTimestampCount++;

                LOGGER.warnLevel(
                        PREFIX,
                        "Skipping untracked execution because it has no start or creation timestamp: ",
                        executionId.toString());

                continue;
            }

            /*
             * Do not recover executions that are still within the grace period.
             */
            if (executionStartedAt.isAfter(staleCutoff)) {

                tooRecentCount++;

                LOGGER.debugLevel(
                        PREFIX,
                        "Execution is untracked but too recent for recovery: ",
                        executionId.toString());

                continue;
            }

            /*
             * At this point: - The database says RUNNING. - The execution is not registered
             * with this executor. - The execution is older than the grace period.
             *
             * It is considered stale and can be recovered.
             */
            try {

                LOGGER.warnLevel(
                        PREFIX,
                        "Recovering stale execution: ",
                        executionId.toString(),
                        " for job: ",
                        execution.getJobKey());

                execution.markCancelled(
                        "Execution was marked CANCELLED during stale execution recovery. "
                                + "The execution was no longer tracked by the executor.");

                /*
                 * Persist the updated lifecycle state.
                 *
                 * markCancelled should populate completedAt and durationMs.
                 */
                this.updateExecution(execution);

                recoveredCount++;
                recoveredExecutionIds.add(executionId.toString());

                LOGGER.infoLevel(
                        PREFIX,
                        "Successfully recovered stale execution: ",
                        executionId.toString());

            } catch (Exception ex) {

                failedCount++;
                failedExecutionIds.add(executionId.toString());

                LOGGER.errorLevel(
                        PREFIX,
                        "Failed to recover stale execution: ",
                        executionId.toString(),
                        ex.toString());
            }
        }

        Instant recoveryCompletedAt = Instant.now();

        /*
         * Build a structured result for the scheduled job execution record.
         */
        result.put("checkedCount", checkedCount);
        result.put("trackedCount", trackedCount);
        result.put("tooRecentCount", tooRecentCount);
        result.put("missingTimestampCount", missingTimestampCount);

        result.put("recoveredCount", recoveredCount);
        result.put("failedCount", failedCount);

        result.put("recoveredExecutionIds", recoveredExecutionIds);
        result.put("failedExecutionIds", failedExecutionIds);

        result.put("startedAt", recoveryStartedAt.toString());
        result.put("completedAt", recoveryCompletedAt.toString());

        result.put("successful", failedCount == 0);

        LOGGER.infoLevel(
                PREFIX,
                "Stale execution recovery completed. Checked: ",
                String.valueOf(checkedCount),
                ", tracked: ",
                String.valueOf(trackedCount),
                ", recovered: ",
                String.valueOf(recoveredCount),
                ", failed: ",
                String.valueOf(failedCount));

        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<Status, Integer> deleteExpired(
            Map<Status, Integer> retentionDays,
            int batchSize) {

        Objects.requireNonNull(retentionDays, "retentionDays cannot be null");

        if (batchSize <= 0) {
            throw new IllegalArgumentException(
                    "batchSize must be greater than zero");
        }

        final String operation = "ScheduledJobExecutionService::deleteExpired()";

        LOGGER.infoLevel(
                operation + " - Starting expired execution cleanup.");

        Map<Status, Integer> deletedCounts = new EnumMap<>(Status.class);

        for (Map.Entry<Status, Integer> entry : retentionDays.entrySet()) {

            Status status = Objects.requireNonNull(
                    entry.getKey(),
                    "Retention status cannot be null");

            Integer days = Objects.requireNonNull(
                    entry.getValue(),
                    "Retention days cannot be null");

            if (days < 0) {
                throw new IllegalArgumentException(
                        "Retention days cannot be negative for status: " + status);
            }

            // Never delete executions that have not completed.
            if (status == Status.RUNNING
                    || status == Status.CANCEL_REQUESTED) {

                LOGGER.warnLevel(
                        operation + " - Skipping non-terminal status: ",
                        status.name());

                continue;
            }

            LocalDateTime cutoff = LocalDateTime.now().minusDays(days);

            int totalDeleted = 0;
            int batchDeleted;

            do {
                batchDeleted = this.dao.deleteExpired(
                        status,
                        cutoff,
                        batchSize);

                totalDeleted += batchDeleted;

                LOGGER.debugLevel(
                        operation + " - Deleted batch. Status: ",
                        status.name(),
                        ", Batch: ",
                        String.valueOf(batchDeleted),
                        ", Total: ",
                        String.valueOf(totalDeleted));

            } while (batchDeleted == batchSize);

            deletedCounts.put(status, totalDeleted);

            LOGGER.infoLevel(
                    operation + " - Cleanup completed for status ",
                    status.name(),
                    ". Deleted: ",
                    String.valueOf(totalDeleted));
        }

        int totalDeleted = deletedCounts.values()
                .stream()
                .mapToInt(Integer::intValue)
                .sum();

        LOGGER.infoLevel(
                operation + " - Expired execution cleanup completed. Total deleted: ",
                String.valueOf(totalDeleted));

        return deletedCounts;
    }

    // =========================================================================
    // Queries
    // =========================================================================

    @Override
    public List<ScheduledJobExecutionResponse> findByJobId(UUID jobId) {

        LOGGER.debugLevel(
                PREFIX,
                "Finding executions for job: ",
                jobId.toString());

        return this.toResponses(this.dao.findByJobId(jobId));
    }

    @Override
    public List<ScheduledJobExecutionResponse> findByStatus(Status status) {

        LOGGER.debugLevel(
                PREFIX,
                "Finding executions with status: ",
                status.toString());

        return this.toResponses(this.dao.findByStatus(status));
    }

    @Override
    public List<ScheduledJobExecutionResponse> findRunning() {

        LOGGER.debugLevel(PREFIX, "Finding running executions.");

        return this.toResponses(this.dao.findRunning());
    }

    /**
     * Retrieves aggregate statistics for scheduled job executions.
     *
     * Statistics are calculated across all execution records currently
     * retained in the database.
     *
     * @return aggregate execution statistics
     */
    @Override
    public ScheduledJobExecutionStatisticsResponse getExecutionStatistics() {

        final String operation = "getExecutionStatistics()";

        LOGGER.debugLevel(
                PREFIX,
                operation,
                " Retrieving scheduled job execution statistics.");

        /*
         * Retrieve aggregate counts directly from the database.
         */
        Map<Status, Long> databaseCounts = Objects.requireNonNull(
                this.dao.countByStatus(),
                "Execution statistics DAO result cannot be null.");

        /*
         * Initialize every execution status to zero.
         *
         * This ensures statuses with no matching executions are still
         * represented in the statistics response.
         */
        Map<Status, Long> statusCounts = new EnumMap<>(Status.class);

        long total = 0L;

        for (Status status : Status.values()) {

            Long count = databaseCounts.get(status);

            long statusCount = count != null ? count : 0L;

            statusCounts.put(status, statusCount);

            total += statusCount;
        }

        /*
         * Calculate unresolved executions.
         *
         * RUNNING:
         * The execution is still active.
         *
         * CANCEL_REQUESTED:
         * Cancellation has been requested, but the worker has not
         * necessarily finished.
         */
        long unresolved = statusCounts.get(Status.RUNNING)
                + statusCounts.get(Status.CANCEL_REQUESTED);

        /*
         * Completed includes all executions that are no longer unresolved.
         */
        long completed = total - unresolved;

        LOGGER.infoLevel(
                PREFIX,
                operation,
                " Statistics retrieved. Total: ",
                String.valueOf(total),
                ", Unresolved: ",
                String.valueOf(unresolved),
                ", Completed: ",
                String.valueOf(completed));

        return new ScheduledJobExecutionStatisticsResponse(
                total,
                statusCounts,
                unresolved,
                completed);
    }

    /**
     * Retrieves scheduled job execution responses using pagination and
     * optional execution status filtering.
     *
     * When status is null, delegates to the standard paginated query.
     *
     * @param status
     *                 optional execution status filter
     * @param pageable
     *                 pagination and sorting configuration
     * @return a page of scheduled job execution responses
     */
    @Override
    @Transactional(readOnly = true)
    public Page<ScheduledJobExecutionResponse> getAllResponses(
            Status status,
            Pageable pageable) {

        final String operation = "getAllResponses()";

        Objects.requireNonNull(
                pageable,
                "Pageable cannot be null.");

        LOGGER.debugLevel(
                PREFIX,
                operation,
                " Retrieving execution responses. Status: ",
                status != null ? status.name() : "ALL");

        /*
         * No status filter: use the standard paginated query.
         */
        if (status == null) {
            return this.dao.findAll(pageable).map(this::toResponse);
        }

        /*
         * Retrieve executions matching the requested status.
         */
        Page<ScheduledJobExecution> executions = this.dao.findAllByStatus(status, pageable);

        /*
         * Convert entities into response DTOs.
         */
        return executions.map(this::toResponse);
    }

    // =========================================================================
    // Helpers
    // =========================================================================

    /**
     * Retrieves a scheduled job or throws an entity-not-found exception.
     */
    private ScheduledJob getJobOrThrow(UUID jobId) {

        return this.scheduledJobDao.getById(jobId)
                .orElseThrow(() -> {

                    String message = "Scheduled job not found with ID: " + jobId;

                    LOGGER.warnLevel(PREFIX, message);

                    return new EntityNotFoundException(message);
                });
    }

    // =========================================================================
    // Initialization
    // =========================================================================

    @Override
    protected void initializeForCreate(
            ScheduledJobExecution model,
            ScheduledJobExecutionCreateRequest request) {

        LOGGER.debugLevel(
                PREFIX,
                "Initializing execution from create request.");

        model.setStatus(Status.RUNNING);
        model.setStartedAt(Instant.now());
    }
}
