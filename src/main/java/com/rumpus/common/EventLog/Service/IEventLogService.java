
package com.rumpus.common.EventLog.Service;

import java.time.Instant;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.rumpus.common.EventLog.DTO.EventLogCreateRequest;
import com.rumpus.common.EventLog.DTO.EventLogFilter;
import com.rumpus.common.EventLog.DTO.EventLogResponse;
import com.rumpus.common.EventLog.DTO.EventLogUpdateRequest;

public interface IEventLogService {

    /**
     * Persist a newly submitted application event.
     *
     * @param request
     *            event creation request
     * @return persisted event
     */
    EventLogResponse createEvent(EventLogCreateRequest request);

    /**
     * Retrieve all event logs using pagination and sorting.
     *
     * @param pageable
     *            pagination and sorting configuration
     * @return page of event logs
     */
    Page<EventLogResponse> getAllEvents(Pageable pageable);

    /**
     * Search event logs using the supplied filter criteria, pagination, and sorting
     * configuration.
     *
     * Any non-null filter properties are applied to the search. Results are
     * returned as a paginated collection of event-log responses.
     *
     * @param filter
     *            filtering criteria, including event name, user ID, application,
     *            and timestamp range
     * @param pageable
     *            pagination and sorting configuration
     * @return page of event logs matching the supplied criteria
     */
    Page<EventLogResponse> searchEvents(
            EventLogFilter filter,
            Pageable pageable);

    /**
     * Retrieve a single event log by its ID.
     *
     * @param id
     *            event ID
     * @return matching event
     */
    EventLogResponse getEventById(UUID id);

    /**
     * Update an existing event log.
     *
     * @param id
     *            event ID
     * @param request
     *            event update request
     * @return updated event
     */
    EventLogResponse updateEvent(
            UUID id,
            EventLogUpdateRequest request);

    /**
     * Permanently delete an individual event log.
     *
     * @param id
     *            event ID
     * @return true if the event was deleted
     */
    boolean deleteEvent(UUID id);

    /**
     * Archive event logs older than the specified cutoff.
     *
     * Archived events are moved out of the active event-log collection and retained
     * in archival storage.
     *
     * @param cutoff
     *            events older than this timestamp are eligible
     * @return number of events archived
     */
    long archiveExpiredEvents(Instant cutoff);

    /**
     * Permanently delete event logs older than the specified cutoff.
     *
     * This operation should respect the configured retention policy and should not
     * delete records that are required to remain archived.
     *
     * @param cutoff
     *            events older than this timestamp are eligible
     * @return number of events deleted
     */
    long deleteExpiredEvents(Instant cutoff);

}
