package com.rumpus.common.Scheduled.ScheduledJobExecution;

import java.sql.ResultSet;
import java.sql.SQLException;

import org.springframework.jdbc.core.RowMapper;

import com.rumpus.common.Scheduled.ScheduledJobExecution.ScheduledJobExecution.Status;

/**
 * Maps aggregate scheduled job execution counts into status-count records.
 */
public class ScheduledJobExecutionStatusCountRowMapper
        implements RowMapper<ScheduledJobExecutionStatusCount> {

    private static final String STATUS = "status";
    private static final String EXECUTION_COUNT = "execution_count";

    @Override
    public ScheduledJobExecutionStatusCount mapRow(
            ResultSet resultSet,
            int rowNum) throws SQLException {

        String statusValue = resultSet.getString(STATUS);

        if (statusValue == null) {
            throw new SQLException(
                    "Scheduled job execution aggregate contains a null status.");
        }

        Status status;

        try {
            status = Status.valueOf(statusValue);
        } catch (IllegalArgumentException e) {
            throw new SQLException(
                    "Unrecognized scheduled job execution status: "
                            + statusValue,
                    e);
        }

        long count = resultSet.getLong(EXECUTION_COUNT);

        if (resultSet.wasNull()) {
            throw new SQLException(
                    "Scheduled job execution aggregate contains a null count.");
        }

        return new ScheduledJobExecutionStatusCount(status, count);
    }
}
