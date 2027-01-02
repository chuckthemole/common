package com.rumpus.common.Config.Logging;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "properties.tables")
public class LoggingTableProperties {

    private String executionLogTable;

    public String getExecutionLogTable() {
        return executionLogTable;
    }

    public void setExecutionLogTable(String executionLogTable) {
        this.executionLogTable = executionLogTable;
    }
}
