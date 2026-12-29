package com.rumpus.common.Scheduled.Dao;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import com.rumpus.common.Dao.IDao;
import com.rumpus.common.Scheduled.ScheduledJob.ScheduledJob;

/**
 * DAO for managing scheduled jobs.
 *
 * Provides standard CRUD operations through IDao, along with queries specific
 * to scheduled job management.
 */
public interface IScheduledJobDao extends IDao<ScheduledJob, UUID> {

    /**
     * Retrieve a scheduled job by its unique application-level key.
     *
     * @param jobKey
     *               stable key identifying the scheduled job
     * @return an Optional containing the job if found, otherwise empty
     */
    Optional<ScheduledJob> getByJobKey(String jobKey);

    /**
     * Retrieve all enabled scheduled jobs.
     *
     * Used by the scheduler to register jobs that are currently enabled.
     *
     * @return list of enabled jobs (never null; may be empty)
     */
    List<ScheduledJob> findEnabled();

    /**
     * Enable or disable a scheduled job.
     *
     * @param id
     *                scheduled job ID
     * @param enabled
     *                whether the job should be enabled
     * @return updated scheduled job, or empty if not found
     */
    Optional<ScheduledJob> setJobEnabled(UUID id, boolean enabled);
}
