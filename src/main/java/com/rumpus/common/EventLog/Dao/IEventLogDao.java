package com.rumpus.common.EventLog.Dao;

import java.time.Instant;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.rumpus.common.Dao.IDao;
import com.rumpus.common.EventLog.EventLog;
import com.rumpus.common.EventLog.DTO.EventLogFilter;

public interface IEventLogDao extends IDao<EventLog, UUID> {

    /**
     * Search event logs using optional filtering criteria.
     *
     * Null filter values are ignored.
     *
     * @param filter
     *            event-log filtering criteria
     * @param pageable
     *            pagination and sorting configuration
     * @return page of matching event logs
     */
    Page<EventLog> search(
            EventLogFilter filter,
            Pageable pageable);

    /**
     * Retrieve event logs older than the specified cutoff.
     *
     * Used by the retention service to identify records eligible for archival.
     *
     * @param cutoff
     *            timestamp before which events are eligible
     * @param pageable
     *            pagination configuration
     * @return page of expired event logs
     */
    Page<EventLog> findExpired(
            Instant cutoff,
            Pageable pageable);

    /**
     * Permanently delete event logs older than the specified cutoff.
     *
     * @param cutoff
     *            timestamp before which events are eligible
     * @return number of records deleted
     */
    long deleteExpired(Instant cutoff);
}
