package com.rumpus.common.Exception.DTO;

import java.time.Instant;

/**
 * Standardized REST API error response.
 *
 * Provides consistent error information to frontend applications.
 */
public record ApiErrorResponse(
        Instant timestamp,
        int status,
        String error,
        String code,
        String message,
        String path) {
}
