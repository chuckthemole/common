
package com.rumpus.common.Log.Execution.DTO;

import java.time.Instant;
import java.util.UUID;

/**
 * API response representing an individual execution log entry.
 *
 * This DTO intentionally contains only fields intended for API consumers.
 */
public record ExecutionLogResponse(
        UUID id,
        UUID executionId,
        Instant timestamp,
        String level,
        String loggerName,
        String threadName,
        String message,
        String throwable) {
}
