package com.rumpus.common.Scheduled.DTO.Factory;

import com.rumpus.common.DTO.IResponseFactory;
import com.rumpus.common.Scheduled.ScheduledJob;
import com.rumpus.common.Scheduled.DTO.ScheduledJobResponse;

public class ScheduledJobResponseFactory
        implements
            IResponseFactory<ScheduledJob, ScheduledJobResponse> {

    @Override
    public ScheduledJobResponse create(ScheduledJob scheduledJob) {
        return new ScheduledJobResponse(scheduledJob);
    }
}
