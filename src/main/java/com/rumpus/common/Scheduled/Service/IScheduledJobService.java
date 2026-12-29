
package com.rumpus.common.Scheduled.Service;

import java.util.List;
import java.util.UUID;

import com.rumpus.common.Scheduled.DTO.ScheduledJobCreateRequest;
import com.rumpus.common.Scheduled.DTO.ScheduledJobResponse;
import com.rumpus.common.Scheduled.DTO.ScheduledJobUpdateRequest;
import com.rumpus.common.Scheduled.ScheduledJob.ScheduledJob;
import com.rumpus.common.Service.DtoService.IDtoService;

public interface IScheduledJobService
        extends
        IDtoService<ScheduledJob, UUID, ScheduledJobCreateRequest, ScheduledJobUpdateRequest, ScheduledJobResponse> {

    /**
     * Retrieve enabled scheduled jobs.
     *
     * @return enabled scheduled jobs
     */
    List<ScheduledJobResponse> getEnabledJobs();

    /**
     * Retrieve enabled scheduled jobs as models.
     * 
     * @return enabled scheduled jobs models
     */
    List<ScheduledJob> getEnabledJobsAsModels();

    /**
     * Retrieve a scheduled job by its unique application-level job key.
     *
     * @param jobKey
     *               unique job key
     * @return matching scheduled job
     */
    ScheduledJobResponse getJobByJobKey(String jobKey);

    /**
     * Enable or disable a scheduled job.
     *
     * @param id
     *                scheduled job ID
     * @param enabled
     *                whether the job should be enabled
     * @return updated scheduled job
     */
    ScheduledJobResponse setJobEnabled(UUID id, boolean enabled);
}
