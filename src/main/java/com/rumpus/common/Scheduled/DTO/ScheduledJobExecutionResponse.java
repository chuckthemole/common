package com.rumpus.common.Scheduled.DTO;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import com.rumpus.common.DTO.IResponse;
import com.rumpus.common.Scheduled.ScheduledJobExecution.ScheduledJobExecution;
import com.rumpus.common.Scheduled.ScheduledJobExecution.ScheduledJobExecution.Status;

/**
 * Response DTO representing a scheduled job execution.
 *
 * Used to expose execution history and results to API consumers without
 * exposing the persistence model directly.
 */
public record ScheduledJobExecutionResponse(
        UUID id,
        UUID jobId,
        String jobKey,
        Status status,
        Instant startedAt,
        Instant completedAt,
        Map<String, Object> result,
        String errorMessage,
        Long durationMs,
        Instant createdAt) implements IResponse<ScheduledJobExecution> {

    /**
     * Creates a response DTO from a scheduled job execution model.
     *
     * @param execution
     *                  scheduled job execution model
     */
    public ScheduledJobExecutionResponse(ScheduledJobExecution execution) {
        this(
                execution.getId(),
                execution.getJobId(),
                execution.getJobKey(),
                execution.getStatus(),
                execution.getStartedAt(),
                execution.getCompletedAt(),
                execution.getResult(),
                execution.getErrorMessage(),
                execution.getDurationMs(),
                execution.getCreatedAt());
    }

    /**
     * Creates an immutable defensive copy of the result map.
     */
    public ScheduledJobExecutionResponse {
        result = result != null
                ? java.util.Collections.unmodifiableMap(new HashMap<>(result))
                : Map.of();
    }
}
