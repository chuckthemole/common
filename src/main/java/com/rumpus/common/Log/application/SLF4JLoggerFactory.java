package com.rumpus.common.Log.application;

import com.rumpus.common.Log.ICommonLogger;
import com.rumpus.common.Log.ICommonLoggerFactory;

public class SLF4JLoggerFactory implements ICommonLoggerFactory {

    @Override
    public ICommonLogger create(Class<?> clazz) {
        return SLF4JLogger.create(clazz);
    }

}
