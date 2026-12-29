package com.rumpus.common.Scheduled.Service;

import java.util.List;
import java.util.UUID;

import com.rumpus.common.Scheduled.DTO.ScheduledJobExecutionCreateRequest;
import com.rumpus.common.Scheduled.DTO.ScheduledJobExecutionResponse;
import com.rumpus.common.Scheduled.DTO.ScheduledJobExecutionUpdateRequest;
import com.rumpus.common.Scheduled.ScheduledJob.ScheduledJob;
import com.rumpus.common.Scheduled.ScheduledJobExecution.ScheduledJobExecution;
import com.rumpus.common.Scheduled.ScheduledJobExecution.ScheduledJobExecution.Status;
import com.rumpus.common.Service.DtoService.IDtoService;

public interface IScheduledJobExecutionService
        extends
            IDtoService<ScheduledJobExecution, UUID, ScheduledJobExecutionCreateRequest, ScheduledJobExecutionUpdateRequest, ScheduledJobExecutionResponse> {

    /**
     *
     * @param execution
     * @return response
     */
    ScheduledJobExecutionResponse createExecution(ScheduledJobExecution execution);

    /**
     *
     * @param execution
     * @return response
     */
    ScheduledJobExecutionResponse updateExecution(ScheduledJobExecution execution);

    /**
     *
     * @param jobId
     *            {@link ScheduledJob} id
     * @return execution response associate with the scheduled job
     */
    ScheduledJobExecutionResponse createForJob(UUID jobId);

    /**
     * Retrieve all executions for a scheduled job.
     *
     * @param jobId
     *            scheduled job ID
     * @return executions associated with the job
     */
    List<ScheduledJobExecutionResponse> findByJobId(UUID jobId);

    /**
     * Retrieve all executions with the specified status.
     *
     * @param status
     *            execution status
     * @return executions matching the status
     */
    List<ScheduledJobExecutionResponse> findByStatus(Status status);

    /**
     * Retrieve all currently running executions.
     *
     * @return currently running executions
     */
    List<ScheduledJobExecutionResponse> findRunning();
}
