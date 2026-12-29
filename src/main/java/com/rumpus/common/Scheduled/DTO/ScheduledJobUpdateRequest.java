
package com.rumpus.common.Scheduled.DTO;

import java.util.HashMap;
import java.util.Map;

import com.rumpus.common.DTO.IUpdateRequest;
import com.rumpus.common.Scheduled.ScheduledJob.ScheduleType;
import com.rumpus.common.Scheduled.ScheduledJob.ScheduledJob;

/**
 * Request DTO for updating an existing scheduled job.
 *
 * The jobKey is intentionally excluded because it is the stable
 * application-level identifier for the registered job implementation.
 */
public record ScheduledJobUpdateRequest(
        String name,
        String description,
        boolean enabled,
        ScheduleType scheduleType,
        String cronExpression,
        String timezone,
        boolean allowConcurrent,
        Map<String, Object> config)
        implements
        IUpdateRequest<ScheduledJob> {

    /**
     * Converts this request into an updated ScheduledJob model.
     *
     * The existing job is supplied so that its ID, jobKey, and creation timestamp
     * are preserved.
     *
     * @param existingJob
     *                    existing scheduled job
     * @return updated scheduled job model
     */
    @Override
    public ScheduledJob toModel(ScheduledJob existingJob) {
        if (existingJob == null) {
            throw new IllegalArgumentException(
                    "Existing ScheduledJob cannot be null");
        }

        existingJob.setName(name);
        existingJob.setDescription(description);
        existingJob.setEnabled(enabled);
        existingJob.setScheduleType(scheduleType);
        existingJob.setCronExpression(cronExpression);
        existingJob.setTimezone(timezone);
        existingJob.setAllowConcurrent(allowConcurrent);
        existingJob.setConfig(config);

        return existingJob;
    }

    /**
     * Creates an immutable defensive copy of the supplied configuration.
     */
    public ScheduledJobUpdateRequest {
        config = config != null
                ? java.util.Collections.unmodifiableMap(new HashMap<>(config))
                : Map.of();
    }
}
