package com.rumpus.common.views.Template;

import com.rumpus.common.Log.CommonLogging;
import com.rumpus.common.Log.ICommonLogger;
import com.rumpus.common.User.AbstractCommonUser;
import com.rumpus.common.User.AbstractCommonUserMetaData;
import com.rumpus.common.User.IUserFactory;

abstract public class AbstractUserTemplate<USER extends AbstractCommonUser<USER, USER_META>,
        USER_META extends AbstractCommonUserMetaData<USER_META>>
        extends
            AbstractTemplate
        implements
            IUserTemplate<USER, USER_META> {

    private static final ICommonLogger LOGGER = CommonLogging
            .createLogger(AbstractUserTemplate.class);

    public static final String USERNAME_TILE_KEY = "username";
    public static final String EMAIL_TILE_KEY = "email";
    public static final String AUTHORITIES_TILE_KEY = "authorities";

    private AbstractCommonUser<USER, USER_META> user; // TODO: this can't be USER?
    private final IUserFactory<USER, USER_META> userFactory;

    public AbstractUserTemplate(
            AbstractCommonUser<USER, USER_META> user,
            IUserFactory<USER, USER_META> userFactory) {
        this.user = user;
        this.userFactory = userFactory;
        this.inititialize();
    }

    @Override
    public void setComponents() {
    }

    @Override
    public void addComponentsToMap() {
        this.put(USERNAME_TILE_KEY, initUsername());
        this.put(EMAIL_TILE_KEY, initEmail());
        this.put(AUTHORITIES_TILE_KEY, initAuthorities());
    }

    @Override
    public AbstractCommonUser<USER, USER_META> getUser() {
        LOGGER.infoLevel("AbstractUserTemplate::getUser");
        if (user == null) {
            LOGGER.infoLevel("AbstractUserTemplate::getUser: user is null");
            return null;
        }
        return user;
    }

    @Override
    @SuppressWarnings("unchecked")
    public void setUser(AbstractCommonUser<?, ?> user) {
        this.user = (AbstractCommonUser<USER, USER_META>) user;
    }
}
