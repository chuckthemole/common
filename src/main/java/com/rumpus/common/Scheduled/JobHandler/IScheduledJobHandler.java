package com.rumpus.common.Scheduled.JobHandler;

import java.util.Map;

import com.rumpus.common.Scheduled.ScheduledJob.ScheduledJob;

/**
 * Contract implemented by individual scheduled job handlers.
 *
 * Each handler identifies the job it supports and implements its execution
 * logic.
 */
public interface IScheduledJobHandler {

    /**
     * Returns the stable job key associated with this handler.
     */
    String getJobKey();

    /**
     * Executes the scheduled job.
     *
     * @param job
     *            scheduled job configuration
     * @return structured execution result
     * @throws Exception
     *                   if execution fails
     */
    Map<String, Object> execute(ScheduledJob job) throws Exception;
}
