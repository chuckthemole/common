package com.rumpus.common.Log.Execution.ExecutionLogEntry;

import com.rumpus.common.Dao.jdbc.AbstractJdbcRowMapper;
import com.rumpus.common.util.JdbcUtils;
import com.rumpus.common.util.Pair;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.Instant;
import java.util.UUID;
import java.util.function.Function;

/**
 * Maps database rows into {@link ExecutionLogEntry} instances.
 *
 * Execution log entries are immutable and are constructed directly
 * from the database column values.
 *
 * @see ExecutionLogEntry
 */
public class ExecutionLogEntryRowMapper
        extends AbstractJdbcRowMapper<ExecutionLogEntry> {

    // =========================================================================
    // Database Columns
    // =========================================================================

    public static final String ID = "id";
    public static final String EXECUTION_ID = "execution_id";
    public static final String TIMESTAMP = "timestamp";
    public static final String LEVEL = "level";
    public static final String LOGGER_NAME = "logger_name";
    public static final String THREAD_NAME = "thread_name";
    public static final String MESSAGE = "message";
    public static final String THROWABLE = "throwable";

    // =========================================================================
    // Constructor / Factory
    // =========================================================================

    private ExecutionLogEntryRowMapper() {
    }

    /**
     * @return configured row mapper
     */
    public static ExecutionLogEntryRowMapper create() {
        return new ExecutionLogEntryRowMapper();
    }

    // =========================================================================
    // Mapping
    // =========================================================================

    @Override
    protected Function<Pair<ResultSet, Integer>, ExecutionLogEntry> initMapperFunction() {

        return resultSetAndRow -> {

            ResultSet rs = resultSetAndRow.getFirst();
            int row = resultSetAndRow.getSecond();

            try {
                UUID id = JdbcUtils.readUuid(rs, ID);
                UUID executionId = JdbcUtils.readUuid(rs, EXECUTION_ID);

                Instant timestamp = JdbcUtils.readInstant(rs, TIMESTAMP);

                String level = rs.getString(LEVEL);
                String loggerName = rs.getString(LOGGER_NAME);
                String threadName = rs.getString(THREAD_NAME);
                String message = rs.getString(MESSAGE);
                String throwable = rs.getString(THROWABLE);

                ExecutionLogEntry entry = new ExecutionLogEntry(
                        executionId,
                        timestamp,
                        level,
                        loggerName,
                        threadName,
                        message,
                        throwable);

                entry.setId(id);

                return entry;

            } catch (SQLException | IllegalArgumentException e) {

                throw new IllegalStateException(
                        "Failed to map execution log entry from database row " + row,
                        e);
            }
        };
    }
}
