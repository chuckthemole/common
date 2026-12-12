package com.rumpus.common.EventLog.DTO;

import java.time.Instant;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.rumpus.common.EventLog.EventAction;

/**
 * Response DTO representing a persisted application event.
 *
 * Includes the event identity, originating component, action, associated user,
 * timestamps, and additional event context.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record EventLogResponse(

        UUID id,

        String event,

        String component,

        EventAction action,

        UUID userId,

        Instant timestamp,

        Instant updatedAt,

        Map<String, Object> context,

        Map<String, Object> metadata

) {

    /**
     * Defensively copy returned maps.
     */
    public EventLogResponse {

        context = context == null
                ? Collections.emptyMap()
                : Collections.unmodifiableMap(new LinkedHashMap<>(context));

        metadata = metadata == null
                ? Collections.emptyMap()
                : Collections.unmodifiableMap(new LinkedHashMap<>(metadata));
    }
}
