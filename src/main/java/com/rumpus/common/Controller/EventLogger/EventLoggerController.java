
package com.rumpus.common.Controller.EventLogger;

import java.net.URI;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import com.rumpus.common.EventLog.DTO.EventLogCreateRequest;
import com.rumpus.common.EventLog.DTO.EventLogFilter;
import com.rumpus.common.EventLog.DTO.EventLogResponse;
import com.rumpus.common.EventLog.DTO.EventLogUpdateRequest;
import com.rumpus.common.EventLog.Service.IEventLogService;

import jakarta.validation.Valid;

/**
 * REST controller implementation for managing application event logs.
 *
 * Implements IEventLoggerController and delegates all business operations to
 * IEventLogService.
 *
 * HTTP mappings and OpenAPI documentation are defined by the controller
 * interface.
 */
@RestController
public class EventLoggerController implements IEventLoggerController {

    private final IEventLogService eventLogService;

    /**
     * Creates the event logger controller.
     *
     * @param eventLogService
     *            service responsible for event log operations
     */
    public EventLoggerController(IEventLogService eventLogService) {
        this.eventLogService = eventLogService;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public ResponseEntity<EventLogResponse> createEvent(
            @Valid
            EventLogCreateRequest request) {

        EventLogResponse response = eventLogService.createEvent(request);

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
    public ResponseEntity<Page<EventLogResponse>> getAllEvents(
            Pageable pageable) {

        return ResponseEntity.ok(
                eventLogService.getAllEvents(pageable));
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public ResponseEntity<Page<EventLogResponse>> searchEvents(
            EventLogFilter filter,
            Pageable pageable) {

        return ResponseEntity.ok(
                eventLogService.searchEvents(filter, pageable));
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public ResponseEntity<EventLogResponse> getEventById(UUID id) {

        return ResponseEntity.ok(
                eventLogService.getEventById(id));
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public ResponseEntity<EventLogResponse> updateEvent(
            UUID id,
            @Valid
            EventLogUpdateRequest request) {

        return ResponseEntity.ok(
                eventLogService.updateEvent(id, request));
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public ResponseEntity<Void> deleteEvent(UUID id) {

        boolean deleted = eventLogService.deleteEvent(id);

        if (!deleted) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.noContent().build();
    }
}
