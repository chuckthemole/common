package com.rumpus.common.Service.User;

import java.util.Collection;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import com.rumpus.common.User.UserAuthority;

/**
 * Utility class for mapping user authorities to Spring Security authorities.
 */
public final class UserAuthorityMapper {

    private UserAuthorityMapper() {
    }

    /**
     * Convert user role assignments into Spring Security authorities.
     *
     * @param userAuthorities
     *            role assignments to convert
     * @return the corresponding Spring Security authorities
     * @throws IllegalArgumentException
     *             if the input set is null
     * @throws IllegalStateException
     *             if an assignment or authority is invalid
     */
    public static Collection<? extends GrantedAuthority> fromUserAuthorities(
            Set<UserAuthority> userAuthorities) {

        if (userAuthorities == null) {
            throw new IllegalArgumentException(
                    "User authorities must not be null.");
        }

        return userAuthorities.stream()
                .map(userRole -> {
                    if (userRole == null) {
                        throw new IllegalStateException(
                                "Null UserAuthority encountered.");
                    }

                    if (userRole.getAuthority() == null) {
                        throw new IllegalStateException(
                                "Null authority definition encountered.");
                    }

                    String authorityName = userRole.getAuthority().getAuthority();

                    if (authorityName == null || authorityName.isBlank()) {
                        throw new IllegalStateException(
                                "Missing authority name encountered.");
                    }

                    return new SimpleGrantedAuthority(authorityName);
                })
                .collect(Collectors.toSet());
    }
}
