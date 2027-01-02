package com.rumpus.common.Log.Execution;

import java.util.Objects;
import java.util.UUID;

import org.slf4j.MDC;

/**
 * ExecutionLogContext
 * -----------------------------------------------------------------------------
 *
 * Provides thread-scoped logging context for executions.
 *
 * The execution ID is stored in SLF4J's Mapped Diagnostic Context (MDC),
 * allowing logging infrastructure to associate log events with the execution
 * that produced them.
 *
 * This allows execution-specific logging to coexist with normal application
 * logging without requiring execution handlers to use a separate logger.
 *
 * Responsibilities:
 * - Establish the current execution ID.
 * - Expose the current execution ID.
 * - Restore any previously established execution context.
 * - Ensure execution context is removed when its scope ends.
 *
 * Important:
 * MDC is thread-local. Execution context is not automatically propagated
 * to independently created threads or asynchronous tasks.
 *
 * Callers must explicitly propagate the execution ID when dispatching work
 * to another thread.
 *
 * This class does not persist log events or manage log appenders.
 *
 * @author Chuck Thom
 */
public final class ExecutionLogContext {

    // =========================================================================
    // Constants
    // =========================================================================

    /**
     * MDC key used to identify the execution associated with
     * a logging event.
     */
    public static final String MDC_EXECUTION_ID = "executionId";

    // =========================================================================
    // Constructor
    // =========================================================================

    /**
     * Prevent instantiation.
     */
    private ExecutionLogContext() {
        throw new UnsupportedOperationException(
                "ExecutionLogContext cannot be instantiated.");
    }

    // =========================================================================
    // Context Management
    // =========================================================================

    /**
     * Establishes the execution ID for the current thread.
     *
     * If another execution context already exists on the current thread,
     * its value is replaced. The returned scope restores the previous value
     * when closed.
     *
     * Example:
     *
     * try (ExecutionLogContext.Scope ignored =
     * ExecutionLogContext.open(executionId)) {
     *
     * // Logging here is associated with executionId.
     *
     * }
     *
     * @param executionId execution ID
     * @return a scope that restores the previous context when closed
     */
    public static Scope open(UUID executionId) {

        Objects.requireNonNull(
                executionId,
                "Execution ID cannot be null.");

        String previousExecutionId = MDC.get(MDC_EXECUTION_ID);

        MDC.put(
                MDC_EXECUTION_ID,
                executionId.toString());

        return new Scope(previousExecutionId);
    }

    /**
     * Returns the execution ID associated with the current thread.
     *
     * @return execution ID, or null if no execution context exists
     */
    public static UUID getExecutionId() {

        String executionId = MDC.get(MDC_EXECUTION_ID);

        if (executionId == null || executionId.isBlank()) {
            return null;
        }

        try {
            return UUID.fromString(executionId);

        } catch (IllegalArgumentException exception) {
            throw new IllegalStateException(
                    "Invalid execution ID found in MDC: "
                            + executionId,
                    exception);
        }
    }

    /**
     * Returns whether the current thread has an execution context.
     *
     * @return true when an execution ID is present
     */
    public static boolean hasExecutionContext() {
        return MDC.get(MDC_EXECUTION_ID) != null;
    }

    /**
     * Removes the execution context from the current thread.
     *
     * Use this only when deliberately clearing the current context.
     * Prefer {@link #open(UUID)} with try-with-resources for normal execution
     * lifecycle management, because it restores any previous context.
     */
    public static void clear() {
        MDC.remove(MDC_EXECUTION_ID);
    }

    // =========================================================================
    // Scope
    // =========================================================================

    /**
     * Represents a scoped execution logging context.
     *
     * Closing the scope restores the MDC value that existed before the
     * context was opened.
     *
     * This supports nested execution contexts without accidentally losing
     * the outer context.
     */
    public static final class Scope implements AutoCloseable {

        private final String previousExecutionId;

        private boolean closed;

        private Scope(String previousExecutionId) {
            this.previousExecutionId = previousExecutionId;
        }

        /**
         * Restores the previous execution context.
         *
         * This operation is idempotent. Closing a scope more than once
         * does not modify the MDC after the first close.
         */
        @Override
        public void close() {

            if (closed) {
                return;
            }

            if (previousExecutionId == null) {
                MDC.remove(MDC_EXECUTION_ID);

            } else {
                MDC.put(
                        MDC_EXECUTION_ID,
                        previousExecutionId);
            }

            closed = true;
        }
    }
}