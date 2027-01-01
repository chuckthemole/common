
package com.rumpus.common.Controller.Scheduled;

import java.net.URI;
import java.util.List;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import com.rumpus.common.Log.CommonLogging;
import com.rumpus.common.Log.ICommonLogger;
import com.rumpus.common.Scheduled.DTO.ScheduledJobCreateRequest;
import com.rumpus.common.Scheduled.DTO.ScheduledJobExecutionCreateRequest;
import com.rumpus.common.Scheduled.DTO.ScheduledJobResponse;
import com.rumpus.common.Scheduled.DTO.ScheduledJobUpdateRequest;
import com.rumpus.common.Scheduled.ScheduledJobExecution.ScheduledJobExecution.Status;
import com.rumpus.common.Scheduled.DTO.ScheduledJobExecutionResponse;
import com.rumpus.common.Scheduled.DTO.ScheduledJobExecutionStatisticsResponse;
import com.rumpus.common.Scheduled.Service.IScheduledJobService;
import com.rumpus.common.Scheduled.Service.IScheduledJobExecutionService;

import jakarta.validation.Valid;

/**
 * REST controller implementation for managing scheduled jobs and their
 * executions.
 *
 * Implements IScheduledJobController and delegates business operations to
 * IScheduledJobService and IScheduledJobExecutionService.
 *
 * HTTP mappings and OpenAPI documentation are defined by the controller
 * interface.
 */
@RestController
public class ScheduledJobController implements IScheduledJobController {

    private static final ICommonLogger LOGGER = CommonLogging
            .createLogger(ScheduledJobController.class);

    private final IScheduledJobService scheduledJobService;

    private final IScheduledJobExecutionService scheduledJobExecutionService;

    /**
     * Creates the scheduled job controller.
     *
     * @param scheduledJobService
     *                                     service responsible for scheduled job
     *                                     operations
     * @param scheduledJobExecutionService
     *                                     service responsible for scheduled job
     *                                     execution operations
     */
    public ScheduledJobController(
            IScheduledJobService scheduledJobService,
            IScheduledJobExecutionService scheduledJobExecutionService) {

        this.scheduledJobService = scheduledJobService;
        this.scheduledJobExecutionService = scheduledJobExecutionService;
    }

    // -------------------------------------------------------------------------
    // Scheduled Jobs
    // -------------------------------------------------------------------------

    /**
     * {@inheritDoc}
     */
    @Override
    public ResponseEntity<ScheduledJobResponse> createJob(
            @Valid ScheduledJobCreateRequest request) {

        ScheduledJobResponse response = scheduledJobService.create(request);

        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(response.id())
                .toUri();

        return ResponseEntity
                .created(location)
                .body(response);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public ResponseEntity<Page<ScheduledJobResponse>> getAllJobs(
            Pageable pageable) {

        return ResponseEntity.ok(
                scheduledJobService.getAllResponses(pageable));
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public ResponseEntity<ScheduledJobResponse> getJobById(UUID id) {

        return ResponseEntity.ok(
                scheduledJobService.getResponseById(id));
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public ResponseEntity<ScheduledJobResponse> getJobByJobKey(
            String jobKey) {

        return ResponseEntity.ok(
                scheduledJobService.getJobByJobKey(jobKey));
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public ResponseEntity<ScheduledJobResponse> updateJob(
            UUID id,
            @Valid ScheduledJobUpdateRequest request) {

        LOGGER.infoLevel(
                "Updating scheduled job",
                "id", String.valueOf(id),
                "request", request.toString());

        try {
            ScheduledJobResponse response = scheduledJobService.updateResponse(id, request);

            LOGGER.infoLevel(
                    "Successfully updated scheduled job",
                    "id", String.valueOf(id));

            return ResponseEntity.ok(response);

        } catch (Exception ex) {

            LOGGER.errorLevel(
                    "Failed to update scheduled job",
                    "id", String.valueOf(id),
                    "request", request.toString(),
                    "exception", ex.toString());

            throw ex;
        }
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public ResponseEntity<ScheduledJobResponse> setJobEnabled(
            UUID id,
            boolean enabled) {

        return ResponseEntity.ok(
                scheduledJobService.setJobEnabled(id, enabled));
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public ResponseEntity<Void> deleteJob(UUID id) {

        boolean deleted = scheduledJobService.delete(id);

        if (!deleted) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.noContent().build();
    }

    // -------------------------------------------------------------------------
    // Scheduled Job Executions
    // -------------------------------------------------------------------------

    /**
     * {@inheritDoc}
     */
    @Override
    public ResponseEntity<ScheduledJobExecutionResponse> createExecution(
            @Valid ScheduledJobExecutionCreateRequest request) {

        ScheduledJobExecutionResponse response = scheduledJobExecutionService
                .createForJob(request.jobId());

        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(response.id())
                .toUri();

        return ResponseEntity.created(location).body(response);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public ResponseEntity<ScheduledJobExecutionResponse> runJob(UUID jobId) {

        ScheduledJobExecutionResponse response = scheduledJobExecutionService.runJob(jobId);

        return ResponseEntity.ok(response);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public ResponseEntity<ScheduledJobExecutionResponse> cancelExecution(
            UUID executionId) {

        ScheduledJobExecutionResponse response = scheduledJobExecutionService
                .cancelExecution(executionId);

        return ResponseEntity.ok(response);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public ResponseEntity<Page<ScheduledJobExecutionResponse>> getAllExecutions(Status status, Pageable pageable) {

        return ResponseEntity.ok(
                scheduledJobExecutionService.getAllResponses(status, pageable));
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public ResponseEntity<List<ScheduledJobExecutionResponse>> getExecutionsByJobId(
            UUID jobId) {

        return ResponseEntity.ok(
                scheduledJobExecutionService.findByJobId(jobId));
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public ResponseEntity<List<ScheduledJobExecutionResponse>> getExecutionsByStatus(
            Status status) {

        return ResponseEntity.ok(
                scheduledJobExecutionService.findByStatus(status));
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public ResponseEntity<List<ScheduledJobExecutionResponse>> getRunningExecutions() {

        return ResponseEntity.ok(
                scheduledJobExecutionService.findRunning());
    }

    @Override
    public ResponseEntity<ScheduledJobExecutionStatisticsResponse> getExecutionStatistics() {
        return ResponseEntity.ok(
                scheduledJobExecutionService.getExecutionStatistics());
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public ResponseEntity<ScheduledJobExecutionResponse> getExecutionById(
            UUID executionId) {

        return ResponseEntity.ok(
                scheduledJobExecutionService.getResponseById(executionId));
    }
}
