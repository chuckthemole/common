package com.rumpus.common.Scheduled.ScheduledJobExecutor;

import java.util.UUID;
import java.util.function.Consumer;

import com.rumpus.common.Scheduled.ScheduledJob.ScheduledJob;
import com.rumpus.common.Scheduled.ScheduledJobExecution.ScheduledJobExecution;

public interface IScheduledJobExecutor {

    /**
     * Submit a scheduled job for asynchronous execution.
     *
     * @param job
     *            scheduled job configuration
     * @param execution
     *            execution record
     * @param onCompletion
     *            callback invoked when execution completes
     */
    void execute(
            ScheduledJob job,
            ScheduledJobExecution execution,
            Consumer<ScheduledJobExecution> onCompletion);

    /**
     * Request cancellation of an active execution.
     *
     * @param executionId
     *            execution ID
     * @return true if cancellation was requested
     */
    boolean cancelExecution(UUID executionId);
}
