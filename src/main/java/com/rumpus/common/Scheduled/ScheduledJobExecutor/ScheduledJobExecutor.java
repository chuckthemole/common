package com.rumpus.common.Scheduled.ScheduledJobExecutor;

import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.CancellationException;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.FutureTask;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Consumer;

import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.task.AsyncTaskExecutor;

import com.rumpus.common.Log.CommonLogging;
import com.rumpus.common.Log.ICommonLogger;
import com.rumpus.common.Log.Execution.ExecutionLogContext;
import com.rumpus.common.Scheduled.ScheduledJobRegistry;
import com.rumpus.common.Scheduled.JobHandler.IScheduledJobHandler;
import com.rumpus.common.Scheduled.ScheduledJob.ScheduledJob;
import com.rumpus.common.Scheduled.ScheduledJobExecution.ScheduledJobExecution;

public class ScheduledJobExecutor implements IScheduledJobExecutor {

    private static final ICommonLogger LOGGER = CommonLogging
            .createLogger(ScheduledJobExecutor.class);

    private static final String PREFIX = "[ScheduledJobExecutor]";

    // =========================================================================
    // Dependencies
    // =========================================================================

    private final AsyncTaskExecutor taskExecutor;

    /**
     * Provides the handler registry lazily.
     *
     * Resolving the registry during executor construction would create a circular
     * dependency through handlers that depend on the execution service.
     */
    private final ObjectProvider<ScheduledJobRegistry> registryProvider;

    // =========================================================================
    // State
    // =========================================================================

    private final IScheduledJobExecutionTracker executionTracker;
    private final Map<UUID, TrackedExecution> runningExecutions = new ConcurrentHashMap<>();

    public ScheduledJobExecutor(
            @Qualifier("scheduledJobExecutorPool") AsyncTaskExecutor taskExecutor,
            ObjectProvider<ScheduledJobRegistry> registryProvider,
            IScheduledJobExecutionTracker executionTracker) {

        this.taskExecutor = Objects.requireNonNull(
                taskExecutor,
                "Task executor cannot be null.");

        this.registryProvider = Objects.requireNonNull(
                registryProvider,
                "Handler registry provider cannot be null.");

        this.executionTracker = Objects.requireNonNull(
                executionTracker,
                "Execution tracker cannot be null.");
    }

    // =========================================================================
    // Execution
    // =========================================================================

    @Override
    public void execute(
            ScheduledJob job,
            ScheduledJobExecution execution,
            Consumer<ScheduledJobExecution> onCompletion) {

        Objects.requireNonNull(job, "Scheduled job cannot be null.");
        Objects.requireNonNull(execution, "Execution cannot be null.");
        Objects.requireNonNull(onCompletion, "Completion callback cannot be null.");

        UUID executionId = execution.getId();

        if (executionId == null) {
            throw new IllegalArgumentException(
                    "Execution must be persisted before submission.");
        }

        String jobKey = job.getJobKey();

        if (jobKey == null || jobKey.isBlank()) {
            throw new IllegalArgumentException(
                    "Scheduled job must have a valid job key.");
        }

        LOGGER.infoLevel(
                PREFIX,
                "Submitting execution: ",
                executionId.toString(),
                " for job: ",
                jobKey);

        /*
         * Create the tracked execution and its FutureTask before submission.
         *
         * This is important: the execution must be registered before the executor can
         * begin running it.
         */
        TrackedExecution trackedExecution = new TrackedExecution(
                job,
                execution,
                onCompletion);

        FutureTask<Void> futureTask = new FutureTask<>(
                trackedExecution,
                null);

        trackedExecution.setFuture(futureTask);

        /*
         * Register locally first so cancellation can locate the actual task.
         */
        TrackedExecution existing = this.runningExecutions.putIfAbsent(
                executionId,
                trackedExecution);

        if (existing != null) {
            throw new IllegalStateException(
                    "An execution with this ID is already registered: " + executionId);
        }

        /*
         * Register in the shared tracker for monitoring and recovery.
         */
        try {

            this.executionTracker.register(executionId, jobKey);

        } catch (RuntimeException ex) {

            this.runningExecutions.remove(executionId, trackedExecution);

            LOGGER.errorLevel(
                    PREFIX,
                    "Failed to register execution with tracker: ",
                    executionId.toString(),
                    ex.toString());

            throw ex;
        }

        try {

            this.taskExecutor.execute(futureTask);

            LOGGER.debugLevel(
                    PREFIX,
                    "Execution submitted successfully: ",
                    executionId.toString());

        } catch (RuntimeException ex) {

            LOGGER.errorLevel(
                    PREFIX,
                    "Failed to submit execution: ",
                    executionId.toString(),
                    ex.toString());

            trackedExecution.failBeforeStart(ex);

            throw ex;
        }
    }

