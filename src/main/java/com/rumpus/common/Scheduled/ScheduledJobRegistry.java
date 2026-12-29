package com.rumpus.common.Scheduled;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.stereotype.Component;

import com.rumpus.common.Log.CommonLogging;
import com.rumpus.common.Log.ICommonLogger;

/**
 * Registry of available scheduled job handlers.
 *
 * Automatically discovers Spring-managed IScheduledJobHandler implementations
 * and resolves them using their stable job keys.
 */
@Component
public class ScheduledJobRegistry {

    private static final ICommonLogger LOGGER = CommonLogging.createLogger(ScheduledJobRegistry.class);

    private final Map<String, IScheduledJobHandler> handlers = new ConcurrentHashMap<>();

    public ScheduledJobRegistry(
            List<IScheduledJobHandler> registeredHandlers) {

        for (IScheduledJobHandler handler : registeredHandlers) {

            Objects.requireNonNull(handler, "Scheduled job handler cannot be null");

            String jobKey = handler.getJobKey();

            if (jobKey == null || jobKey.isBlank()) {
                throw new IllegalStateException(
                        "Scheduled job handler has an invalid job key: "
                                + handler.getClass().getName());
            }

            IScheduledJobHandler existing = handlers.putIfAbsent(jobKey, handler);

            if (existing != null) {
                throw new IllegalStateException(
                        "Duplicate scheduled job handler registered for key: "
                                + jobKey);
            }

            LOGGER.infoLevel(
                    "Registered scheduled job handler: {}",
                    jobKey);
        }

        LOGGER.infoLevel(
                "Registered {} scheduled job handlers",
                String.valueOf(handlers.size()));
    }

    /**
     * Resolves a handler using its job key.
     */
    public IScheduledJobHandler getHandler(String jobKey) {
        return handlers.get(jobKey);
    }
}