package com.rumpus.common.Scheduled.JobHandler;

import com.rumpus.common.Scheduled.ScheduledJob.ScheduledJob;

public interface ICancellableScheduledJobHandler
        extends
            IScheduledJobHandler {

    /**
     * Called when cancellation is requested.
     *
     * @param job
     *            scheduled job configuration
     */
    void cancel(ScheduledJob job);
}
