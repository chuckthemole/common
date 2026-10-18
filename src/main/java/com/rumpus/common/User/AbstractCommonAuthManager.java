package com.rumpus.common.User;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.rumpus.common.Dao.User.IAuthorityDao;
import com.rumpus.common.Dao.User.IUserAuthorityDao;
import com.rumpus.common.Dao.User.IUserDao;
import com.rumpus.common.Service.User.AbstractUserService;
import com.rumpus.common.Service.User.UserSecurityService;

abstract public class AbstractCommonAuthManager<USER extends AbstractCommonUser<USER, USER_META>,
        USER_META extends AbstractCommonUserMetaData<USER_META>>
        extends
            AbstractUserService<USER, USER_META>
        implements
            AuthenticationManager {

    public AbstractCommonAuthManager(
            IUserDao<USER, USER_META> dao,
            IUserAuthorityDao userAuthorityDao,
            IAuthorityDao authorityDao,
            UserSecurityService userSecurityService,
            PasswordEncoder passwordEncoder) {
        super(
                dao,
                userAuthorityDao,
                authorityDao,
                userSecurityService,
                null,
                passwordEncoder);
    }

    @Override
    public Authentication authenticate(Authentication authentication)
            throws AuthenticationException {
        LOG("AbstractCommonAuthManager::authenticate");
        final String name = authentication.getName();
        final String password = authentication.getCredentials().toString();

        final USER user = this.userDao.getByUsername(name).get();
        final CommonUserDetails userDetails = user.getUserDetails();
        // final UserDetails ud = this.userSecurityService.loadUserByUsername(name);
        // CommonUserDetails userDetails = CommonUserDetails.createFromUserDetails(ud);

        if (this.userIsAuthenticated(name, password)) {
            LOG("User is authenticated, returning token.");
            // use the credentials
            // and authenticate against the third-party system
            return new UsernamePasswordAuthenticationToken(
                    userDetails,
                    null,
                    this.getGrantedAuthorities(name));
        } else {
            LOG("User is NOT authenticated");
            return null;
        }
    }

    /**
     * This method is used to check if a user is authenticated. It is called by the
     * authenticate method.
     *
     * @param name
     *            The username of the user to check.
     * @param password
     *            The password of the user to check.
     * @return true if the user is authenticated, false otherwise.
     */
    abstract public boolean userIsAuthenticated(String name, String password);
}
