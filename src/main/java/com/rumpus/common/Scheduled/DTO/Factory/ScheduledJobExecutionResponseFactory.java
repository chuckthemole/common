package com.rumpus.common.Scheduled.DTO.Factory;

import com.rumpus.common.DTO.IResponseFactory;
import com.rumpus.common.Scheduled.ScheduledJobExecution;
import com.rumpus.common.Scheduled.DTO.ScheduledJobExecutionResponse;

public class ScheduledJobExecutionResponseFactory
        implements
            IResponseFactory<ScheduledJobExecution, ScheduledJobExecutionResponse> {

    @Override
    public ScheduledJobExecutionResponse create(ScheduledJobExecution scheduledJobExecution) {
        return new ScheduledJobExecutionResponse(scheduledJobExecution);
    }

}
