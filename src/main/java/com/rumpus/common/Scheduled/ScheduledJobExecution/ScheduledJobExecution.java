package com.rumpus.common.Scheduled.ScheduledJobExecution;

import java.time.Duration;
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import com.rumpus.common.Model.AbstractModel;
import com.rumpus.common.Model.IModelIdManager;
import com.rumpus.common.Scheduled.ScheduledJob.ScheduledJob;

/**
 * Represents an individual execution of a scheduled job.
 *
 * Each execution has its own lifecycle:
 *
 * RUNNING -> SUCCESS RUNNING -> FAILED SKIPPED
 */
public class ScheduledJobExecution extends AbstractModel<ScheduledJobExecution, UUID> {

    // =========================================================================
    // Enums
    // =========================================================================

    public enum Status {
        RUNNING, SUCCESS, FAILED, SKIPPED, CANCEL_REQUESTED, CANCELLED, ABANDONED
    }

    // =========================================================================
    // Fields
    // =========================================================================

    private UUID jobId;

    private String jobKey;

    private Status status = Status.RUNNING;

    private Instant startedAt;

    private Instant completedAt;

    /**
     * Optional structured output from the job.
     */
    private Map<String, Object> result = new HashMap<>();

    private String errorMessage;

    private Long durationMs;

    private Instant createdAt;

    // =========================================================================
    // Constructors
    // =========================================================================

    public ScheduledJobExecution() {
        // Required for serialization and persistence mapping.
    }

    public ScheduledJobExecution(ScheduledJob job) {
        if (job == null) {
            throw new IllegalArgumentException(
                    "ScheduledJob cannot be null");
        }

        Instant now = Instant.now();

        this.jobId = job.getId();
        this.jobKey = job.getJobKey();
        this.status = Status.RUNNING;
        this.startedAt = now;
        this.createdAt = now;
    }

    // =========================================================================
    // Lifecycle
    // =========================================================================

    /**
     * Marks this execution as successful.
     */
    public void markSuccess(Map<String, Object> result) {
        complete(Status.SUCCESS, result, null);
    }

    /**
     * Marks this execution as failed.
     */
    public void markFailed(Throwable throwable) {
        String message = throwable != null
                ? throwable.getMessage()
                : "Unknown execution error";

        complete(Status.FAILED, null, message);
    }

    /**
     * Marks this execution as skipped.
     *
     * Used when an execution is prevented from starting, such as when concurrent
     * execution is disabled.
     */
    public void markSkipped(String reason) {
        if (status != Status.RUNNING) {
            throw new IllegalStateException(
                    "Only running executions can be skipped");
        }

        this.status = Status.SKIPPED;
        this.errorMessage = reason;
        this.completedAt = Instant.now();
        calculateDuration();
    }

    /**
     * Marks this execution as having received a cancellation request.
     */
    public void markCancellationRequested() {
        if (this.status != Status.RUNNING) {
            throw new IllegalStateException(
                    "Only running executions can receive a cancellation request");
        }

        this.status = Status.CANCEL_REQUESTED;
    }

    /**
     * Marks this execution as cancelled.
     */
    public void markCancelled() {
        this.markCancelled("Execution cancelled");
    }

    /**
     * Marks this execution as cancelled.
     */
    public void markCancelled(String message) {
        if (this.status != Status.RUNNING
                && this.status != Status.CANCEL_REQUESTED) {
            throw new IllegalStateException(
                    "Only running or cancellation-requested executions can be cancelled");
        }

        this.status = Status.CANCELLED;
        this.errorMessage = message;
        this.completedAt = Instant.now();

        calculateDuration();
    }

    /**
     * Completes the execution and records its outcome.
     */
    private void complete(
            Status status,
            Map<String, Object> result,
            String errorMessage) {
        if (this.status != Status.RUNNING
                && this.status != Status.CANCEL_REQUESTED) {
            throw new IllegalStateException(
                    "Execution has already completed");
        }

        this.status = status;
        this.result = result != null
                ? new HashMap<>(result)
                : new HashMap<>();

        this.errorMessage = errorMessage;
        this.completedAt = Instant.now();

        calculateDuration();
    }

    /**
     * Calculates execution duration in milliseconds.
     */
    private void calculateDuration() {
        if (startedAt != null && completedAt != null) {
            this.durationMs = Duration.between(
                    startedAt,
                    completedAt).toMillis();
        }
    }

    // =========================================================================
    // Getters / Setters
    // =========================================================================

    public UUID getJobId() {
        return jobId;
    }

    public void setJobId(UUID jobId) {
        this.jobId = jobId;
    }

    public String getJobKey() {
        return jobKey;
    }

    public void setJobKey(String jobKey) {
        this.jobKey = jobKey;
    }

    public Status getStatus() {
        return status;
    }

    public void setStatus(Status status) {
        this.status = status;
    }

    public Instant getStartedAt() {
        return startedAt;
    }

    public void setStartedAt(Instant startedAt) {
        this.startedAt = startedAt;
    }

    public Instant getCompletedAt() {
        return completedAt;
    }

    public void setCompletedAt(Instant completedAt) {
        this.completedAt = completedAt;
    }

    public Map<String, Object> getResult() {
        return new HashMap<>(result);
    }

    public void setResult(Map<String, Object> result) {
        this.result = result != null
                ? new HashMap<>(result)
                : new HashMap<>();
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }

    public Long getDurationMs() {
        return durationMs;
    }

    public void setDurationMs(Long durationMs) {
        this.durationMs = durationMs;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }

    // =========================================================================
    // Object Methods
    // =========================================================================

    @Override
    public String toString() {
        return "ScheduledJobExecution{" +
                "id=" + super.getId() +
                ", jobId=" + jobId +
                ", jobKey='" + jobKey + '\'' +
                ", status=" + status +
                ", startedAt=" + startedAt +
                ", completedAt=" + completedAt +
                ", durationMs=" + durationMs +
                '}';
    }

    @Override
    public int compareTo(ScheduledJobExecution o) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'compareTo'");
    }

    @Override
    public IModelIdManager<UUID> getIdManager() {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'getIdManager'");
    }
}
