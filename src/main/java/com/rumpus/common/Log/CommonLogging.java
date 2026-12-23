package com.rumpus.common.Log;

import java.util.Objects;

import com.rumpus.common.Log.application.SLF4JLoggerFactory;

public final class CommonLogging {

    // TODO: Should we set this in a config in the ctor?
    private static ICommonLoggerFactory loggerFactory = new SLF4JLoggerFactory();

    private CommonLogging() {
    }

    public static ICommonLoggerFactory getLoggerFactory() {
        return CommonLogging.loggerFactory;
    }

    public static void setLoggerFactory(ICommonLoggerFactory factory) {
        CommonLogging.loggerFactory = Objects.requireNonNull(factory);
    }

    public static ICommonLogger createLogger(Class<?> clazz) {
        return CommonLogging.loggerFactory.create(clazz);
    }

}
