package com.rumpus.common.util;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

/**
 * Centralized JSON serialization and deserialization utilities.
 *
 * Provides a shared, configured ObjectMapper for the common module.
 */
public final class JsonUtils {

    // =========================================================================
    // Dependencies
    // =========================================================================

    /**
     * Shared ObjectMapper instance.
     *
     * ObjectMapper is thread-safe after configuration, provided it is not
     * subsequently modified.
     */
    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper().findAndRegisterModules();

    private static final TypeReference<Map<String, Object>> MAP_TYPE = new TypeReference<Map<String, Object>>() {
    };

    // =========================================================================
    // Constructor
    // =========================================================================

    private JsonUtils() {
        // Utility class.
    }

    // =========================================================================
    // Serialization
    // =========================================================================

    /**
     * Serialize an object into JSON.
     *
     * @param value
     *            object to serialize
     * @return JSON representation
     * @throws JsonProcessingException
     *             if serialization fails
     */
    public static String toJson(Object value)
            throws JsonProcessingException {

        return OBJECT_MAPPER.writeValueAsString(value);
    }

    /**
     * Serialize a map into JSON.
     *
     * Null maps are represented as empty JSON objects.
     *
     * @param map
     *            map to serialize
     * @return JSON representation
     */
    public static String writeMap(Map<String, Object> map) {
        try {
            return OBJECT_MAPPER.writeValueAsString(
                    map == null ? Collections.emptyMap() : map);
        } catch (JsonProcessingException e) {
            throw new IllegalArgumentException("Failed to serialize map to JSON", e);
        }
    }

    // =========================================================================
    // Deserialization
    // =========================================================================

    /**
     * Deserialize JSON into the requested type.
     *
     * @param json
     *            JSON input
     * @param type
     *            target type reference
     * @return deserialized object
     * @throws JsonProcessingException
     *             if deserialization fails
     */
    public static <T> T fromJson(
            String json,
            TypeReference<T> type)
            throws JsonProcessingException {

        return OBJECT_MAPPER.readValue(json, type);
    }

    /**
     * Deserialize JSON into a Map<String, Object>.
     *
     * Null or blank JSON values are represented as empty maps.
     *
     * @param json
     *            JSON input
     * @return deserialized map
     * @throws JsonProcessingException
     *             if deserialization fails
     */
    public static Map<String, Object> readMap(String json)
            throws JsonProcessingException {

        if (json == null || json.isBlank()) {
            return new LinkedHashMap<>();
        }

        Map<String, Object> result = OBJECT_MAPPER.readValue(json, MAP_TYPE);

        return result != null ? result : new LinkedHashMap<>();
    }
}
