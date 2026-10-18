package com.rumpus.common.Security.User;

import java.util.UUID;

/**
 * Contract for an authenticated principal that represents an application user.
 *
 * The returned UUID must come from the server-side authenticated identity, not
 * from client-supplied request data.
 */
public interface IUserIdPrincipal {

    UUID getUserId();
}