    // =========================================================================
    // Cancellation
    // =========================================================================

    @Override
    public boolean cancelExecution(UUID executionId) {

        Objects.requireNonNull(
                executionId,
                "Execution ID cannot be null.");

        LOGGER.infoLevel(
                PREFIX,
                "Cancellation requested for execution: ",
                executionId.toString());

        TrackedExecution trackedExecution = this.runningExecutions.get(executionId);

        if (trackedExecution == null) {

            LOGGER.warnLevel(
                    PREFIX,
                    "No active task found for execution: ",
                    executionId.toString());

            return false;
        }

        return trackedExecution.cancel();
    }

    // =========================================================================
    // Monitoring
    // =========================================================================

    /**
     * Returns the number of executions currently tracked.
     *
     * Includes queued and running executions.
     */
    public int getTrackedExecutionCount() {
        return this.executionTracker.getTrackedCount();
    }

    /**
     * Backward-compatible method.
     *
     * @deprecated Use getTrackedExecutionCount().
     */
    @Deprecated
    public int getRunningExecutionCount() {
        return this.getTrackedExecutionCount();
    }

    /**
     * Determines whether an execution is currently running or has received a
     * cancellation request.
     *
     * Queued executions are not considered running.
     */
    public boolean isRunning(UUID executionId) {

        if (executionId == null) {
            return false;
        }

        TrackedExecution trackedExecution = this.runningExecutions.get(executionId);

        return trackedExecution != null
                && trackedExecution.isRunning();
    }

    /**
     * Determines whether an execution is currently tracked, including executions
     * waiting in the executor queue.
     */
    public boolean isTracked(UUID executionId) {
        return this.executionTracker.isTracked(executionId);
    }

    // =========================================================================
    // Tracked Execution
    // =========================================================================

    /**
     * Wraps an individual execution and manages its lifecycle.
     *
     * This class coordinates:
     *
     * - Queued execution cancellation. - Running execution interruption. -
     * Completion callback invocation. - Removal from the tracking map.
     *
     * Completion is processed exactly once.
     */
    private final class TrackedExecution implements Runnable {

        private final ScheduledJob job;

        private final ScheduledJobExecution execution;

        private final Consumer<ScheduledJobExecution> onCompletion;

        private final UUID executionId;

        private final String jobKey;

        private final AtomicReference<ExecutionState> state = new AtomicReference<>(
                ExecutionState.QUEUED);

        private final AtomicBoolean completionInvoked = new AtomicBoolean(false);

        private volatile FutureTask<Void> future;

        private TrackedExecution(
                ScheduledJob job,
                ScheduledJobExecution execution,
                Consumer<ScheduledJobExecution> onCompletion) {

            this.job = job;
            this.execution = execution;
            this.onCompletion = onCompletion;

            this.executionId = execution.getId();
            this.jobKey = job.getJobKey();
        }

        /**
         * Assigns the FutureTask before the execution is registered.
         */
        private void setFuture(FutureTask<Void> future) {

            this.future = Objects.requireNonNull(
                    future,
                    "Future cannot be null.");
        }

        // =====================================================================
        // Worker Execution
        // =====================================================================

