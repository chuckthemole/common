package com.rumpus.common.EventLog.DTO;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

import com.rumpus.common.EventLog.EventAction;

import jakarta.validation.constraints.Size;

/**
 * Request DTO for updating an existing application event.
 *
 * Event identity, associated user, and original timestamp are intentionally
 * excluded.
 *
 * Null fields indicate that existing values should remain unchanged. Non-null
 * fields replace their corresponding existing values.
 *
 * Example usage: { "component": "ProfilePage", "action": "UPDATE", "metadata":
 * { "updatedField": "username", "reason": "Correction" } }
 */
public record EventLogUpdateRequest(

        @Size(max = 255, message = "Event name cannot exceed 255 characters")
        String event,

        @Size(max = 255, message = "Component name cannot exceed 255 characters")
        String component,

        EventAction action,

        Map<String, Object> context,

        Map<String, Object> metadata

) {

    /**
     * Defensively copy supplied maps.
     */
    public EventLogUpdateRequest {

        context = context == null
                ? null
                : Collections.unmodifiableMap(new LinkedHashMap<>(context));

        metadata = metadata == null
                ? null
                : Collections.unmodifiableMap(new LinkedHashMap<>(metadata));
    }
}
