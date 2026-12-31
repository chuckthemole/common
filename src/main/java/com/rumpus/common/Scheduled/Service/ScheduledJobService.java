package com.rumpus.common.Scheduled.Service;

import java.util.List;
import java.util.Objects;
import java.util.UUID;

import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import com.rumpus.common.Log.CommonLogging;
import com.rumpus.common.Log.ICommonLogger;
import com.rumpus.common.Scheduled.ScheduledJobScheduler;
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

    private final ScheduledJobScheduler scheduler;

    public ScheduledJobService(
            IScheduledJobDao dao,
            ScheduledJobScheduler scheduler) {
        super(dao, RESPONSE_FACTORY);
        this.scheduler = scheduler;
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
    @Transactional(rollbackFor = Exception.class)
    public ScheduledJobResponse setJobEnabled(UUID id, boolean enabled) {
        LOGGER.infoLevel("setJobEnabled()");
        final ScheduledJob job = this.dao.setJobEnabled(id, enabled)
                .orElseThrow(() -> {
                    String message = "Scheduled job not found with ID: " + id;

                    LOGGER.warnLevel(message);

                    return new EntityNotFoundException(message);
                });

        this.synchronizeAfterCommit(job);

        return this.toResponse(job);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ScheduledJobResponse updateResponse(
            UUID id,
            ScheduledJobUpdateRequest request) {

        ScheduledJobResponse response = super.updateResponse(id, request);

        ScheduledJob updatedJob = this.dao.getById(id).orElseThrow(() -> {
            String message = "Scheduled job not found with id: " + id;

            LOGGER.warnLevel(message);

            return new EntityNotFoundException(message);
        });

        synchronizeAfterCommit(updatedJob);

        return response;
    }

    /**
     * Synchronizes a scheduled job with the scheduler after the current database
     * transaction successfully commits.
     *
     * @param job
     *            updated scheduled job
     */
    private void synchronizeAfterCommit(ScheduledJob job) {

        Objects.requireNonNull(job, "Scheduled job cannot be null");

        TransactionSynchronizationManager.registerSynchronization(
                new TransactionSynchronization() {

                    @Override
                    public void afterCommit() {
                        LOGGER.debugLevel(
                                "Synchronizing scheduled job after transaction commit: {}",
                                job.getJobKey());

                        scheduler.update(job);
                    }
                });
    }
}
