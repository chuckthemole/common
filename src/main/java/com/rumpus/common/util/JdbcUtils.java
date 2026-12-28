package com.rumpus.common.util;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.rumpus.common.Log.CommonLogging;
import com.rumpus.common.Log.ICommonLogger;

/**
 * Common JDBC utility methods.
 *
 * Provides reusable operations for reading and converting database values.
 */
public final class JdbcUtils {

    private static final ICommonLogger LOGGER = CommonLogging.createLogger(JdbcUtils.class);

    private JdbcUtils() {
    }

    // =========================================================================
    // JSON
    // =========================================================================

    /**
     * Deserialize a JSON database column into a map.
     *
     * Null or blank values are represented as empty maps.
     *
     * @param rs
     *            database result set
     * @param columnName
     *            database column name
     * @return deserialized map
     * @throws SQLException
     *             if JSON deserialization fails
     */
    public static Map<String, Object> readJsonMap(
            ResultSet rs,
            String columnName) throws SQLException {

        String json = rs.getString(columnName);

        try {
            return JsonUtils.readMap(json);

        } catch (JsonProcessingException e) {
            throw new SQLException(
                    "Failed to deserialize JSON column: " + columnName,
                    e);
        }
    }

    // =========================================================================
    // Timestamps
    // =========================================================================

    /**
     * Read a SQL timestamp as an Instant.
     *
     * @param rs
     *            database result set
     * @param columnName
     *            database column name
     * @return Instant, or null if the SQL value is null
     * @throws SQLException
     *             if the column cannot be read
     */
    public static Instant readInstant(
            ResultSet rs,
            String columnName) throws SQLException {

        Timestamp timestamp = rs.getTimestamp(columnName);

        return timestamp != null
                ? timestamp.toInstant()
                : null;
    }

    /**
     * Convert an Instant into a SQL Timestamp.
     *
     * @param instant
     *            instant to convert
     * @return Timestamp, or null if the input is null
     */
    public static Timestamp toTimestamp(Instant instant) {
        return instant != null
                ? Timestamp.from(instant)
                : null;
    }

    // =========================================================================
    // UUID
    // =========================================================================

    /**
     * Read a SQL UUID string.
     *
     * @param rs
     *            database result set
     * @param columnName
     *            database column name
     * @return UUID, or null if the SQL value is null
     * @throws SQLException
     *             if the UUID is invalid or cannot be read
     */
    public static UUID readUuid(
            ResultSet rs,
            String columnName) throws SQLException {

        String value = rs.getString(columnName);

        if (value == null) {
            LOGGER.infoLevel("readUuid() value `", columnName, "` returned null.");
            return null;
        }

        try {
            return UUID.fromString(value);

        } catch (IllegalArgumentException e) {
            throw new SQLException(
                    "Invalid UUID in database column: " + columnName,
                    e);
        }
    }

    // =========================================================================
    // Nullable Numeric Values
    // =========================================================================

    /**
     * Read a nullable SQL BIGINT as a Long.
     *
     * Unlike ResultSet.getLong(), this preserves SQL NULL values.
     *
     * @param rs
     *            database result set
     * @param columnName
     *            database column name
     * @return Long, or null if the SQL value is null
     * @throws SQLException
     *             if the column cannot be read
     */
    public static Long readLong(
            ResultSet rs,
            String columnName) throws SQLException {

        long value = rs.getLong(columnName);

        return rs.wasNull() ? null : value;
    }

    // =========================================================================
    // Object Methods
    // =========================================================================

    @Override
    public String toString() {
        return "JdbcUtils{}";
    }
}