        @Override
        public void run() {

            /*
             * If cancellation won the race while this task was queued, do not execute the
             * handler.
             */
            if (!this.state.compareAndSet(
                    ExecutionState.QUEUED,
                    ExecutionState.RUNNING)) {

                LOGGER.infoLevel(
                        PREFIX,
                        "Execution will not start because its state changed: ",
                        this.executionId.toString());

                return;
            }

            try (ExecutionLogContext.Scope ignored = ExecutionLogContext.open(this.executionId)) {

                /*
                 * Associate all logs produced during this execution with its UUID.
                 *
                 * The scope automatically restores any previously established execution
                 * context when this method exits, including when an exception occurs.
                 */
                LOGGER.infoLevel(
                        PREFIX,
                        "Execution logging context established: ",
                        this.executionId.toString());

                LOGGER.infoLevel(
                        PREFIX,
                        "Starting execution: ",
                        this.executionId.toString(),
                        " for job: ",
                        this.jobKey);

                /*
                 * Resolve the registry only when execution begins.
                 *
                 * This prevents the executor from requiring the registry during bean
                 * construction, breaking the circular dependency.
                 */
                ScheduledJobRegistry handlerRegistry = registryProvider.getObject();
                IScheduledJobHandler handler = handlerRegistry.getHandler(this.jobKey);

                if (handler == null) {
                    throw new IllegalStateException(
                            "No handler registered for job: " + this.jobKey);
                }

                Map<String, Object> result = handler.execute(this.job);

                /*
                 * A handler that completes normally is considered successful, even if a
                 * cancellation request was made while it ran.
                 *
                 * The handler may have ignored interruption or completed before it observed the
                 * interrupt.
                 */
                this.execution.markSuccess(result);

                LOGGER.infoLevel(
                        PREFIX,
                        "Execution completed successfully: ",
                        this.executionId.toString());

            } catch (InterruptedException ex) {

                /*
                 * Restore the interrupt flag so downstream code and the executor thread can
                 * observe the interruption.
                 */
                Thread.currentThread().interrupt();

                this.markCancelled(
                        "Execution interrupted.");

                LOGGER.infoLevel(
                        PREFIX,
                        "Execution interrupted: ",
                        this.executionId.toString());

            } catch (CancellationException ex) {

                this.markCancelled(
                        "Execution cancelled.");

                LOGGER.infoLevel(
                        PREFIX,
                        "Execution cancelled: ",
                        this.executionId.toString());

            } catch (Exception ex) {

                this.execution.markFailed(ex);

                LOGGER.errorLevel(
                        PREFIX,
                        "Execution failed: ",
                        this.executionId.toString(),
                        ex.toString());

            } catch (Error error) {

                /*
                 * Record fatal errors before allowing them to propagate. FutureTask will
                 * capture the thrown error.
                 */
                this.execution.markFailed(error);

                LOGGER.errorLevel(
                        PREFIX,
                        "Fatal error during execution: ",
                        this.executionId.toString(),
                        error.toString());

                throw error;

            } finally {

                /*
                 * Complete the tracked execution regardless of whether the handler succeeded,
                 * failed, was cancelled, or encountered a fatal error.
                 */
                this.complete();
            }
        }

        // =====================================================================
        // Cancellation
        // =====================================================================

        /**
         * Requests cancellation of this execution.
         *
         * Queued executions are cancelled immediately because their handler has not
         * started.
         *
         * Running executions are interrupted. Their completion callback executes only
         * after the worker actually exits.
         */
        private boolean cancel() {

            while (true) {

                ExecutionState currentState = this.state.get();

                switch (currentState) {

                    case QUEUED:

                        /*
                         * Win the race against the worker starting.
                         */
                        if (!this.state.compareAndSet(
                                ExecutionState.QUEUED,
                                ExecutionState.CANCELLED_BEFORE_START)) {

                            continue;
                        }

                        LOGGER.infoLevel(
                                PREFIX,
                                "Cancelling queued execution: ",
                                this.executionId.toString());

                        /*
                         * Prevent FutureTask from invoking the worker. Completion must be handled
                         * manually because the worker's finally block will not run.
                         */
                        this.future.cancel(false);

                        this.markCancelled(
                                "Execution cancelled before starting.");

                        this.complete();

                        return true;

                    case RUNNING:

                        /*
                         * Record the cancellation request before interrupting the worker.
                         */
                        if (!this.state.compareAndSet(
                                ExecutionState.RUNNING,
                                ExecutionState.CANCEL_REQUESTED)) {

                            continue;
                        }

                        LOGGER.infoLevel(
                                PREFIX,
                                "Interrupting running execution: ",
                                this.executionId.toString());

                        boolean interruptRequested = this.future.cancel(true);

                        LOGGER.debugLevel(
                                PREFIX,
                                "Interrupt request result for execution: ",
                                this.executionId.toString(),
                                " = ",
                                String.valueOf(interruptRequested));

                        /*
                         * Do not mark the execution CANCELLED here.
                         *
                         * The worker must exit and invoke complete().
                         */
                        return true;

                    case CANCEL_REQUESTED:

                        LOGGER.debugLevel(
                                PREFIX,
                                "Cancellation already requested for execution: ",
                                this.executionId.toString());

                        return false;

                    case CANCELLED_BEFORE_START:
                    case COMPLETED:

                        return false;

                    default:

                        LOGGER.warnLevel(
                                PREFIX,
                                "Unexpected execution state during cancellation: ",
                                this.executionId.toString());

                        return false;
                }
            }
        }

