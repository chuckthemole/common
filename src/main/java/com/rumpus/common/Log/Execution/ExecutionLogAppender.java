package com.rumpus.common.Log.Execution;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

import com.rumpus.common.Log.Execution.ExecutionLogEntry.ExecutionLogEntry;
import com.rumpus.common.Log.Execution.Publisher.IExecutionLogPublisher;

import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.classic.spi.ThrowableProxyUtil;
import ch.qos.logback.core.AppenderBase;

/**
 * Logback appender that captures log events associated with an execution.
 *
 * Events without a valid executionId MDC value are ignored.
 *
 * The appender does not persist or stream events itself. It delegates
 * those responsibilities to IExecutionLogPublisher.
 */
public final class ExecutionLogAppender
        extends AppenderBase<ILoggingEvent> {

    private volatile IExecutionLogPublisher publisher;

    /**
     * Supplies the publisher used to process captured events.
     *
     * Must be called before the appender is started.
     */
    public void setPublisher(IExecutionLogPublisher publisher) {
        if (isStarted()) {
            throw new IllegalStateException(
                    "Cannot change execution log publisher after appender start.");
        }

        this.publisher = publisher;
    }

    @Override
    public void start() {
        if (publisher == null) {
            addError(
                    "Cannot start ExecutionLogAppender: publisher has not been configured.");
            return;
        }

        super.start();
    }

    @Override
    protected void append(ILoggingEvent event) {
        if (event == null) {
            return;
        }

        try {
            Map<String, String> mdc = event.getMDCPropertyMap();

            if (mdc == null) {
                return;
            }

            String executionIdValue = mdc.get(
                    ExecutionLogContext.MDC_EXECUTION_ID);

            if (executionIdValue == null || executionIdValue.isBlank()) {
                return;
            }

            UUID executionId;

            try {
                executionId = UUID.fromString(executionIdValue);
            } catch (IllegalArgumentException exception) {
                /*
                 * Invalid execution context should not interfere with
                 * normal application logging.
                 */
                return;
            }

            ExecutionLogEntry entry = this.createEntry(event, executionId);

            IExecutionLogPublisher currentPublisher = publisher;

            if (currentPublisher != null) {
                currentPublisher.publish(entry);
            }

        } catch (RuntimeException exception) {
            /*
             * Never allow an execution logging failure to break the
             * application's normal logging pipeline.
             *
             * AppenderBase status reporting does not route through SLF4J.
             */
            addError("Failed to capture execution log event.", exception);
        }
    }

    private ExecutionLogEntry createEntry(
            ILoggingEvent event,
            UUID executionId) {
        String message = event.getFormattedMessage();

        if (message == null) {
            message = "";
        }

        String loggerName = event.getLoggerName();

        if (loggerName == null || loggerName.isBlank()) {
            loggerName = "unknown";
        }

        String threadName = event.getThreadName();

        if (threadName == null || threadName.isBlank()) {
            threadName = "unknown";
        }

        Level level = event.getLevel();

        String levelName = level == null
                ? "UNKNOWN"
                : level.toString();

        String throwable = null;

        if (event.getThrowableProxy() != null) {
            throwable = ThrowableProxyUtil.asString(
                    event.getThrowableProxy());
        }

        ExecutionLogEntry entry = new ExecutionLogEntry(
                executionId,
                Instant.ofEpochMilli(event.getTimeStamp()),
                levelName,
                loggerName,
                threadName,
                message,
                throwable);
        entry.generateId();
        return entry;
    }
}