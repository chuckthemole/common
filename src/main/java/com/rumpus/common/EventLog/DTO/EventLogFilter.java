package com.rumpus.common.EventLog.DTO;

import java.time.Instant;
import java.util.UUID;

import com.rumpus.common.EventLog.EventAction;

/**
 * Filter criteria for retrieving application event logs.
 *
 * All fields are optional. Non-null fields are used as search criteria.
 */
public record EventLogFilter(

        String event,

        String component,

        EventAction action,

        UUID userId,

        String application,

        Instant from,

        Instant to

) {

    /**
     * Validates the requested date range.
     *
     * @throws IllegalArgumentException
     *             if the start date is after the end date
     */
    public EventLogFilter {

        if (from != null && to != null && from.isAfter(to)) {
            throw new IllegalArgumentException(
                    "The start date cannot be after the end date");
        }
    }
}
