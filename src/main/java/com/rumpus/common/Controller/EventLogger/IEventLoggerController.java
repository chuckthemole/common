package com.rumpus.common.Controller.EventLogger;

import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;

import com.rumpus.common.EventLog.DTO.EventLogCreateRequest;
import com.rumpus.common.EventLog.DTO.EventLogFilter;
import com.rumpus.common.EventLog.DTO.EventLogResponse;
import com.rumpus.common.EventLog.DTO.EventLogUpdateRequest;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

import jakarta.validation.Valid;

import org.springdoc.core.annotations.ParameterObject;

/**
 * REST API contract for managing application event logs.
 *
 * Defines the HTTP endpoints, request parameters, validation, and OpenAPI
 * documentation for event log operations.
 *
 * Implementations are responsible for delegating requests to the appropriate
 * application service.
 */
@Tag(name = "Event Logger", description = "Operations for creating, retrieving, searching, updating, and deleting application event logs.")
@RequestMapping("/api/event-logger")
public interface IEventLoggerController {

    /**
     * Creates a new event log.
     *
     * @param request
     *            event creation request
     * @return the created event log
     */
    @Operation(summary = "Create an event log", description = "Creates a new application event log and returns the created resource.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Event log successfully created.", content = @Content(mediaType = "application/json", schema = @Schema(implementation = EventLogResponse.class))),
            @ApiResponse(responseCode = "400", description = "The request contains invalid or incomplete data.", content = @Content),
            @ApiResponse(responseCode = "500", description = "An unexpected server error occurred.", content = @Content)
    })
    @PostMapping
    ResponseEntity<EventLogResponse> createEvent(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(description = "Event log details to create.", required = true, content = @Content(schema = @Schema(implementation = EventLogCreateRequest.class)))
            @Valid
            @RequestBody
            EventLogCreateRequest request);

    /**
     * Retrieves event logs using pagination and sorting.
     *
     * @param pageable
     *            pagination and sorting configuration
     * @return a page of event log responses
     */
    @Operation(summary = "Retrieve event logs", description = "Retrieves event logs using pagination and sorting. Defaults to 50 records per page, sorted by timestamp descending.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Event logs successfully retrieved.", content = @Content(mediaType = "application/json", schema = @Schema(implementation = Page.class))),
            @ApiResponse(responseCode = "400", description = "Invalid pagination or sorting parameters.", content = @Content),
            @ApiResponse(responseCode = "500", description = "An unexpected server error occurred.", content = @Content)
    })
    @GetMapping
    ResponseEntity<Page<EventLogResponse>> getAllEvents(
            @ParameterObject
            @PageableDefault(size = 50, sort = "timestamp", direction = Sort.Direction.DESC)
            Pageable pageable);

    /**
     * Searches event logs using optional filter criteria.
     *
     * @param filter
     *            optional event log search criteria
     * @param pageable
     *            pagination and sorting configuration
     * @return a page of matching event log responses
     */
    @Operation(summary = "Search event logs", description = """
            Searches event logs using optional query parameters.
            Supported filters include event, component, action, userId,
            application, from, and to. Pagination and sorting are also supported.
            """)
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Matching event logs successfully retrieved.", content = @Content(mediaType = "application/json", schema = @Schema(implementation = Page.class))),
            @ApiResponse(responseCode = "400", description = "Invalid search criteria, date range, pagination, or sorting parameters.", content = @Content),
            @ApiResponse(responseCode = "500", description = "An unexpected server error occurred.", content = @Content)
    })
    @GetMapping("/search")
    ResponseEntity<Page<EventLogResponse>> searchEvents(
            @ParameterObject
            @ModelAttribute
            EventLogFilter filter,

            @ParameterObject
            @PageableDefault(size = 50, sort = "timestamp", direction = Sort.Direction.DESC)
            Pageable pageable);

    /**
     * Retrieves an event log by its ID.
     *
     * @param id
     *            event log UUID
     * @return the requested event log
     */
    @Operation(summary = "Retrieve an event log", description = "Retrieves a single event log using its UUID.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Event log successfully retrieved.", content = @Content(mediaType = "application/json", schema = @Schema(implementation = EventLogResponse.class))),
            @ApiResponse(responseCode = "400", description = "The supplied event log ID is invalid.", content = @Content),
            @ApiResponse(responseCode = "404", description = "No event log exists with the supplied ID.", content = @Content),
            @ApiResponse(responseCode = "500", description = "An unexpected server error occurred.", content = @Content)
    })
    @GetMapping("/{id}")
    ResponseEntity<EventLogResponse> getEventById(
            @Parameter(description = "UUID of the event log.", required = true, in = ParameterIn.PATH, example = "550e8400-e29b-41d4-a716-446655440000")
            @PathVariable
            UUID id);

    /**
     * Updates mutable properties of an existing event log.
     *
     * @param id
     *            event log UUID
     * @param request
     *            event log update request
     * @return the updated event log
     */
    @Operation(summary = "Update an event log", description = "Partially updates the mutable properties of an existing event log. The original event timestamp should remain unchanged.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Event log successfully updated.", content = @Content(mediaType = "application/json", schema = @Schema(implementation = EventLogResponse.class))),
            @ApiResponse(responseCode = "400", description = "The request contains invalid update data or an invalid ID.", content = @Content),
            @ApiResponse(responseCode = "404", description = "No event log exists with the supplied ID.", content = @Content),
            @ApiResponse(responseCode = "500", description = "An unexpected server error occurred.", content = @Content)
    })
    @PatchMapping("/{id}")
    ResponseEntity<EventLogResponse> updateEvent(
            @Parameter(description = "UUID of the event log to update.", required = true, in = ParameterIn.PATH, example = "550e8400-e29b-41d4-a716-446655440000")
            @PathVariable
            UUID id,

            @io.swagger.v3.oas.annotations.parameters.RequestBody(description = "Mutable event log properties to update.", required = true, content = @Content(schema = @Schema(implementation = EventLogUpdateRequest.class)))
            @Valid
            @RequestBody
            EventLogUpdateRequest request);

    /**
     * Deletes an event log by its ID.
     *
     * @param id
     *            event log UUID
     * @return HTTP 204 if deleted, or HTTP 404 if not found
     */
    @Operation(summary = "Delete an event log", description = "Permanently deletes an event log using its UUID.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Event log successfully deleted.", content = @Content),
            @ApiResponse(responseCode = "400", description = "The supplied event log ID is invalid.", content = @Content),
            @ApiResponse(responseCode = "404", description = "No event log exists with the supplied ID.", content = @Content),
            @ApiResponse(responseCode = "500", description = "An unexpected server error occurred.", content = @Content)
    })
    @DeleteMapping("/{id}")
    ResponseEntity<Void> deleteEvent(
            @Parameter(description = "UUID of the event log to delete.", required = true, in = ParameterIn.PATH, example = "550e8400-e29b-41d4-a716-446655440000")
            @PathVariable
            UUID id);
}
