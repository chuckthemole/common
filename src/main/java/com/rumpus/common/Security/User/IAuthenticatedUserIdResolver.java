package com.rumpus.common.Security.User;

import org.springframework.security.access.AccessDeniedException;
import java.util.UUID;

/**
 * Resolves the canonical application user UUID for the current authenticated
 * Spring Security identity.
 *
 * Implementations must fail closed when the identity is missing,
 * unauthenticated, or cannot be mapped to an application user.
 */
public interface IAuthenticatedUserIdResolver {

    /**
     * @return the UUID of the currently authenticated application user
     * @throws AccessDeniedException
     *             if the current identity cannot be resolved
     */
    UUID resolveCurrentUserId();
}
