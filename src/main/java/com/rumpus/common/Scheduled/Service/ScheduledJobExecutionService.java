package com.rumpus.common.Scheduled.Service;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import com.rumpus.common.Log.CommonLogging;
import com.rumpus.common.Log.ICommonLogger;
import com.rumpus.common.Scheduled.DTO.ScheduledJobExecutionCreateRequest;
import com.rumpus.common.Scheduled.DTO.ScheduledJobExecutionResponse;
import com.rumpus.common.Scheduled.DTO.ScheduledJobExecutionUpdateRequest;
import com.rumpus.common.Scheduled.DTO.Factory.ScheduledJobExecutionResponseFactory;
import com.rumpus.common.Scheduled.Dao.IScheduledJobDao;
import com.rumpus.common.Scheduled.Dao.IScheduledJobExecutionDao;
import com.rumpus.common.Scheduled.ScheduledJob.ScheduledJob;
import com.rumpus.common.Scheduled.ScheduledJobExecution.ScheduledJobExecution;
import com.rumpus.common.Scheduled.ScheduledJobExecution.ScheduledJobExecution.Status;
import com.rumpus.common.Service.DtoService.AbstractDtoService;

import jakarta.persistence.EntityNotFoundException;

import org.springframework.stereotype.Service;

@Service
public class ScheduledJobExecutionService
        extends
            AbstractDtoService<ScheduledJobExecution, UUID, IScheduledJobExecutionDao, ScheduledJobExecutionCreateRequest, ScheduledJobExecutionUpdateRequest, ScheduledJobExecutionResponse>
        implements
            IScheduledJobExecutionService {

    private static final ICommonLogger LOGGER = CommonLogging
            .createLogger(ScheduledJobExecutionService.class);

    private static final ScheduledJobExecutionResponseFactory RESPONSE_FACTORY = new ScheduledJobExecutionResponseFactory();

    private final IScheduledJobDao scheduledJobDao;

    public ScheduledJobExecutionService(
            IScheduledJobExecutionDao scheduledJobExecutionDao,
            IScheduledJobDao scheduledJobDao) {

        super(scheduledJobExecutionDao, RESPONSE_FACTORY);
        this.scheduledJobDao = scheduledJobDao;
    }

    @Override
    public ScheduledJobExecutionResponse createExecution(ScheduledJobExecution execution) {
        LOGGER.infoLevel("ScheduledJobExecutionService::createExecution()");
        return this.createFromModel(execution);
    }

    @Override
    public ScheduledJobExecutionResponse updateExecution(ScheduledJobExecution execution) {
        LOGGER.infoLevel("ScheduledJobExecutionService::updateExecution()");
        return this.updateFromModel(execution.getId(), execution);
    }

    @Override
    public ScheduledJobExecutionResponse createForJob(UUID jobId) {
        LOGGER.infoLevel("ScheduledJobExecutionService::createForJob()");

        ScheduledJob job = this.scheduledJobDao.getById(jobId)
                .orElseThrow(() -> {
                    String message = "Scheduled job not found with ID: " + jobId;
                    LOGGER.warnLevel(message);
                    return new EntityNotFoundException(message);
                });

        ScheduledJobExecution execution = new ScheduledJobExecution(job);

        return this.toResponse(this.dao.add(execution));
    }

    /**
     * Finds executions associated with a scheduled job.
     *
     * @param jobId
     *            scheduled job ID
     * @return execution responses associated with the job
     */
    @Override
    public List<ScheduledJobExecutionResponse> findByJobId(UUID jobId) {
        LOGGER.infoLevel("ScheduledJobExecutionService::findByJobId()");

        return this.toResponses(this.dao.findByJobId(jobId));
    }

    /**
     * Finds executions matching the specified status.
     *
     * @param status
     *            execution status
     * @return matching execution responses
     */
    @Override
    public List<ScheduledJobExecutionResponse> findByStatus(Status status) {
        LOGGER.infoLevel("ScheduledJobExecutionService::findByStatus()");

        return this.toResponses(this.dao.findByStatus(status));
    }

    /**
     * Finds all currently running executions.
     *
     * @return running execution responses
     */
    @Override
    public List<ScheduledJobExecutionResponse> findRunning() {
        LOGGER.infoLevel("ScheduledJobExecutionService::findRunning()");

        return this.toResponses(this.dao.findRunning());
    }

    @Override
    protected void initializeForCreate(
            ScheduledJobExecution model,
            ScheduledJobExecutionCreateRequest request) {

        LOGGER.infoLevel("ScheduledJobExecutionService::initializeForCreate()");

        model.setStatus(ScheduledJobExecution.Status.RUNNING);
        model.setStartedAt(Instant.now());
    }
}
