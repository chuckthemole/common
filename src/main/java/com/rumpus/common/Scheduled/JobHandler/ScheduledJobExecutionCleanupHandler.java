package com.rumpus.common.Scheduled.JobHandler;

import java.util.Map;

import com.rumpus.common.Log.CommonLogging;
import com.rumpus.common.Log.ICommonLogger;
import com.rumpus.common.Scheduled.ScheduledJob.ScheduledJob;
import com.rumpus.common.Scheduled.Service.IScheduledJobExecutionService;

public class ScheduledJobExecutionCleanupHandler implements IScheduledJobHandler {

    private static final ICommonLogger LOGGER = CommonLogging.createLogger(
            ScheduledJobExecutionCleanupHandler.class);

    private static final String PREFIX = "[ScheduledJobExecutionCleanupHandler]";

    private static final String JOB_KEY = "scheduled-job-execution-cleanup";

    private final IScheduledJobExecutionService executionService;

    public ScheduledJobExecutionCleanupHandler(
            IScheduledJobExecutionService executionService) {
        this.executionService = executionService;
    }

    @Override
    public String getJobKey() {
        return ScheduledJobExecutionCleanupHandler.JOB_KEY;
    }

    @Override
    public Map<String, Object> execute(ScheduledJob job) throws Exception {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'execute'");
    }

}
