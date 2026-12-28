package com.rumpus.common.EventLog;

import com.rumpus.common.Dao.jdbc.AbstractJdbcRowMapper;
import com.rumpus.common.util.JdbcUtils;
import com.rumpus.common.util.Pair;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.sql.ResultSet;
import java.sql.SQLException;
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

    private EventLogRowMapper() {
    }

    public static EventLogRowMapper create() {
        return new EventLogRowMapper();
    }

    @Override
    protected Function<Pair<ResultSet, Integer>, EventLog> initMapperFunction() {
        return resultSetAndRow -> {
            ResultSet rs = resultSetAndRow.getFirst();
            int row = resultSetAndRow.getSecond();

            try {
                UUID id = JdbcUtils.readUuid(rs, ID);

                String event = rs.getString(EVENT);
                String component = rs.getString(COMPONENT);

                String actionValue = rs.getString(ACTION);
                EventAction action = actionValue != null
                        ? EventAction.valueOf(actionValue)
                        : null;

                UUID userId = JdbcUtils.readUuid(rs, USER_ID);

                Instant timestamp = JdbcUtils.readInstant(rs, TIMESTAMP);
                Instant updatedAt = JdbcUtils.readInstant(rs, UPDATED_AT);

                Map<String, Object> context = JdbcUtils.readJsonMap(rs, CONTEXT);

                Map<String, Object> metadata = JdbcUtils.readJsonMap(rs, METADATA);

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
     *            serialized map bytes
     * @param fieldName
     *            name of the database field being deserialized
     * @param eventLogId
     *            UUID of the associated event log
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
}
