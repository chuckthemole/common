package com.rumpus.common.Scheduled.Job;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;

import com.rumpus.common.Log.CommonLogging;
import com.rumpus.common.Log.ICommonLogger;
import com.rumpus.common.Scheduled.IScheduledJobHandler;
import com.rumpus.common.Scheduled.ScheduledJob.ScheduledJob;

/**
 * Test scheduled job handler.
 *
 * Executes a simple test operation and returns execution metadata. Intended for
 * validating scheduled job registration, execution, and persistence.
 */
public class TestScheduledJobHandler implements IScheduledJobHandler {

    private static final ICommonLogger LOGGER = CommonLogging
            .createLogger(TestScheduledJobHandler.class);

    private static final String JOB_KEY = "test-job";

    @Override
    public String getJobKey() {
        return JOB_KEY;
    }

    @Override
    public Map<String, Object> execute(ScheduledJob job) throws Exception {

        Instant startedAt = Instant.now();

        LOGGER.infoLevel(
                "Executing test scheduled job: {",
                job.getJobKey(), "}");

        Map<String, Object> result = new LinkedHashMap<>();

        result.put("jobKey", job.getJobKey());
        result.put("message", "Test scheduled job executed successfully");
        result.put("startedAt", startedAt.toString());
        result.put("completedAt", Instant.now().toString());
        result.put("successful", true);

        LOGGER.infoLevel(
                "Test scheduled job completed successfully: {",
                job.getJobKey(), "}");

        return result;
    }
}
