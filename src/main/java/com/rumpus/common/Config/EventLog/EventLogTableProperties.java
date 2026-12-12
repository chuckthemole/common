package com.rumpus.common.Config.EventLog;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "properties.tables")
public class EventLogTableProperties {

    private String eventLogTable;

    EventLogTableProperties() {
    }

    public String getEventLogTable() {
        return eventLogTable;
    }

    public void setEventLogTable(String eventLogTable) {
        this.eventLogTable = eventLogTable;
    }

}
