package com.rumpus.common.Scheduled.ScheduledJob;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.rumpus.common.Model.AbstractModel;
import com.rumpus.common.Model.IModelIdManager;
import com.rumpus.common.Model.SqlIdManager;

/**
 * Represents a scheduled background job and its configuration.
 *
 * The jobKey identifies the implementation registered in the application. The
 * config map contains job-specific configuration.
 *
 * Scheduling configuration is stored separately from job-specific config.
 */
public class ScheduledJob extends AbstractModel<ScheduledJob, UUID> {

    @JsonIgnore
    private static SqlIdManager idManager;

    static {
        ScheduledJob.idManager = new SqlIdManager();
    }

    // =========================================================================
    // Fields
    // =========================================================================

    /**
     * Stable identifier used to locate the job implementation. Example:
     * "event-log-retention"
     */
    private String jobKey;

    private String name;

    private String description;

    private boolean enabled = true;

    private ScheduleType scheduleType = ScheduleType.CRON;

    /**
     * Spring-compatible cron expression. Example: "0 0 2 * * *" (daily at 2:00 AM).
     */
    private String cronExpression;

    /**
     * IANA timezone identifier. Example: "America/New_York".
     */
    private String timezone = "UTC";

    /**
     * Whether multiple executions of this job may overlap.
     */
    private boolean allowConcurrent;

    /**
     * Job-specific configuration.
     *
     * Example: { "target": "all", "activeDays": 21, "archiveDays": 1 }
     */
    private Map<String, Object> config = new HashMap<>();

    private Instant createdAt;

    private Instant updatedAt;

    // =========================================================================
    // Constructors
    // =========================================================================

    public ScheduledJob() {
        // Required for serialization and persistence mapping.
    }

    public ScheduledJob(
            String jobKey,
            String name,
            String description,
            String cronExpression,
            Map<String, Object> config) {
        this.jobKey = jobKey;
        this.name = name;
        this.description = description;
        this.scheduleType = ScheduleType.CRON;
        this.cronExpression = cronExpression;
        this.config = config != null
                ? new HashMap<>(config)
                : new HashMap<>();
    }

    // =========================================================================
    // Validation
    // =========================================================================

    /**
     * Validates the configuration required to schedule this job.
     *
     * Cron expression syntax is validated by Spring's CronTrigger when the
     * scheduler registers the job.
     */
    public void validate() {
        if (jobKey == null || jobKey.isBlank()) {
            throw new IllegalStateException(
                    "Scheduled job must have a jobKey");
        }

        if (name == null || name.isBlank()) {
            throw new IllegalStateException(
                    "Scheduled job must have a name");
        }

        if (scheduleType == null) {
            throw new IllegalStateException(
                    "Scheduled job must have a scheduleType");
        }

        if (scheduleType == ScheduleType.CRON
                && (cronExpression == null || cronExpression.isBlank())) {
            throw new IllegalStateException(
                    "CRON scheduled jobs require a cronExpression");
        }

        if (timezone == null || timezone.isBlank()) {
            throw new IllegalStateException(
                    "Scheduled job must have a timezone");
        }
    }

    // =========================================================================
    // Getters / Setters
    // =========================================================================

    public String getJobKey() {
        return jobKey;
    }

    public void setJobKey(String jobKey) {
        this.jobKey = jobKey;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public ScheduleType getScheduleType() {
        return scheduleType;
    }

    public void setScheduleType(ScheduleType scheduleType) {
        this.scheduleType = scheduleType;
    }

    public String getCronExpression() {
        return cronExpression;
    }

    public void setCronExpression(String cronExpression) {
        this.cronExpression = cronExpression;
    }

    public String getTimezone() {
        return timezone;
    }

    public void setTimezone(String timezone) {
        this.timezone = timezone;
    }

    public boolean isAllowConcurrent() {
        return allowConcurrent;
    }

    public void setAllowConcurrent(boolean allowConcurrent) {
        this.allowConcurrent = allowConcurrent;
    }

    public Map<String, Object> getConfig() {
        return new HashMap<>(config);
    }

    public void setConfig(Map<String, Object> config) {
        this.config = config != null
                ? new HashMap<>(config)
                : new HashMap<>();
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Instant updatedAt) {
        this.updatedAt = updatedAt;
    }

    // =========================================================================
    // Object Methods
    // =========================================================================

    @Override
    public String toString() {
        return "ScheduledJob{" +
                "id=" + super.getId() +
                ", jobKey='" + jobKey + '\'' +
                ", name='" + name + '\'' +
                ", enabled=" + enabled +
                ", scheduleType=" + scheduleType +
                ", cronExpression='" + cronExpression + '\'' +
                ", timezone='" + timezone + '\'' +
                '}';
    }

    @Override
    public int compareTo(ScheduledJob o) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'compareTo'");
    }

    @Override
    public IModelIdManager<UUID> getIdManager() {
        return ScheduledJob.idManager;
    }
}
