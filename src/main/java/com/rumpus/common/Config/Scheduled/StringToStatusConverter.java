package com.rumpus.common.Config.Scheduled;

import java.util.Locale;

import org.springframework.core.convert.converter.Converter;

import com.rumpus.common.Scheduled.ScheduledJobExecution.ScheduledJobExecution.Status;

public class StringToStatusConverter implements Converter<String, Status> {

    @Override
    public Status convert(String source) {
        if (source == null || source.isBlank()) {
            return null;
        }

        return Status.valueOf(source.trim().toUpperCase(Locale.ROOT));
    }
}
