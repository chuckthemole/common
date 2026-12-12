package com.rumpus.common.EventLog;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.rumpus.common.Dao.jdbc.AbstractJdbcRowMapper;
import com.rumpus.common.util.Pair;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;

public class EventLogRowMapper extends AbstractJdbcRowMapper<EventLog> {

    public static final String ID = "id";
    public static final String EVENT = "event";
    public static final String COMPONENT = "component";
    public static final String ACTION = "action";
    public static final String USER_ID = "user_id";
    public static final String TIMESTAMP = "timestamp";
    public static final String UPDATED_AT = "updated_at";
    public static final String CONTEXT = "context";
    public static final String METADATA = "metadata";

    private final ObjectMapper objectMapper;

    private EventLogRowMapper(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    public static EventLogRowMapper create(ObjectMapper objectMapper) {
        return new EventLogRowMapper(objectMapper);
    }

    @Override
    protected Function<Pair<ResultSet, Integer>, EventLog> initMapperFunction() {
        return resultSetAndRow -> {
            ResultSet rs = resultSetAndRow.getFirst();
            int row = resultSetAndRow.getSecond();

            try {
                UUID id = UUID.fromString(rs.getString(ID));

                String event = rs.getString(EVENT);
                String component = rs.getString(COMPONENT);

                String actionValue = rs.getString(ACTION);
                EventAction action = actionValue != null
                        ? EventAction.valueOf(actionValue)
                        : null;

                String userIdValue = rs.getString(USER_ID);
                UUID userId = userIdValue != null
                        ? UUID.fromString(userIdValue)
                        : null;

                Timestamp timestampValue = rs.getTimestamp(TIMESTAMP);
                Instant timestamp = timestampValue != null
                        ? timestampValue.toInstant()
                        : null;

                Timestamp updatedAtValue = rs.getTimestamp(UPDATED_AT);
                Instant updatedAt = updatedAtValue != null
                        ? updatedAtValue.toInstant()
                        : null;

                Map<String, Object> context = this.readJsonMap(rs, CONTEXT);

                Map<String, Object> metadata = this.readJsonMap(rs, METADATA);

                EventLog eventLog = new EventLog(
                        event,
                        component,
                        action,
                        userId,
                        context,
                        metadata);
                eventLog.setId(id);
                eventLog.setTimestamp(timestamp);
                eventLog.setUpdatedAt(updatedAt);

                return eventLog;

            } catch (SQLException | IllegalArgumentException e) {
                throw new IllegalStateException(
                        "Failed to map event log from database row " + row, e);
            }
        };
    }

    /**
     * Deserialize a serialized map from a database BLOB.
     *
     * @param bytes
     *                   serialized map bytes
     * @param fieldName
     *                   name of the database field being deserialized
     * @param eventLogId
     *                   UUID of the associated event log
     * @return deserialized map, or an empty map when the value is null
     */
    @SuppressWarnings("unchecked")
    private Map<String, Object> deserializeMap(
            byte[] bytes,
            String fieldName,
            UUID eventLogId) {

        if (bytes == null) {
            return new LinkedHashMap<>();
        }

        try (ObjectInputStream stream = new ObjectInputStream(
                new ByteArrayInputStream(bytes))) {

            Object value = stream.readObject();

            if (!(value instanceof Map<?, ?>)) {
                throw new IllegalStateException(
                        "Expected a Map when deserializing " + fieldName
                                + " for event log ID: " + eventLogId);
            }

            return (Map<String, Object>) value;

        } catch (IOException | ClassNotFoundException e) {
            throw new IllegalStateException(
                    "Failed to deserialize " + fieldName
                            + " for event log ID: " + eventLogId,
                    e);
        }
    }

    private Map<String, Object> readJsonMap(
            ResultSet rs,
            String columnName) throws SQLException {

        String json = rs.getString(columnName);

        if (json == null || json.isBlank()) {
            return new LinkedHashMap<>();
        }

        try {
            return objectMapper.readValue(
                    json,
                    new TypeReference<Map<String, Object>>() {
                    });
        } catch (JsonProcessingException e) {
            throw new SQLException(
                    "Failed to deserialize " + columnName + " for event log",
                    e);
        }
    }

    @Override
    public String toString() {
        return "EventLogRowMapper{}";
    }
}
