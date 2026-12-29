package com.rumpus.common.Scheduled.DTO.Factory;

import com.rumpus.common.DTO.IResponseFactory;
import com.rumpus.common.Scheduled.DTO.ScheduledJobResponse;
import com.rumpus.common.Scheduled.ScheduledJob.ScheduledJob;

public class ScheduledJobResponseFactory
        implements
            IResponseFactory<ScheduledJob, ScheduledJobResponse> {

    @Override
    public ScheduledJobResponse create(ScheduledJob scheduledJob) {
        return new ScheduledJobResponse(scheduledJob);
    }
}
