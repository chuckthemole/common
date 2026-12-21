package com.rumpus.common.EventLog.DTO;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

import com.rumpus.common.EventLog.EventAction;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Request DTO for creating an application event.
 *
 * The server is responsible for generating the event ID, timestamp, and
 * authenticated user identity.
 */
public record EventLogCreateRequest(

        @NotBlank(message = "Event name is required")
        @Size(max = 255, message = "Event name cannot exceed 255 characters")
        String event,

        @NotBlank(message = "Component name is required")
        @Size(max = 255, message = "Component name cannot exceed 255 characters")
        String component,

        @NotNull(message = "Event action is required")
        EventAction action,

        @NotNull(message = "User ID is required")
        UUID userId,

        Map<String, Object> context,

        Map<String, Object> metadata

) {

    /**
     * Normalize optional maps and defensively copy their contents.
     */
    public EventLogCreateRequest {

        context = context == null
                ? Collections.emptyMap()
                : Collections.unmodifiableMap(new LinkedHashMap<>(context));

        metadata = metadata == null
                ? Collections.emptyMap()
                : Collections.unmodifiableMap(new LinkedHashMap<>(metadata));
    }
}
