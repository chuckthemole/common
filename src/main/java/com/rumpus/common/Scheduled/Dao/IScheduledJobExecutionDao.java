
package com.rumpus.common.Scheduled.Dao;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.rumpus.common.Dao.IDao;
import com.rumpus.common.Scheduled.ScheduledJobExecution.ScheduledJobExecution;
import com.rumpus.common.Scheduled.ScheduledJobExecution.ScheduledJobExecution.Status;

/**
 * DAO for managing scheduled job execution records.
 *
 * Provides standard CRUD operations through IDao, along with queries specific
 * to scheduled job execution history.
 */
public interface IScheduledJobExecutionDao
        extends
        IDao<ScheduledJobExecution, UUID> {

    /**
     * Retrieve all executions associated with a scheduled job.
     *
     * @param jobId
     *              identifier of the scheduled job
     * @return list of executions (never null; may be empty)
     */
    List<ScheduledJobExecution> findByJobId(UUID jobId);

    /**
     * Retrieve executions matching a particular status.
     *
     * @param status
     *               execution status to search for
     * @return list of matching executions (never null; may be empty)
     */
    List<ScheduledJobExecution> findByStatus(Status status);

    /**
     * Retrieves executions matching a particular status using pagination.
     *
     * Filtering is performed by the database before pagination is applied.
     *
     * @param status
     *                 execution status to search for
     * @param pageable
     *                 pagination and sorting configuration
     * @return page of matching executions
     */
    Page<ScheduledJobExecution> findAllByStatus(
            Status status,
            Pageable pageable);

    /**
     * Retrieve executions that have not yet completed.
     *
     * Useful for identifying executions left running after an unexpected
     * application shutdown.
     *
     * @return list of running executions (never null; may be empty)
     */
    List<ScheduledJobExecution> findRunning();

    /**
     * Deletes completed executions matching a status and retention cutoff.
     *
     * Only executions with a non-null completed_at timestamp older than
     * the supplied cutoff are eligible for deletion.
     *
     * @param status
     *                        execution status to delete
     * @param completedBefore
     *                        completion timestamp cutoff
     * @param batchSize
     *                        maximum number of records to delete
     * @return number of deleted records
     */
    int deleteExpired(
            Status status,
            LocalDateTime completedBefore,
            int batchSize);

    /**
     * Retrieves aggregate execution counts grouped by execution status.
     *
     * Uses a database aggregation query rather than retrieving individual
     * execution records.
     *
     * Statuses with no matching executions may be omitted from the returned map.
     * The service layer is responsible for initializing missing statuses to zero.
     *
     * @return map of execution statuses to their execution counts (never null)
     */
    Map<Status, Long> countByStatus();
}
