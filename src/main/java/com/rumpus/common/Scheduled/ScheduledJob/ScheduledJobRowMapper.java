package com.rumpus.common.Scheduled.ScheduledJob;

import com.rumpus.common.Dao.jdbc.AbstractJdbcRowMapper;
import com.rumpus.common.util.JdbcUtils;
import com.rumpus.common.util.Pair;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;

/**
 * Maps database rows into {@link ScheduledJob} instances.
 *
 * The config property is stored as JSON and deserialized into a Map<String,
 * Object>.
 *
 * @see ScheduledJob
 */
public class ScheduledJobRowMapper extends AbstractJdbcRowMapper<ScheduledJob> {

    // =========================================================================
    // Database Columns
    // =========================================================================

    public static final String ID = "id";
    public static final String JOB_KEY = "job_key";
    public static final String NAME = "name";
    public static final String DESCRIPTION = "description";
    public static final String ENABLED = "enabled";
    public static final String SCHEDULE_TYPE = "schedule_type";
    public static final String CRON_EXPRESSION = "cron_expression";
    public static final String TIMEZONE = "timezone";
    public static final String ALLOW_CONCURRENT = "allow_concurrent";
    public static final String CONFIG = "config";
    public static final String CREATED_AT = "created_at";
    public static final String UPDATED_AT = "updated_at";

    // =========================================================================
    // Constructor / Factory
    // =========================================================================

    private ScheduledJobRowMapper() {
    }

    /**
     * @return configured row mapper
     */
    public static ScheduledJobRowMapper create() {
        return new ScheduledJobRowMapper();
    }

    // =========================================================================
    // Mapping
    // =========================================================================

    @Override
    protected Function<Pair<ResultSet, Integer>, ScheduledJob> initMapperFunction() {

        return resultSetAndRow -> {

            ResultSet rs = resultSetAndRow.getFirst();
            int row = resultSetAndRow.getSecond();

            try {
                UUID id = JdbcUtils.readUuid(rs, ID);

                String jobKey = rs.getString(JOB_KEY);
                String name = rs.getString(NAME);
                String description = rs.getString(DESCRIPTION);

                boolean enabled = rs.getBoolean(ENABLED);

                String scheduleTypeValue = rs.getString(SCHEDULE_TYPE);
                ScheduleType scheduleType = scheduleTypeValue != null
                        ? ScheduleType.valueOf(scheduleTypeValue)
                        : null;

                String cronExpression = rs.getString(CRON_EXPRESSION);
                String timezone = rs.getString(TIMEZONE);

                boolean allowConcurrent = rs.getBoolean(ALLOW_CONCURRENT);

                Map<String, Object> config = JdbcUtils.readJsonMap(rs, CONFIG);

                Instant createdAt = JdbcUtils.readInstant(rs, CREATED_AT);
                Instant updatedAt = JdbcUtils.readInstant(rs, UPDATED_AT);

                ScheduledJob scheduledJob = new ScheduledJob();

                scheduledJob.setId(id);
                scheduledJob.setJobKey(jobKey);
                scheduledJob.setName(name);
                scheduledJob.setDescription(description);
                scheduledJob.setEnabled(enabled);
                scheduledJob.setScheduleType(scheduleType);
                scheduledJob.setCronExpression(cronExpression);
                scheduledJob.setTimezone(timezone);
                scheduledJob.setAllowConcurrent(allowConcurrent);
                scheduledJob.setConfig(config);
                scheduledJob.setCreatedAt(createdAt);
                scheduledJob.setUpdatedAt(updatedAt);

                return scheduledJob;

            } catch (SQLException | IllegalArgumentException e) {

                throw new IllegalStateException(
                        "Failed to map scheduled job from database row " + row,
                        e);
            }
        };
    }
}
