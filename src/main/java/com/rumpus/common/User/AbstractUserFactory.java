package com.rumpus.common.User;

import java.util.UUID;

import com.rumpus.common.User.Requests.CreateUserRequest;

abstract public class AbstractUserFactory<USER extends AbstractCommonUser<USER, META>,
        META extends AbstractCommonUserMetaData<META>>
        implements
            IUserFactory<USER, META> {

    @Override
    public USER createFromUserRequest(CreateUserRequest request) {

        USER user = this.createUser(
                // TODO: doing this for now with UUID.
                // May change to injection later.
                UUID.randomUUID(),
                request.getUsername(),
                request.getEmail(),
                request.getPassword(),
                this.createMetaData());

        return user;
    }
}