        /**
         * Handles cancellation of an execution.
         */
        private void markCancelled(String message) {

            try {

                this.execution.markCancelled(message);

            } catch (Exception ex) {

                LOGGER.errorLevel(
                        PREFIX,
                        "Failed to mark execution as cancelled: ",
                        this.executionId.toString(),
                        ex.toString());

                /*
                 * Do not silently lose the original lifecycle error. The completion callback
                 * will still be attempted.
                 */
            }
        }

        // =====================================================================
        // Submission Failure
        // =====================================================================

        /**
         * Handles a failure occurring before the worker starts.
         *
         * For example, the executor may reject a submission because its thread pool or
         * queue is full.
         */
        private void failBeforeStart(Exception exception) {

            if (!this.state.compareAndSet(
                    ExecutionState.QUEUED,
                    ExecutionState.COMPLETED)) {

                return;
            }

            try {

                this.execution.markFailed(exception);

            } catch (Exception ex) {

                LOGGER.errorLevel(
                        PREFIX,
                        "Failed to record submission failure: ",
                        this.executionId.toString(),
                        ex.toString());
            }

            this.invokeCompletionCallback();
        }

        // =====================================================================
        // Completion
        // =====================================================================

        /**
         * Finalizes an execution and invokes its callback exactly once.
         */
        private void complete() {

            this.state.set(ExecutionState.COMPLETED);

            this.invokeCompletionCallback();
        }

        /**
         * Removes the execution from tracking and invokes the completion callback
         * exactly once.
         */
        private void invokeCompletionCallback() {

            if (!this.completionInvoked.compareAndSet(false, true)) {
                return;
            }

            LOGGER.debugLevel(
                    PREFIX,
                    "Finalizing execution: ",
                    this.executionId.toString());

            /*
             * Remove the execution from both tracking mechanisms.
             */
            runningExecutions.remove(this.executionId, this);

            try {

                executionTracker.unregister(this.executionId);

            } catch (Exception ex) {

                LOGGER.errorLevel(
                        PREFIX,
                        "Failed to unregister execution from tracker: ",
                        this.executionId.toString(),
                        ex.toString());

            }

            /*
             * Always attempt the completion callback, even if tracker cleanup fails.
             */
            try {

                this.onCompletion.accept(this.execution);

            } catch (Exception ex) {

                LOGGER.errorLevel(
                        PREFIX,
                        "Failed to process execution completion: ",
                        this.executionId.toString(),
                        ex.toString());
            }
        }

        // =====================================================================
        // State
        // =====================================================================

        private boolean isRunning() {

            ExecutionState currentState = this.state.get();

            return currentState == ExecutionState.RUNNING
                    || currentState == ExecutionState.CANCEL_REQUESTED;
        }
    }

    // =========================================================================
    // Execution State
    // =========================================================================

    private enum ExecutionState {

        QUEUED,

        RUNNING,

        CANCEL_REQUESTED,

        CANCELLED_BEFORE_START,

        COMPLETED
    }
}
