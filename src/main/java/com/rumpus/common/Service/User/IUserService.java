package com.rumpus.common.Service.User;

import java.time.Instant;
import java.util.Collection;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.stereotype.Service;

import com.rumpus.common.Service.IService;
import com.rumpus.common.User.AbstractCommonUser;
import com.rumpus.common.User.AbstractCommonUserCollection.Sort;
import com.rumpus.common.User.AbstractCommonUserCollection.SortDirection;
import com.rumpus.common.User.AbstractCommonUserMetaData;
import com.rumpus.common.User.UserAuthority;
import com.rumpus.common.User.Requests.CreateUserRequest;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

@Service("userDetailsService") // TODO: look at this annotation and see if we could put in IService?
                               // or remove it? - chuck
public interface IUserService<USER extends AbstractCommonUser<USER, META>,
        META extends AbstractCommonUserMetaData<META>>
        extends
            IService<USER, UUID>,
            UserDetailsService {

    /**
     * Get a user by their username.
     *
     * @param username
     *            The username of the user to get.
     * @return The user with the given username. If no user is found, return null.
     *         If more than one user is found, return null. TODO: I don't like this.
     *         I think it should throw an exception if more than one user is found
     *         or maybe an Optional. - chuck
     */
    public USER getByUsername(String username);

    /**
     * Get the user details for a user with the given username.
     *
     * @param username
     *            The username of the user to get the details for.
     * @return The {@link UserDetails} for the user with the given username.
     */
    public UserDetails loadUserByUsername(String username);

    /**
     * Check if a user exists with the given username.
     *
     * @param username
     *            the username to check
     *
     * @return true if a user exists, false otherwise
     */
    boolean existsByUsername(String username);

    public List<USER> getAllUsers(Sort sort, SortDirection direction);

    /**
     * Create a new user from a {@link CreateUserRequest}.
     * <p>
     * This method is responsible for:
     * <ul>
     * <li>Validating uniqueness of username</li>
     * <li>Assigning a generated UUID</li>
     * <li>Setting default metadata</li>
     * <li>Assigning default roles/authorities</li>
     * </ul>
     *
     * @param request
     *            the user creation request containing required fields
     *
     * @return the persisted {@link USER} entity
     *
     * @throws IllegalArgumentException
     *             if username already exists or request is invalid
     */
    USER createUser(CreateUserRequest request);

    /**
     * Create a new user from an existing {@link AbstractCommonUser} instance.
     * <p>
     * This method is responsible for:
     * <ul>
     * <li>Validating uniqueness of username</li>
     * <li>Assigning a generated UUID (if not already set)</li>
     * <li>Ensuring required metadata is initialized</li>
     * <li>Assigning default roles/authorities (if missing)</li>
     * <li>Persisting the user entity</li>
     * </ul>
     *
     * <p>
     * This overload is intended for cases where a user object is already
     * constructed (e.g. from factories, mappers, or internal services).
     *
     * @param user
     *            the fully or partially constructed user entity
     *
     * @return the persisted {@link USER} entity
     *
     * @throws IllegalArgumentException
     *             if username already exists or user data is invalid
     */
    USER createUser(USER user);

    /**
     * Get the Spring Security authorities assigned to a user.
     *
     * @param username
     *            the username of the user
     * @return the user's granted authorities, suitable for Spring Security
     * @throws IllegalArgumentException
     *             if username is null or blank
     * @throws IllegalStateException
     *             if the authority DAO returns invalid data
     */
    Collection<? extends GrantedAuthority> getGrantedAuthorities(String username);

    /**
     * Get all roles assigned to a user.
     *
     * @param userId
     *            the user id
     * @return set of {@link UserAuthority} assigned to the user
     */
    Set<UserAuthority> getUserRoles(UUID userId);

    /**
     * Get a specific role assignment for a user.
     *
     * @param userId
     *            UUID of the user
     * @param role
     *            authority name, such as ROLE_ADMIN
     * @return the matching {@link UserAuthority}, or {@code null} if the user does
     *         not have the specified assignment
     * @throws IllegalArgumentException
     *             if userId or role is null or blank
     */
    UserAuthority getUserRole(UUID userId, String role);

    /**
     * Add a role to a user.
     * <p>
     * This method should be idempotent: adding an existing role should not create
     * duplicates or error.
     *
     * @param userId
     *            the user id
     * @param role
     *            the role to assign
     * @param grantedBy
     *            the user who granted the role
     * @param expiresAt
     *            the time at which the role assignment expires
     * @return true if the role was added, false otherwise
     *
     * @throws IllegalArgumentException
     *             if user does not exist or role is invalid
     */
    boolean addUserRole(UUID userId, String role, UUID grantedBy, Instant expiresAt);

    /**
     * Removes a role assignment from a user.
     *
     * <p>
     * If the user does not have the specified role, the operation should be a no-op
     * and return {@code false}.
     * </p>
     *
     * <p>
     * The {@code revokedBy} parameter identifies the administrator or system actor
     * initiating the revocation. It is reserved for future audit logging. The
     * current implementation does not persist or otherwise record this value.
     * </p>
     *
     * <p>
     * Future implementations may delegate revocation event logging to a dedicated
     * logging or audit service.
     * </p>
     *
     * @param userId
     *            UUID of the user whose role is being removed
     * @param role
     *            authority name to remove
     * @param revokedBy
     *            UUID of the actor performing the removal; reserved for future
     *            audit logging
     * @return {@code true} if an assignment was removed, {@code false} if no
     *         matching assignment existed
     * @throws IllegalArgumentException
     *             if the user does not exist or the arguments are invalid
     */
    boolean removeUserRole(UUID userId, String role, UUID revokedBy);

    /**
     * Check whether a user has a specific authority assigned.
     *
     * @param userId
     *            the UUID of the user
     * @param authority
     *            the name of the authority
     * @return true if the user has the authority assigned, false otherwise
     */
    boolean existsByUserIdAndAuthority(UUID userId, String authority);

    /**
     * Determines whether an authority is currently assigned to any users.
     *
     * @param authority
     *            name of the authority to check, for example {@code ROLE_ADMIN}
     * @return {@code true} if at least one user has the authority, {@code false}
     *         otherwise
     */
    boolean existsByAuthority(String authority);

    /**
     * Authenticate a user and establish an authenticated HTTP session.
     * <p>
     * This method is responsible for:
     * <ul>
     * <li>Authenticating the supplied username and password through the servlet
     * container</li>
     * <li>Creating or retrieving the current {@link HttpSession}</li>
     * <li>Marking the session as authenticated</li>
     * <li>Persisting the current Spring Security context in the session</li>
     * </ul>
     *
     * <p>
     * Implementations should throw an exception if authentication fails rather than
     * silently ignoring errors whenever possible.
     *
     * @param username
     *            the username of the user to authenticate
     *
     * @param password
     *            the user's plaintext password used for authentication
     *
     * @param request
     *            the current {@link HttpServletRequest} used to establish the
     *            authenticated session
     *
     * @throws jakarta.servlet.ServletException
     *             if the servlet container fails to authenticate the user
     */
    public void loginUser(
            String username,
            String password,
            HttpServletRequest request);

    /**
     * Get the key for this service. TODO: look into this more. Am I using this??
     *
     * @return
     */
    public String getKey();
}
