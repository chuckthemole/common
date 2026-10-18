package com.rumpus.common.Model.User;

import java.util.UUID;

import com.rumpus.common.User.AbstractUserFactory;
import com.rumpus.common.User.CommonUserDetails;

public class TestUserModelFactory
        extends
            AbstractUserFactory<TestUserModel, TestUserModelMetaData> {

    @Override
    public TestUserModelMetaData createMetaData() {
        return new TestUserModelMetaData();
    }

    @Override
    public TestUserModel createUser(
            UUID userId,
            String username,
            String email,
            String encodedPassword,
            TestUserModelMetaData metaData) {

        final CommonUserDetails userDetails = CommonUserDetails.createWithAll(
                userId,
                username,
                encodedPassword,
                true,
                null,
                false,
                false,
                false);

        return new TestUserModel(userId, email, userDetails, metaData);
    }
}
