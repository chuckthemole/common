package com.rumpus.common.Scheduled.DTO;

import java.time.Instant;
import java.util.Map;
import java.util.Objects;

import com.rumpus.common.DTO.IUpdateRequest;
import com.rumpus.common.Scheduled.ScheduledJobExecution.ScheduledJobExecution;
import com.rumpus.common.Scheduled.ScheduledJobExecution.ScheduledJobExecution.Status;

/**
 * Request DTO for updating the outcome of a scheduled job execution.
 *
 * Only execution outcome fields are mutable. Job identity, job key, start time,
 * and creation time are preserved from the existing model.
 *
 * @param status
 *                     final execution status
 * @param completedAt
 *                     execution completion timestamp
 * @param result
 *                     execution result data
 * @param errorMessage
 *                     execution error message, if any
 * @param durationMs
 *                     total execution duration in milliseconds
 */
public record ScheduledJobExecutionUpdateRequest(
        Status status,
        Instant completedAt,
        Map<String, Object> result,
        String errorMessage,
        Long durationMs) implements IUpdateRequest<ScheduledJobExecution> {

    /**
     * Applies the requested execution outcome to an existing execution.
     *
     * @param existingModel
     *                      existing execution to update
     * @return updated execution model
     */
    @Override
    public ScheduledJobExecution toModel(ScheduledJobExecution existingModel) {
        Objects.requireNonNull(existingModel, "Existing execution cannot be null");

        existingModel.setStatus(this.status);
        existingModel.setCompletedAt(this.completedAt);
        existingModel.setResult(this.result);
        existingModel.setErrorMessage(this.errorMessage);
        existingModel.setDurationMs(this.durationMs);

        return existingModel;
    }
}
