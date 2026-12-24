package com.rumpus.common.Manager;

import com.rumpus.common.ICommon;

public abstract class AbstractSetItem
        implements
            ISetItem {

    private String uniqueId = null;

    public AbstractSetItem() {
    }

    @Override
    public void setUniqueId(String id) {
        if (id == null) {
            ICommon.LOG(AbstractSetItem.class, "Failed to set unique id: ", id);
            return;
        }
        this.uniqueId = id;
    }

    @Override
    public String getUniqueId() {
        return this.uniqueId;
    }

    @Override
    public boolean hasUniqueId() {
        return this.uniqueId != null;
    }
}
