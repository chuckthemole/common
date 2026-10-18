package com.rumpus.common.Service.User;

import java.time.Instant;
import java.util.Collection;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import org.springframework.data.domain.Example;
import org.springframework.data.domain.ExampleMatcher;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import com.rumpus.common.ICommon;
import com.rumpus.common.Dao.User.IUserDaoJpa;
import com.rumpus.common.Log.ICommonLogger.LogLevel;
import com.rumpus.common.Service.AbstractServiceJpa;
import com.rumpus.common.User.AbstractCommonUser;
import com.rumpus.common.User.AbstractCommonUserCollection.Sort;
import com.rumpus.common.User.AbstractCommonUserCollection.SortDirection;
import com.rumpus.common.User.AbstractCommonUserMetaData;
import com.rumpus.common.User.UserAuthority;
import com.rumpus.common.User.Requests.CreateUserRequest;

import jakarta.servlet.http.HttpServletRequest;

abstract public class AbstractUserServiceJpa<USER extends AbstractCommonUser<USER, USER_META>,
        USER_META extends AbstractCommonUserMetaData<USER_META>>
        extends
            AbstractServiceJpa<USER, UUID>
        implements
            IUserService<USER, USER_META> {

    private IUserDaoJpa<USER, USER_META> userDaoJpa;

    public AbstractUserServiceJpa(IUserDaoJpa<USER, USER_META> userDaoJpa) {
        super(userDaoJpa);
        this.userDaoJpa = userDaoJpa;
    }

    /**
     * Create a user with the given username.
     *
     * @param username
     *            The username of the user to create.
     * @return A user with the given username.
     */
    abstract public USER createUserWithUsername(String username);

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        LOG_THIS("loadUserByUsername(username)");
        return this.getByUsername(username).getUserDetails(); // TODO: catch NoSuchElementException
    }

    @Override
    public USER getByUsername(String username) {
        USER exampleUser = this.createUserWithUsername(username);
        ExampleMatcher matcher = ExampleMatcher.matching()
                .withIgnoreNullValues() // ignore null values
                .withMatcher(ICommon.USERNAME, ExampleMatcher.GenericPropertyMatchers.exact());
        Example<USER> example = Example.of(exampleUser, matcher);
        return this.userDaoJpa.findOne(example).get(); // TODO: catch NoSuchElementException
    }

    @Override
    public boolean existsByUsername(String username) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'existsByUsername'");
    }

    @Override
    public USER createUser(CreateUserRequest request) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'createUser'");
    }

    @Override
    public USER createUser(USER user) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'createUser'");
    }

    @Override
    public String getKey() {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'getKey'");
    }

    @Override
    public Collection<? extends GrantedAuthority> getGrantedAuthorities(String username) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'getGrantedAuthorities'");
    }

    @Override
    public Set<UserAuthority> getUserRoles(UUID userId) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'getUserRoles'");
    }

    @Override
    public boolean addUserRole(
            UUID userId,
            String role,
            UUID grantedBy,
            Instant expiresAt) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'addUserRole'");
    }

    @Override
    public boolean removeUserRole(UUID userId, String role, UUID revokedBy) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'removeUserRole'");
    }

    @Override
    public boolean existsByUserIdAndAuthority(UUID userId, String authority) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException(
                "Unimplemented method 'existsByUserIdAndAuthority'");
    }

    @Override
    public List<USER> getAllUsers(Sort sort, SortDirection direction) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'getAllUsers'");
    }

    @Override
    public void loginUser(String username, String password, HttpServletRequest request) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'loginUser'");
    }

    private static void LOG_THIS(String... args) {
        ICommon.LOG(AbstractUserServiceJpa.class, args);
    }

    private static void LOG_THIS(LogLevel level, String... args) {
        ICommon.LOG(AbstractUserServiceJpa.class, level, args);
    }

    @Override
    public String toString() {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'toString'");
    }
}
