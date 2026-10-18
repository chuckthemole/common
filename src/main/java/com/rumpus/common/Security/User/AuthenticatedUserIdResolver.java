package com.rumpus.common.Security.User;

import java.util.UUID;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import com.rumpus.common.AbstractCommonObject;
import com.rumpus.common.Log.ICommonLogger.LogLevel;

/**
 * Resolves the canonical UUID of the currently authenticated Rumpus application
 * user from Spring Security.
 *
 * This component never accepts identity information from request parameters,
 * request bodies, or HTTP headers.
 */
@Component
public final class AuthenticatedUserIdResolver extends AbstractCommonObject
        implements
            IAuthenticatedUserIdResolver {

    private static final String UNRESOLVED_IDENTITY_MESSAGE = "Unable to resolve the authenticated application user.";

    @Override
    public UUID resolveCurrentUserId() {
        LOG_THIS(LogLevel.INFO,
                "resolveCurrentUserId(): resolving authenticated application user.");

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null) {
            LOG_THIS(LogLevel.INFO, "resolveCurrentUserId(): authentication is null.");
            throw new AccessDeniedException(UNRESOLVED_IDENTITY_MESSAGE);
        }

        LOG_THIS(
                LogLevel.INFO,
                "resolveCurrentUserId(): authentication type: ",
                authentication.getClass().getName());

        LOG_THIS(
                LogLevel.INFO,
                "resolveCurrentUserId(): authenticated: ",
                String.valueOf(authentication.isAuthenticated()));

        LOG_THIS(
                LogLevel.INFO,
                "resolveCurrentUserId(): authentication name: ",
                authentication.getName());

        LOG_THIS(
                LogLevel.INFO,
                "resolveCurrentUserId(): granted authorities: ",
                authentication.getAuthorities().toString());

        if (!authentication.isAuthenticated()
                || authentication instanceof AnonymousAuthenticationToken) {
            LOG_THIS(
                    LogLevel.INFO,
                    "resolveCurrentUserId(): authentication is anonymous or unauthenticated.");
            throw new AccessDeniedException(UNRESOLVED_IDENTITY_MESSAGE);
        }

        Object principal = authentication.getPrincipal();

        LOG_THIS(
                LogLevel.INFO,
                "resolveCurrentUserId(): principal type: ",
                principal == null ? "null" : principal.getClass().getName());

        if (!(principal instanceof IUserIdPrincipal userPrincipal)) {
            LOG_THIS(
                    LogLevel.INFO,
                    "resolveCurrentUserId(): principal does not implement IUserIdPrincipal.");
            throw new AccessDeniedException(UNRESOLVED_IDENTITY_MESSAGE);
        }

        UUID userId = userPrincipal.getUserId();

        if (userId == null) {
            LOG_THIS(
                    LogLevel.INFO,
                    "resolveCurrentUserId(): principal returned a null application user ID.");
            throw new AccessDeniedException(UNRESOLVED_IDENTITY_MESSAGE);
        }

        LOG_THIS(
                LogLevel.INFO,
                "resolveCurrentUserId(): successfully resolved application user ID.");

        return userId;
    }

    @Override
    public String toString() {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'toString'");
    }

    private static void LOG_THIS(String... args) {
        LOG(AuthenticatedUserIdResolver.class, args);
    }

    private static void LOG_THIS(LogLevel level, String... args) {
        LOG(AuthenticatedUserIdResolver.class, level, args);
    }
}
