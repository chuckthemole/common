package com.rumpus.common.Scheduled.ScheduledJobExecution;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;

import com.rumpus.common.Dao.jdbc.AbstractJdbcRowMapper;
import com.rumpus.common.Scheduled.ScheduledJobExecution.ScheduledJobExecution.Status;
import com.rumpus.common.util.Pair;
import com.rumpus.common.util.JdbcUtils;

public class ScheduledJobExecutionRowMapper
        extends
            AbstractJdbcRowMapper<ScheduledJobExecution> {

    // =========================================================================
    // Database Columns
    // =========================================================================

    private static final String ID = "id";
    private static final String JOB_ID = "job_id";
    // private static final String JOB_KEY = "job_key";
    private static final String STATUS = "status";
    private static final String STARTED_AT = "started_at";
    private static final String COMPLETED_AT = "completed_at";
    private static final String RESULT = "result";
    private static final String ERROR_MESSAGE = "error_message";
    private static final String DURATION_MS = "duration_ms";
    private static final String CREATED_AT = "created_at";

    private ScheduledJobExecutionRowMapper() {
    }

    public static ScheduledJobExecutionRowMapper create() {
        return new ScheduledJobExecutionRowMapper();
    }

    // =========================================================================
    // Mapping
    // =========================================================================

    @Override
    protected Function<Pair<ResultSet, Integer>, ScheduledJobExecution> initMapperFunction() {

        return resultSetAndRow -> {

            ResultSet rs = resultSetAndRow.getFirst();
            int row = resultSetAndRow.getSecond();

            try {
                // Identity
                UUID id = JdbcUtils.readUuid(rs, ID);
                UUID jobId = JdbcUtils.readUuid(rs, JOB_ID);

                // Job information
                // String jobKey = rs.getString(JOB_KEY);

                // Execution status
                String statusValue = rs.getString(STATUS);
                Status status = statusValue != null
                        ? Status.valueOf(statusValue)
                        : null;

                // Execution timestamps
                Instant startedAt = JdbcUtils.readInstant(rs, STARTED_AT);
                Instant completedAt = JdbcUtils.readInstant(rs, COMPLETED_AT);
                Instant createdAt = JdbcUtils.readInstant(rs, CREATED_AT);

                // Execution result and error information
                Map<String, Object> result = JdbcUtils.readJsonMap(rs, RESULT);
                String errorMessage = rs.getString(ERROR_MESSAGE);

                // Execution duration
                Long durationMs = JdbcUtils.readLong(rs, DURATION_MS);

                // Build model
                ScheduledJobExecution scheduledJobExecution = new ScheduledJobExecution();

                scheduledJobExecution.setId(id);
                scheduledJobExecution.setJobId(jobId);
                // scheduledJobExecution.setJobKey(jobKey);
                scheduledJobExecution.setStatus(status);
                scheduledJobExecution.setStartedAt(startedAt);
                scheduledJobExecution.setCompletedAt(completedAt);
                scheduledJobExecution.setCreatedAt(createdAt);
                scheduledJobExecution.setResult(
                        result != null ? result : new HashMap<>());
                scheduledJobExecution.setErrorMessage(errorMessage);
                scheduledJobExecution.setDurationMs(durationMs);

                return scheduledJobExecution;

            } catch (SQLException | IllegalArgumentException e) {

                throw new IllegalStateException(
                        "Failed to map scheduled job execution from database row " + row,
                        e);
            }
        };
    }
}
