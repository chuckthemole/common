package com.rumpus.common.EventLog;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.rumpus.common.Model.AbstractModel;
import com.rumpus.common.Model.IModelIdManager;
import com.rumpus.common.Model.SqlIdManager;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Represents a persisted application event.
 *
 * An event log contains the event description, the user associated with the
 * event, its timestamp, and additional contextual metadata.
 *
 * Event logs should generally be treated as append-only records. Updates should
 * be limited to administrative corrections or retention-related operations.
 */
@Schema(description = "Event Log - represents a log entry for an event in the application")
public class EventLog extends AbstractModel<EventLog, UUID> {

    @JsonIgnore
    private static final SqlIdManager idManager = new SqlIdManager();

    @Schema(description = "The event description or name", example = "USER_LOGIN")
    private String event;

    @Schema(description = "The application component associated with the event", example = "ProfilePage")
    private String component;

    @Schema(description = "The action performed during the event", example = "UPDATE")
    private EventAction action;

    @Schema(description = "The UUID of the user associated with the event", example = "550e8400-e29b-41d4-a716-446655440000")
    private UUID userId;

    @Schema(description = "The timestamp when the event was recorded", example = "2026-12-06T12:30:00Z")
    private Instant timestamp;

    @Schema(description = "The timestamp when the event was last updated", example = "2026-12-06T12:35:00Z")
    private Instant updatedAt;

    @Schema(description = "Shared application and user context associated with the event")
    private Map<String, Object> context = new LinkedHashMap<>();

    @Schema(description = "Additional event-specific metadata")
    private Map<String, Object> metadata = new LinkedHashMap<>();

    /**
     * Default constructor.
     */
    public EventLog() {
        super();
    }

    /**
     * Creates an event log with its primary event details.
     *
     * @param event
     *                  event name or description
     * @param component
     *                  application component associated with the event
     * @param action
     *                  action performed during the event
     * @param userId
     *                  UUID of the associated user
     * @param context
     *                  shared event context
     * @param metadata
     *                  event-specific metadata
     */
    public EventLog(
            String event,
            String component,
            EventAction action,
            UUID userId,
            Map<String, Object> context,
            Map<String, Object> metadata) {
        this.event = event;
        this.component = component;
        this.action = action;
        this.userId = userId;
        this.timestamp = Instant.now();
        setContext(context);
        setMetadata(metadata);

        Instant now = Instant.now();
        this.timestamp = now;
        this.updatedAt = now;
        this.generateId();
    }

    /**
     * Gets the event name or description.
     *
     * @return event name or description
     */
    public String getEvent() {
        return event;
    }

    /**
     * Sets the event name or description.
     *
     * @param event
     *              event name or description
     */
    public void setEvent(String event) {
        this.event = event;
    }

    /**
     * Gets the application component associated with the event.
     *
     * @return application component
     */
    public String getComponent() {
        return component;
    }

    /**
     * Sets the application component associated with the event.
     *
     * @param component
     *                  application component
     */
    public void setComponent(String component) {
        this.component = component;
    }

    /**
     * Gets the action performed during the event.
     *
     * @return event action
     */
    public EventAction getAction() {
        return action;
    }

    /**
     * Sets the action performed during the event.
     *
     * @param action
     *               event action
     */
    public void setAction(EventAction action) {
        this.action = action;
    }

    /**
     * Gets the UUID of the associated user.
     *
     * @return associated user UUID, or null if unavailable
     */
    public UUID getUserId() {
        return userId;
    }

    /**
     * Sets the UUID of the associated user.
     *
     * @param userId
     *               associated user UUID
     */
    public void setUserId(UUID userId) {
        this.userId = userId;
    }

    /**
     * Gets the event timestamp.
     *
     * @return event timestamp
     */
    public Instant getTimestamp() {
        return timestamp;
    }

    /**
     * Sets the event timestamp.
     *
     * @param timestamp
     *                  event timestamp
     */
    public void setTimestamp(Instant timestamp) {
        this.timestamp = timestamp;
    }

    /**
     * Gets the last updated timestamp.
     *
     * @return last updated timestamp, or null if never updated
     */
    public Instant getUpdatedAt() {
        return updatedAt;
    }

    /**
     * Sets the last updated timestamp.
     *
     * @param updatedAt
     *                  last updated timestamp
     */
    public void setUpdatedAt(Instant updatedAt) {
        this.updatedAt = updatedAt;
    }

    /**
     * Gets the shared event context.
     *
     * @return event context
     */
    public Map<String, Object> getContext() {
        return new LinkedHashMap<>(context);
    }

    /**
     * Sets the shared event context.
     *
     * @param context
     *                event context
     */
    public void setContext(Map<String, Object> context) {
        this.context = context == null
                ? new LinkedHashMap<>()
                : new LinkedHashMap<>(context);
    }

    /**
     * Gets the event-specific metadata.
     *
     * @return event metadata
     */
    public Map<String, Object> getMetadata() {
        return new LinkedHashMap<>(metadata);
    }

    /**
     * Sets the event-specific metadata.
     *
     * @param metadata
     *                 event metadata
     */
    public void setMetadata(Map<String, Object> metadata) {
        this.metadata = metadata == null
                ? new LinkedHashMap<>()
                : new LinkedHashMap<>(metadata);
    }

    /**
     * Gets the ID manager used to generate and manage model identifiers.
     *
     * @return SQL ID manager
     */
    @Override
    public IModelIdManager<UUID> getIdManager() {
        return EventLog.idManager;
    }

    /**
     * Compares event logs chronologically.
     *
     * Events with the same timestamp are ordered by their UUID. Events without
     * timestamps are placed after events with timestamps.
     *
     * @param other
     *              event log to compare against
     * @return negative, zero, or positive integer according to ordering
     */
    @Override
    public int compareTo(EventLog other) {
        Objects.requireNonNull(other, "Cannot compare an EventLog to null");

        int timestampComparison = Objects.compare(
                this.timestamp,
                other.timestamp,
                (left, right) -> left.compareTo(right));

        if (timestampComparison != 0) {
            return timestampComparison;
        }

        if (this.getId() == null) {
            return other.getId() == null ? 0 : 1;
        }

        if (other.getId() == null) {
            return -1;
        }

        return this.getId().compareTo(other.getId());
    }

    /**
     * Returns a concise string representation of the event log.
     *
     * Context and metadata are intentionally excluded to avoid unnecessarily
     * exposing potentially sensitive information.
     *
     * @return string representation of this event log
     */
    @Override
    public String toString() {
        return "EventLog{" +
                "id=" + getId() +
                ", event='" + event + '\'' +
                ", component='" + component + '\'' +
                ", action=" + action +
                ", userId=" + userId +
                ", timestamp=" + timestamp +
                ", updatedAt=" + updatedAt +
                '}';
    }
}
