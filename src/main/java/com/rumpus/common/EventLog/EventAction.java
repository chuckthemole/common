package com.rumpus.common.EventLog;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Action performed during an application event")
public enum EventAction {

    CREATE, READ, UPDATE, DELETE, SAVE, ARCHIVE, RESTORE, LOGIN, LOGOUT, EXPORT, IMPORT, OTHER
}
