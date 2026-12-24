package com.rumpus.common.Log;

public interface ICommonLoggerFactory {

    ICommonLogger create(Class<?> clazz);
}
