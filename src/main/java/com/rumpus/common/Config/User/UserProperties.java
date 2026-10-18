package com.rumpus.common.Config.User;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "properties.tables")
public class UserProperties {

    private String userDetailsTable;
    private String user;

    UserProperties() {
    }

    public String getUserDetailsTable() {
        return this.userDetailsTable;
    }

    public void setUserDetailsTable(String userDetailsTable) {
        this.userDetailsTable = userDetailsTable;
    }

    public String getUser() {
        return this.user;
    }

    public void setUser(String user) {
        this.user = user;
    }
}
