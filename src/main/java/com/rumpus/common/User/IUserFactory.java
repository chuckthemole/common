package com.rumpus.common.User;

import java.util.UUID;

import com.rumpus.common.User.Requests.CreateUserRequest;

public interface IUserFactory<USER extends AbstractCommonUser<USER, META>,
        META extends AbstractCommonUserMetaData<META>> {

    /**
     * @return a new user instance
     */
    USER createUser(
            UUID userId,
            String username,
            String email,
            String encodedPassword,
            META userMeta);

    /**
     * Create a new initialized user from a request.
     *
     * @param request
     *            create user request
     *
     * @return initialized user
     */
    USER createFromUserRequest(CreateUserRequest request);

    /**
     * Create empty metadata for a user.
     *
     * @return empty metadata
     */
    META createMetaData();
}
