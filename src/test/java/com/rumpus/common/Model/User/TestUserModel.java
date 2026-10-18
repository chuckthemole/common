package com.rumpus.common.Model.User;

import java.util.UUID;

import com.rumpus.common.Model.IModelIdManager;
import com.rumpus.common.Model.SqlIdManager;
import com.rumpus.common.User.AbstractCommonUser;
import com.rumpus.common.User.CommonUserDetails;

public class TestUserModel extends AbstractCommonUser<TestUserModel, TestUserModelMetaData> {

    TestUserModel(UUID userId, String email, CommonUserDetails userDetails,
            TestUserModelMetaData metaData) {
        super(userId, email, userDetails, metaData);
    }

    /////////////////////////////////
    // end public static factory ////
    /////////////////////////////////

    @Override
    public IModelIdManager<UUID> getIdManager() {
        return new SqlIdManager();
    }
}
