package com.rumpus.common;

import java.util.Objects;

import com.rumpus.common.Log.ICommonLogger;
import com.rumpus.common.Log.ICommonLoggerFactory;
import com.rumpus.common.Log.application.SLF4JLoggerFactory;

public final class Common {

    // TODO: Should we set this in a config in the ctor?
    private static ICommonLoggerFactory loggerFactory = new SLF4JLoggerFactory();

    private Common() {
    }

    public static ICommonLoggerFactory getLoggerFactory() {
        return Common.loggerFactory;
    }

    public static void setLoggerFactory(ICommonLoggerFactory factory) {
        Common.loggerFactory = Objects.requireNonNull(factory);
    }

    public static ICommonLogger createLogger(Class<?> clazz) {
        return Common.loggerFactory.create(clazz);
    }

}
