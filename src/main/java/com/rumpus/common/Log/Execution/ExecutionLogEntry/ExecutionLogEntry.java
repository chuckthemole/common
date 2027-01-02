
package com.rumpus.common.Log.Execution.ExecutionLogEntry;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.rumpus.common.Model.AbstractModel;
import com.rumpus.common.Model.IModelIdManager;
import com.rumpus.common.Model.SqlIdManager;

/**
 * Immutable representation of a single log event belonging to an execution.
 *
 * This class deliberately has no dependency on SLF4J or Logback.
 *
 * Extends AbstractModel so execution log entries integrate with the
 * common Rumpus DAO and persistence architecture.
 */
public final class ExecutionLogEntry extends AbstractModel<ExecutionLogEntry, UUID> {

    @JsonIgnore
    private static SqlIdManager idManager;

    static {
        ExecutionLogEntry.idManager = new SqlIdManager();
    }

    private final UUID executionId;
    private final Instant timestamp;
    private final String level;
    private final String loggerName;
    private final String threadName;
    private final String message;
    private final String throwable;

    /**
     * Creates an immutable execution log entry.
     *
     * @param executionId execution identifier
     * @param timestamp   time the log event occurred
     * @param level       logging level
     * @param loggerName  originating logger name
     * @param threadName  originating thread name
     * @param message     formatted log message
     * @param throwable   formatted exception details, if present
     */
    public ExecutionLogEntry(
            UUID executionId,
            Instant timestamp,
            String level,
            String loggerName,
            String threadName,
            String message,
            String throwable) {

        super();

        this.executionId = Objects.requireNonNull(
                executionId,
                "Execution ID cannot be null.");

        this.timestamp = Objects.requireNonNull(
                timestamp,
                "Log timestamp cannot be null.");

        this.level = requireText(level, "Log level");
        this.loggerName = requireText(loggerName, "Logger name");
        this.threadName = requireText(threadName, "Thread name");

        this.message = Objects.requireNonNull(
                message,
                "Log message cannot be null.");

        this.throwable = throwable;
    }

    private static String requireText(String value, String name) {
        Objects.requireNonNull(value, name + " cannot be null.");

        String normalized = value.trim();

        if (normalized.isEmpty()) {
            throw new IllegalArgumentException(
                    name + " cannot be blank.");
        }

        return normalized;
    }

    public UUID getExecutionId() {
        return executionId;
    }

    public Instant getTimestamp() {
        return timestamp;
    }

    public String getLevel() {
        return level;
    }

    public String getLoggerName() {
        return loggerName;
    }

    public String getThreadName() {
        return threadName;
    }

    public String getMessage() {
        return message;
    }

    public String getThrowable() {
        return throwable;
    }

    @Override
    public int compareTo(ExecutionLogEntry o) {
        return this.timestamp.compareTo(o.timestamp);
    }

    @Override
    public IModelIdManager<UUID> getIdManager() {
        return ExecutionLogEntry.idManager;
    }
}