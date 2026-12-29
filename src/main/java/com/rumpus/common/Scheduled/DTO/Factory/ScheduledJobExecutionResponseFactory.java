package com.rumpus.common.Scheduled.DTO.Factory;

import com.rumpus.common.DTO.IResponseFactory;
import com.rumpus.common.Scheduled.DTO.ScheduledJobExecutionResponse;
import com.rumpus.common.Scheduled.ScheduledJobExecution.ScheduledJobExecution;

public class ScheduledJobExecutionResponseFactory
        implements
            IResponseFactory<ScheduledJobExecution, ScheduledJobExecutionResponse> {

    @Override
    public ScheduledJobExecutionResponse create(ScheduledJobExecution scheduledJobExecution) {
        return new ScheduledJobExecutionResponse(scheduledJobExecution);
    }

}
