
package com.rumpus.common.User;

import java.util.Collection;
import java.util.Objects;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.rumpus.common.AbstractCommonObject;
import com.rumpus.common.Log.ICommonLogger.LogLevel;
import com.rumpus.common.Service.User.IUserService;

/**
 * Authenticates users and creates Spring Security authentication tokens.
 *
 * @param <USER>
 *            the application user type
 * @param <USER_META>
 *            the user metadata type
 */
public final class CommonAuthenticationManager<USER extends AbstractCommonUser<USER, USER_META>,
        USER_META extends AbstractCommonUserMetaData<USER_META>>
        extends
            AbstractCommonObject
        implements
            AuthenticationManager {

    /** Retrieves users and their authorities. */
    private final IUserService<USER, USER_META> userService;

    /** Verifies submitted passwords against stored hashes. */
    private final PasswordEncoder passwordEncoder;

    /**
     * Creates an authentication manager.
     *
     * @param userService
     *            user lookup and authority service
     * @param passwordEncoder
     *            password verification strategy
     */
    public CommonAuthenticationManager(
            IUserService<USER, USER_META> userService,
            PasswordEncoder passwordEncoder) {
        this.userService = Objects.requireNonNull(
                userService, "User service must not be null.");
        this.passwordEncoder = Objects.requireNonNull(
                passwordEncoder, "Password encoder must not be null.");
    }

    /**
     * Authenticates credentials and returns an authenticated token.
     *
     * @param authentication
     *            the authentication request
     * @return the authenticated token
     * @throws BadCredentialsException
     *             if the credentials are invalid
     */
    @Override
    public Authentication authenticate(Authentication authentication)
            throws AuthenticationException {

        if (authentication == null) {
            throw new BadCredentialsException("Invalid credentials.");
        }

        final String username = authentication.getName();
        final Object credentials = authentication.getCredentials();

        if (username == null || username.isBlank()
                || !(credentials instanceof String password)
                || password.isEmpty()) {
            throw new BadCredentialsException("Invalid credentials.");
        }

        // Load the user and stored password hash.
        final USER user = this.userService.getByUsername(username);

        if (user == null || user.getUserDetails() == null) {
            throw new BadCredentialsException("Invalid credentials.");
        }

        final CommonUserDetails userDetails = user.getUserDetails();
        final String encodedPassword = userDetails.getPassword();

        // Verify the submitted password.
        if (encodedPassword == null
                || !this.passwordEncoder.matches(password, encodedPassword)) {
            LOG_THIS(LogLevel.INFO, "Authentication failed for username: ", username);
            throw new BadCredentialsException("Invalid credentials.");
        }

        // Reject disabled accounts.
        if (!userDetails.isEnabled()) {
            throw new BadCredentialsException("Invalid credentials.");
        }

        // Load the user's granted authorities.
        final Collection<? extends GrantedAuthority> authorities = this.userService
                .getGrantedAuthorities(username);

        if (authorities == null) {
            throw new IllegalStateException(
                    "User service returned null authorities for username: " + username);
        }

        LOG_THIS(LogLevel.DEBUG, "Authentication successful for username: ", username);

        // Store the populated principal, not just the username.
        return new UsernamePasswordAuthenticationToken(
                userDetails,
                null,
                authorities);
    }

    /** Logs messages using this class as the source. */
    private static void LOG_THIS(String... args) {
        LOG(CommonAuthenticationManager.class, args);
    }

    /** Logs messages at the specified level using this class as the source. */
    private static void LOG_THIS(LogLevel level, String... args) {
        LOG(CommonAuthenticationManager.class, level, args);
    }

    @Override
    public String toString() {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'toString'");
    }
}
