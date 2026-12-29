
package com.rumpus.common.Scheduled.DTO;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

import com.rumpus.common.DTO.IResponse;
import com.rumpus.common.Scheduled.ScheduledJob.ScheduleType;
import com.rumpus.common.Scheduled.ScheduledJob.ScheduledJob;

/**
 * Response DTO representing a scheduled job.
 *
 * Used to expose scheduled job details to API consumers without exposing the
 * persistence model directly.
 */
public record ScheduledJobResponse(
        UUID id,
        String jobKey,
        String name,
        String description,
        boolean enabled,
        ScheduleType scheduleType,
        String cronExpression,
        String timezone,
        boolean allowConcurrent,
        Map<String, Object> config,
        Instant createdAt,
        Instant updatedAt) implements IResponse<ScheduledJob> {

    /**
     * Creates a response DTO from a scheduled job model.
     *
     * @param scheduledJob
     *                     scheduled job model
     */
    public ScheduledJobResponse(ScheduledJob scheduledJob) {
        this(
                scheduledJob.getId(),
                scheduledJob.getJobKey(),
                scheduledJob.getName(),
                scheduledJob.getDescription(),
                scheduledJob.isEnabled(),
                scheduledJob.getScheduleType(),
                scheduledJob.getCronExpression(),
                scheduledJob.getTimezone(),
                scheduledJob.isAllowConcurrent(),
                scheduledJob.getConfig(),
                scheduledJob.getCreatedAt(),
                scheduledJob.getUpdatedAt());
    }

    /**
     * Prevents callers from modifying the config map after construction.
     */
    public ScheduledJobResponse {
        config = config != null
                ? Map.copyOf(config)
                : Map.of();
    }
}
