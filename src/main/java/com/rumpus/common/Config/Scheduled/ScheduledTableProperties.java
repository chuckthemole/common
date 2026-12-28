package com.rumpus.common.Config.Scheduled;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "properties.tables")
public class ScheduledTableProperties {

    private String scheduledJobTable;
    private String scheduledJobExecutionTable;

    ScheduledTableProperties() {
    }

    public String getScheduledJobTable() {
        return this.scheduledJobTable;
    }

    public void setScheduledJobTable(String scheduledJobTable) {
        this.scheduledJobTable = scheduledJobTable;
    }

    public String getScheduledJobExecutionTable() {
        return this.scheduledJobExecutionTable;
    }

    public void setScheduledJobExecutionTable(String scheduledJobExecutionTable) {
        this.scheduledJobExecutionTable = scheduledJobExecutionTable;
    }

}
