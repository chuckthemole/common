package com.rumpus.common.Scheduled.Service;

import java.util.List;
import java.util.UUID;

import org.springframework.transaction.annotation.Transactional;

import com.rumpus.common.Log.CommonLogging;
import com.rumpus.common.Log.ICommonLogger;
import com.rumpus.common.Scheduled.DTO.ScheduledJobCreateRequest;
import com.rumpus.common.Scheduled.DTO.ScheduledJobResponse;
import com.rumpus.common.Scheduled.DTO.ScheduledJobUpdateRequest;
import com.rumpus.common.Scheduled.DTO.Factory.ScheduledJobResponseFactory;
import com.rumpus.common.Scheduled.Dao.IScheduledJobDao;
import com.rumpus.common.Scheduled.ScheduledJob.ScheduledJob;
import com.rumpus.common.Service.DtoService.AbstractDtoService;

import jakarta.persistence.EntityNotFoundException;

public class ScheduledJobService
        extends
        AbstractDtoService<ScheduledJob, UUID, IScheduledJobDao, ScheduledJobCreateRequest, ScheduledJobUpdateRequest, ScheduledJobResponse>
        implements
        IScheduledJobService {

    private static final ICommonLogger LOGGER = CommonLogging
            .createLogger(ScheduledJobService.class);

    /**
     * TODO: consider injecting
     */
    private static final ScheduledJobResponseFactory RESPONSE_FACTORY = new ScheduledJobResponseFactory();

    public ScheduledJobService(
            IScheduledJobDao dao) {
        super(dao, RESPONSE_FACTORY);
    }

    @Override
    public List<ScheduledJobResponse> getEnabledJobs() {
        LOGGER.infoLevel("getEnabledJobs()");
        return this.toResponses(this.dao.findEnabled());
    }

    @Override
    @Transactional(readOnly = true)
    public List<ScheduledJob> getEnabledJobsAsModels() {
        LOGGER.debugLevel("Retrieving enabled scheduled jobs as models");
        return dao.findEnabled();
    }

    @Override
    public ScheduledJobResponse getJobByJobKey(String jobKey) {
        LOGGER.infoLevel("getJobByJobKey()");
        return this.toResponse(
                this.dao.getByJobKey(jobKey)
                        .orElseThrow(() -> {
                            String message = "Scheduled job not found with job key: " + jobKey;

                            LOGGER.warnLevel(message);

                            return new EntityNotFoundException(message);
                        }));
    }

    @Override
    public ScheduledJobResponse setJobEnabled(UUID id, boolean enabled) {
        LOGGER.infoLevel("setJobEnabled()");
        return this.toResponse(
                this.dao.setJobEnabled(id, enabled)
                        .orElseThrow(() -> {
                            String message = "Scheduled job not found with ID: " + id;

                            LOGGER.warnLevel(message);

                            return new EntityNotFoundException(message);
                        }));
    }
}
