package com.rumpus.common.EventLog.Service;

import java.time.Instant;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.rumpus.common.EventLog.EventLog;
import com.rumpus.common.EventLog.DTO.EventLogCreateRequest;
import com.rumpus.common.EventLog.DTO.EventLogFilter;
import com.rumpus.common.EventLog.DTO.EventLogResponse;
import com.rumpus.common.EventLog.DTO.EventLogUpdateRequest;
import com.rumpus.common.EventLog.Dao.IEventLogDao;

@Service
@Transactional
public class EventLogService implements IEventLogService {

    private final IEventLogDao eventLogDao;

    // Inject AuthenticatedUserIdResolver here.

    public EventLogService(IEventLogDao eventLogDao) {
        this.eventLogDao = eventLogDao;
    }

    @Override
    public EventLogResponse createEvent(EventLogCreateRequest request) {
        // TODO: Resolve authenticated user.
        EventLog eventLog = new EventLog(
                request.event(),
                request.component(),
                request.action(),
                request.userId(),
                request.context(),
                request.metadata());

        this.eventLogDao.add(eventLog);

        return this.toResponse(eventLog);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<EventLogResponse> getAllEvents(Pageable pageable) {
        return eventLogDao.findAll(pageable).map(this::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<EventLogResponse> searchEvents(
            EventLogFilter filter,
            Pageable pageable) {
        return eventLogDao.search(filter, pageable).map(this::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public EventLogResponse getEventById(UUID id) {
        // Retrieve model and convert to response.
        throw new UnsupportedOperationException("Implementation pending");
    }

    @Override
    public EventLogResponse updateEvent(
            UUID id,
            EventLogUpdateRequest request) {
        // Retrieve existing model, apply supplied changes, persist, and map.
        throw new UnsupportedOperationException("Implementation pending");
    }

    @Override
    public boolean deleteEvent(UUID id) {
        return eventLogDao.remove(id);
    }

    @Override
    public long archiveExpiredEvents(Instant cutoff) {
        // Implement with archive DAO and transactional transfer.
        throw new UnsupportedOperationException("Archive DAO required");
    }

    @Override
    public long deleteExpiredEvents(Instant cutoff) {
        // Delete expired records from the archive, not the active event table.
        throw new UnsupportedOperationException("Archive DAO required");
    }

    private EventLogResponse toResponse(EventLog eventLog) {
        EventLogResponse response = new EventLogResponse(
                eventLog.getId(),
                eventLog.getEvent(),
                eventLog.getComponent(),
                eventLog.getAction(),
                eventLog.getUserId(),
                eventLog.getTimestamp(),
                eventLog.getUpdatedAt(),
                eventLog.getContext(),
                eventLog.getMetadata());
        return response;
    }
}
