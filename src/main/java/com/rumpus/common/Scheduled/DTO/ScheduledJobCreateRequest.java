
package com.rumpus.common.Scheduled.DTO;

import java.util.HashMap;
import java.util.Map;

import com.rumpus.common.DTO.ICreateRequest;
import com.rumpus.common.Scheduled.ScheduledJob.ScheduleType;
import com.rumpus.common.Scheduled.ScheduledJob.ScheduledJob;

/**
 * Request DTO for creating a scheduled job.
 *
 * Contains the scheduling configuration and job-specific configuration supplied
 * by the API consumer.
 */
public record ScheduledJobCreateRequest(
        String jobKey,
        String name,
        String description,
        boolean enabled,
        ScheduleType scheduleType,
        String cronExpression,
        String timezone,
        boolean allowConcurrent,
        Map<String, Object> config)
        implements
            ICreateRequest<ScheduledJob> {

    /**
     * Converts this request into a ScheduledJob model.
     *
     * @return scheduled job model
     */
    @Override
    public ScheduledJob toModel() {
        ScheduledJob scheduledJob = new ScheduledJob();

        scheduledJob.setJobKey(jobKey);
        scheduledJob.setName(name);
        scheduledJob.setDescription(description);
        scheduledJob.setEnabled(enabled);
        scheduledJob.setScheduleType(
                scheduleType != null ? scheduleType : ScheduleType.CRON);
        scheduledJob.setCronExpression(cronExpression);
        scheduledJob.setTimezone(
                timezone != null && !timezone.isBlank() ? timezone : "UTC");
        scheduledJob.setAllowConcurrent(allowConcurrent);
        scheduledJob.setConfig(config != null ? config : new HashMap<>());

        return scheduledJob;
    }

    /**
     * Creates a defensive copy of the supplied configuration.
     */
    public ScheduledJobCreateRequest {
        config = config != null
                ? java.util.Collections.unmodifiableMap(new HashMap<>(config))
                : Map.of();
    }
}
