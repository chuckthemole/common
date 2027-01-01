package com.rumpus.common.Scheduled.JobHandler;

import java.time.Instant;
import java.util.Map;

import com.rumpus.common.Log.CommonLogging;
import com.rumpus.common.Log.ICommonLogger;
import com.rumpus.common.Scheduled.ScheduledJob.ScheduledJob;

/**
 * Long-running test scheduled job handler.
 *
 * Continuously executes until its worker thread is interrupted.
 *
 * Intended for development and testing of:
 * - Long-running execution tracking.
 * - Execution cancellation.
 * - Administrative resolution.
 * - Execution duration and timestamps.
 *
 * IMPORTANT:
 * This handler should only be registered in development/test environments.
 */
public class LongRunningTestScheduledJobHandler implements IScheduledJobHandler {

    private static final ICommonLogger LOGGER = CommonLogging
            .createLogger(LongRunningTestScheduledJobHandler.class);

    private static final String JOB_KEY = "long-running-test-job";

    /**
     * Interval between execution heartbeat messages.
     */
    private static final long HEARTBEAT_INTERVAL_MS = 5_000L;

    @Override
    public String getJobKey() {
        return JOB_KEY;
    }

    /**
     * Executes continuously until interrupted.
     *
     * @param job scheduled job definition
     * @return execution metadata (only when execution completes normally)
     * @throws InterruptedException when execution is interrupted
     */
    @Override
    public Map<String, Object> execute(ScheduledJob job) throws Exception {

        final Instant startedAt = Instant.now();

        long heartbeatCount = 0L;

        LOGGER.infoLevel(
                "Starting long-running test execution: ",
                job.getJobKey());

        try {

            while (true) {

                // Sleep between heartbeat messages to avoid busy-waiting.
                Thread.sleep(HEARTBEAT_INTERVAL_MS);

                heartbeatCount++;

                LOGGER.debugLevel(
                        "Long-running test execution heartbeat. Job: ",
                        job.getJobKey(),
                        ", Heartbeat: ",
                        String.valueOf(heartbeatCount));
            }

        } catch (InterruptedException exception) {

            final Instant completedAt = Instant.now();

            LOGGER.warnLevel(
                    "Long-running test execution interrupted. Job: ",
                    job.getJobKey(),
                    ", Heartbeats: ",
                    String.valueOf(heartbeatCount));

            // Preserve the interrupted state for downstream processing.
            Thread.currentThread().interrupt();

            // Let the scheduler's execution lifecycle handle the interruption.
            throw exception;
        }
    }
}