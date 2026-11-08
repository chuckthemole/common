package com.rumpus.common.User.DTO;

import java.time.Instant;

import com.rumpus.common.User.UserAuthority;

public record UserAuthorityResponse(
        Integer id,
        String username,
        String authority,
        Instant createdAt,
        String grantedBy,
        Instant expiresAt,
        boolean active,
        boolean expired) {
    public static UserAuthorityResponse from(UserAuthority userAuthority) {

        return new UserAuthorityResponse(
                userAuthority.getId(),
                userAuthority.getUsername(),
                userAuthority.getAuthority().getAuthority(),
                userAuthority.getCreatedAt(),
                userAuthority.getGrantedBy().toString(),
                userAuthority.getExpiresAt(),
                userAuthority.isActive(),
                userAuthority.isExpired());
    }
}
