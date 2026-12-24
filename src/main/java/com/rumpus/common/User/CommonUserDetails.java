package com.rumpus.common.User;

import java.util.Set;
import java.util.UUID;
import java.util.Objects;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import com.rumpus.common.ICommon;
import com.rumpus.common.Builder.LogBuilder;
import com.rumpus.common.Log.CommonLogging;
import com.rumpus.common.Log.ICommonLogger;
import com.rumpus.common.Security.User.IUserIdPrincipal;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.Column;

/**
 * CommonUserDetails class implementing UserDetails
 *
 * note: UserDetails already implements Serializable
 */
@Schema(description = "CommonUserDetails - implementation of Spring Security's UserDetails interface, encapsulating user authentication and authorization information")
public class CommonUserDetails
        implements
            UserDetails,
            IUserIdPrincipal {

    private static final ICommonLogger LOGGER = CommonLogging.createLogger(CommonUserDetails.class);

    private static final GrantedAuthority GRANTED_AUTH_USER = new SimpleGrantedAuthority(
            ICommon.ROLE_USER);

    private UUID userId;

    @Column(name = "username")
    @Schema(description = "The user's username", example = "john_doe")
    private String username;

    @Column(name = "password")
    @Schema(description = "The user's password", example = "securePassword123")
    private String password;

    @Column(name = "isEnabled")
    @Schema(description = "Indicates if the user is enabled", example = "true")
    private boolean isEnabled;

    // private CommonAuthentication authority;
    @Column(name = "authorities") // TODO: this changed to user_authorities, consider changing and
                                  // injecting
                                  // accordingly
    @Schema(description = "The user's authorities", example = "[\"ROLE_USER\"]")
    private Set<GrantedAuthority> authorities;

    private boolean isAccountNonExpired;
    private boolean isAccountNonLocked;
    private boolean isCredentialsNonExpired;

    private CommonUserDetails(UserDetails details) {
        this.username = details.getUsername();
        this.password = details.getPassword();
        this.isEnabled = details.isEnabled();
        this.isAccountNonExpired = details.isAccountNonExpired();
        this.isAccountNonLocked = details.isAccountNonLocked();
        this.isCredentialsNonExpired = details.isCredentialsNonExpired();
        // this.authority = new CommonAuthentication(details.getUsername(),
        // getAuthorities(), details.getPassword(), details.getUsername(), Map.of(),
        // details.isAccountNonExpired());
        this.authorities = details.getAuthorities() == null || details.getAuthorities().isEmpty()
                ? Set.of(GRANTED_AUTH_USER)
                : Set.copyOf(details.getAuthorities());
    }

    /**
     * Creates user details with authentication information and the application
     * user's unique identifier.
     *
     * @param userId
     *            UUID of the corresponding application user
     * @param username
     *            username used for authentication
     * @param password
     *            encoded password
     * @param isEnabled
     *            whether the account is enabled
     * @param authorities
     *            authorities granted to the user
     * @param isAccountNonExpired
     *            whether the account has not expired
     * @param isAccountNonLocked
     *            whether the account is not locked
     * @param isCredentialsNonExpired
     *            whether the credentials have not expired
     */
    private CommonUserDetails(
            UUID userId,
            String username,
            String password,
            boolean isEnabled,
            Set<GrantedAuthority> authorities,
            boolean isAccountNonExpired,
            boolean isAccountNonLocked,
            boolean isCredentialsNonExpired) {

        this.userId = Objects.requireNonNull(userId, "userId must not be null");
        this.username = username;
        this.password = password;
        this.isEnabled = isEnabled;
        this.authorities = authorities == null || authorities.isEmpty()
                ? Set.of(GRANTED_AUTH_USER)
                : Set.copyOf(authorities);
        this.isAccountNonExpired = isAccountNonExpired;
        this.isAccountNonLocked = isAccountNonLocked;
        this.isCredentialsNonExpired = isCredentialsNonExpired;
    }

    // factory static methods
    // TODO: do we really need all these? Neaten up.
    public static CommonUserDetails createEmptyUserDetails() {
        return new CommonUserDetails(
                UUID.fromString("00000000-0000-0000-0000-000000000001"),
                "",
                "",
                true,
                Set.of(GRANTED_AUTH_USER),
                false,
                false,
                false);
    }

    public static CommonUserDetails createFromUserDetails(UserDetails details) {
        return new CommonUserDetails(details);
    }

    public static CommonUserDetails createFromUsernamePassword(
            UUID userId,
            String username,
            String password,
            boolean isEnabled) {
        return new CommonUserDetails(
                userId,
                username,
                password,
                isEnabled,
                null,
                false,
                false,
                false);
    }

    public static CommonUserDetails createFromUsernamePasswordAuthority(
            UUID userId,
            String username,
            String password,
            Set<GrantedAuthority> authorities,
            boolean isEnabled) {
        return new CommonUserDetails(
                userId,
                username,
                password,
                isEnabled,
                authorities,
                false,
                false,
                false);
    }

    /**
     * Creates a fully populated user principal.
     *
     * @param userId
     *            UUID of the corresponding application user
     * @param username
     *            username used for authentication
     * @param password
     *            encoded password
     * @param isEnabled
     *            whether the account is enabled
     * @param authorities
     *            authorities granted to the user
     * @param isAccountNonExpired
     *            whether the account has not expired
     * @param isAccountNonLocked
     *            whether the account is not locked
     * @param isCredentialsNonExpired
     *            whether the credentials have not expired
     * @return a fully populated user principal
     */
    public static CommonUserDetails createWithAll(
            UUID userId,
            String username,
            String password,
            boolean isEnabled,
            Set<GrantedAuthority> authorities,
            boolean isAccountNonExpired,
            boolean isAccountNonLocked,
            boolean isCredentialsNonExpired) {

        return new CommonUserDetails(
                userId,
                username,
                password,
                isEnabled,
                authorities,
                isAccountNonExpired,
                isAccountNonLocked,
                isCredentialsNonExpired);
    }

    /**
     * Returns the UUID of the application user associated with this principal.
     *
     * <p>
     * This identifier belongs to the application user record, not necessarily the
     * authentication record in the {@code users} table.
     * </p>
     *
     * @return the application user's UUID
     */
    @Override
    public UUID getUserId() {
        return userId;
    }

    public void setUserId(UUID userId) {
        this.userId = userId;
    }

    @Override
    public Set<GrantedAuthority> getAuthorities() {
        // if(authority != null) { // TODO: spring is not liking this. figure out why?
        // return this.authority.getAuthorities();
        // }
        // return Set.of(); // return empty set if none can be found
        return this.authorities == null || this.authorities.isEmpty() ? Set.of() : this.authorities;
    }

    @Override
    public String getPassword() {
        return this.password;
    }

    @Override
    public String getUsername() {
        return this.username;
    }

    @Override
    public boolean isAccountNonExpired() {
        return this.isAccountNonExpired;
    }

    @Override
    public boolean isAccountNonLocked() {
        return this.isAccountNonLocked;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return this.isCredentialsNonExpired;
    }

    @Override
    public boolean isEnabled() {
        return this.isEnabled;
    }

    public void setAuthorities(Set<GrantedAuthority> authorities) {
        this.authorities = authorities;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public void setIsAccountNonExpired(boolean isAccountNonExpired) {
        this.isAccountNonExpired = isAccountNonExpired;
    }

    public void setIsAccountNonLocked(boolean isAccountNonLocked) {
        this.isAccountNonLocked = isAccountNonLocked;
    }

    public void setIsCredentialsNonExpired(boolean isCredentialsNonExpired) {
        this.isCredentialsNonExpired = isCredentialsNonExpired;
    }

    public void setIsEnabled(boolean isEnabled) {
        this.isEnabled = isEnabled;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("\n Class: ").append(this.getClass().getSimpleName()).append("\n")
                .append(" Username: ").append(this.username).append("\n")
                .append(" Password: ").append("**********").append("\n")
                .append(" isEnabled: ").append(this.isEnabled);
        return sb.toString();
    }

    @Override
    public boolean equals(Object o) {
        LOGGER.infoLevel("CommonUserDetails::equals()");
        if (o == this) {
            return true;
        } else if (!(o instanceof CommonUserDetails)) {
            return false;
        }

        @SuppressWarnings(ICommon.UNCHECKED)
        CommonUserDetails user = (CommonUserDetails) o;

        boolean flag = true;
        if (!this.usernameIsEqual(user)) {
            LogBuilder log = LogBuilder.logBuilderFromStringArgs(
                    "\nUsernames are not equal",
                    "\nUser 1: ",
                    this.username,
                    "\nUser 2: ",
                    user.username);
            LOGGER.infoLevel(log.toString());
            flag = false;
        }
        // TODO need to do some work with passwords. come back to this later for
        // equality - chuck 6/8/2023
        // if(!this.passwordIsEqual(user)) {
        // LogBuilder log = LogBuilder.logBuilderFromStringArgs("\nPasswords are not
        // equal", "\nUser 1: ", this.password, "\nUser 2: ", user.password);
        // log.info();
        // flag = false;
        // }
        return flag;
    }

    private boolean usernameIsEqual(CommonUserDetails user) {
        return this.getUsername().equals(user.username) ? true : false;
    }

    private boolean passwordIsEqual(CommonUserDetails user) {
        return this.getPassword().equals(user.password) ? true : false;
    }
}
