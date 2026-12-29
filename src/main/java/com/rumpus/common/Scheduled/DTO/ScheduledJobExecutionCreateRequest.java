
package com.rumpus.common.Scheduled.DTO;

import java.util.UUID;

import com.rumpus.common.DTO.ICreateRequest;
import com.rumpus.common.Scheduled.ScheduledJobExecution.ScheduledJobExecution;

/**
 * Request DTO for manually triggering a scheduled job.
 *
 * Identifies the scheduled job to execute. Execution status, timestamps,
 * results, and errors are managed internally by the scheduler.
 */
public record ScheduledJobExecutionCreateRequest(
        UUID jobId)
        implements
            ICreateRequest<ScheduledJobExecution> {

    @Override
    public ScheduledJobExecution toModel() {
        ScheduledJobExecution jobExecution = new ScheduledJobExecution();
        jobExecution.setJobId(jobId);
        return jobExecution;
    }
}
