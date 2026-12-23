package com.rumpus.common;

import java.util.Objects;

import com.rumpus.common.Log.ICommonLoggerFactory;
import com.rumpus.common.Log.application.SLF4JLoggerFactory;

public final class Common {

    private static ICommonLoggerFactory loggerFactory = new SLF4JLoggerFactory();

    private Common() {
    }

    public static ICommonLoggerFactory getLoggerFactory() {
        return loggerFactory;
    }

    public static void setLoggerFactory(ICommonLoggerFactory factory) {
        loggerFactory = Objects.requireNonNull(factory);
    }

}
