package com.rumpus.common.Log.Execution.Publisher;

import java.util.Objects;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.LongAdder;

import jakarta.annotation.PreDestroy;

import org.springframework.context.ApplicationEventPublisher;

import com.rumpus.common.Log.Execution.ExecutionLogPublishedEvent;
import com.rumpus.common.Log.Execution.ExecutionLogEntry.ExecutionLogEntry;

/**
 * Asynchronously publishes execution log entries to persistence and
 * live-streaming pipelines.
 *
 * Two independent bounded worker queues ensure that slow persistence
 * operations do not delay live notifications, and vice versa.
 *
 * The publish() method is intentionally non-blocking.
 */
public class ExecutionLogPublisher implements IExecutionLogPublisher {

    private final IExecutionLogStore executionLogStore;
    private final ApplicationEventPublisher applicationEventPublisher;

    private final ThreadPoolExecutor persistenceExecutor;
    private final ThreadPoolExecutor streamingExecutor;

    private final LongAdder persistenceRejected = new LongAdder();
    private final LongAdder streamingRejected = new LongAdder();

    private final LongAdder persistenceFailures = new LongAdder();
    private final LongAdder streamingFailures = new LongAdder();

    private volatile boolean accepting = true;

    public ExecutionLogPublisher(
            IExecutionLogStore executionLogStore,
            ApplicationEventPublisher applicationEventPublisher,
            int queueCapacity) {
        this.executionLogStore = Objects.requireNonNull(
                executionLogStore,
                "Execution log store cannot be null.");

        this.applicationEventPublisher = Objects.requireNonNull(
                applicationEventPublisher,
                "Application event publisher cannot be null.");

        if (queueCapacity < 1) {
            throw new IllegalArgumentException(
                    "Execution log queue capacity must be greater than zero.");
        }

        this.persistenceExecutor = createExecutor(
                queueCapacity,
                "execution-log-persistence");

        this.streamingExecutor = createExecutor(
                queueCapacity,
                "execution-log-streaming");
    }

    /**
     * Attempts to enqueue an entry for both persistence and streaming.
     *
     * This method never waits for either worker to finish.
     */
    @Override
    public boolean publish(ExecutionLogEntry entry) {
        Objects.requireNonNull(entry, "Execution log entry cannot be null.");

        if (!accepting) {
            persistenceRejected.increment();
            streamingRejected.increment();
            return false;
        }

        boolean persistenceAccepted = submitPersistence(entry);
        boolean streamingAccepted = submitStreaming(entry);

        return persistenceAccepted && streamingAccepted;
    }

    private boolean submitPersistence(ExecutionLogEntry entry) {
        try {
            persistenceExecutor.execute(() -> persist(entry));
            return true;
        } catch (RejectedExecutionException exception) {
            persistenceRejected.increment();
            return false;
        }
    }

    private boolean submitStreaming(ExecutionLogEntry entry) {
        try {
            streamingExecutor.execute(() -> stream(entry));
            return true;
        } catch (RejectedExecutionException exception) {
            streamingRejected.increment();
            return false;
        }
    }

    private void persist(ExecutionLogEntry entry) {
        try {
            executionLogStore.save(entry);
        } catch (RuntimeException exception) {
            /*
             * Do not log this exception through SLF4J.
             *
             * Doing so could recursively feed the execution logging
             * pipeline. Track failures using metrics instead.
             */
            persistenceFailures.increment();
        }
    }

    private void stream(ExecutionLogEntry entry) {
        try {
            applicationEventPublisher.publishEvent(
                    new ExecutionLogPublishedEvent(entry));
        } catch (RuntimeException exception) {
            /*
             * A streaming listener failure must not terminate the worker
             * or interfere with persistence.
             */
            streamingFailures.increment();
        }
    }

    private ThreadPoolExecutor createExecutor(
            int queueCapacity,
            String threadName) {
        ThreadFactory threadFactory = runnable -> {
            Thread thread = new Thread(runnable, threadName);
            thread.setDaemon(false);
            thread.setUncaughtExceptionHandler((failedThread, exception) -> {
                /*
                 * Intentionally avoid logging here to prevent recursion.
                 * Individual tasks already handle RuntimeException.
                 */
            });
            return thread;
        };

        return new ThreadPoolExecutor(
                1,
                1,
                0L,
                TimeUnit.MILLISECONDS,
                new ArrayBlockingQueue<>(queueCapacity),
                threadFactory,
                new ThreadPoolExecutor.AbortPolicy());
    }

    /**
     * Number of entries rejected by the persistence queue.
     */
    public long getPersistenceRejectedCount() {
        return persistenceRejected.sum();
    }

    /**
     * Number of entries rejected by the streaming queue.
     */
    public long getStreamingRejectedCount() {
        return streamingRejected.sum();
    }

    /**
     * Number of persistence operations that failed.
     */
    public long getPersistenceFailureCount() {
        return persistenceFailures.sum();
    }

    /**
     * Number of live-streaming event publications that failed.
     */
    public long getStreamingFailureCount() {
        return streamingFailures.sum();
    }

    /**
     * Gracefully shuts down both worker queues.
     */
    @PreDestroy
    public void shutdown() {
        accepting = false;

        shutdownExecutor(persistenceExecutor);
        shutdownExecutor(streamingExecutor);
    }

    private void shutdownExecutor(ThreadPoolExecutor executor) {
        executor.shutdown();

        try {
            if (!executor.awaitTermination(10, TimeUnit.SECONDS)) {
                executor.shutdownNow();

                if (!executor.awaitTermination(5, TimeUnit.SECONDS)) {
                    // No logging here; shutdown must not recurse.
                }
            }
        } catch (InterruptedException exception) {
            executor.shutdownNow();
            Thread.currentThread().interrupt();
        }
    }
}