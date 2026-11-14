package com.rumpus.common.Controller.User;

import java.net.URI;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import com.rumpus.common.Security.User.IAuthenticatedUserIdResolver;
import com.rumpus.common.Service.User.IAuthorityService;
import com.rumpus.common.Service.User.IUserService;
import com.rumpus.common.User.AbstractCommonUser;
import com.rumpus.common.User.AbstractCommonUserMetaData;
import com.rumpus.common.User.CommonAuthority;
import com.rumpus.common.User.UserAuthority;
import com.rumpus.common.User.DTO.UserAuthorityResponse;
import com.rumpus.common.User.Requests.CreateAuthorityRequest;
import com.rumpus.common.User.Requests.GrantUserAuthorityRequest;

import jakarta.servlet.http.HttpServletRequest;

@RestController
public class AuthorityRolesController<USER extends AbstractCommonUser<USER, USER_META>,
        USER_META extends AbstractCommonUserMetaData<USER_META>,
        USER_SERVICE extends IUserService<USER, USER_META>,
        AUTHORITY_SERVICE extends IAuthorityService>
        implements
            IAuthorityRolesController {

    /**
     * Service responsible for user-related business operations.
     */
    protected final USER_SERVICE userService;

    /**
     * Service responsible for authority-related business operations.
     */
    protected final AUTHORITY_SERVICE authorityRolesService;

    /**
     * Resolver for the currently authenticated user's ID.
     */
    private final IAuthenticatedUserIdResolver userIdResolver;

    public AuthorityRolesController(
            USER_SERVICE userService,
            AUTHORITY_SERVICE authorityRolesService,
            IAuthenticatedUserIdResolver userIdResolver) {
        this.userService = userService;
        this.authorityRolesService = authorityRolesService;
        this.userIdResolver = userIdResolver;
    }

    @Override
    public ResponseEntity<List<CommonAuthority>> getAuthorities() {
        return ResponseEntity.ok(
                authorityRolesService.getAll());
    }

    @Override
    public ResponseEntity<CommonAuthority> createAuthority(
            CreateAuthorityRequest request) {

        CommonAuthority created = authorityRolesService.createAuthority(request);

        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{authority}")
                .buildAndExpand(created.getAuthority())
                .toUri();

        return ResponseEntity.created(location).body(created);
    }

    @Override
    public ResponseEntity<Void> deleteAuthority(String authority) {

        authorityRolesService.deleteAuthority(authority);

        return ResponseEntity.noContent().build();
    }

    @Override
    public ResponseEntity<Set<UserAuthorityResponse>> getUserRoles(
            UUID userId) {

        Set<UserAuthority> userRoles = this.userService.getUserRoles(userId);
        Set<UserAuthorityResponse> responses = userRoles.stream()
                .map(UserAuthorityResponse::from)
                .collect(java.util.stream.Collectors.toSet());

        return responses.isEmpty()
                ? ResponseEntity.noContent().build()
                : ResponseEntity.ok(responses);
    }

    @Override
    public ResponseEntity<UserAuthorityResponse> grantUserRole(
            UUID userId,
            GrantUserAuthorityRequest request,
            HttpServletRequest servletRequest) {

        UUID grantedBy = this.userIdResolver.resolveCurrentUserId();

        boolean isCreated = this.userService.addUserRole(
                userId,
                request.getAuthority(),
                grantedBy,
                request.getExpiresAt());

        if (!isCreated) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
        UserAuthority created = this.userService.getUserRole(userId, request.getAuthority());

        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{authority}")
                .buildAndExpand(created.getAuthority())
                .toUri();

        final UserAuthorityResponse response = UserAuthorityResponse.from(created);
        return ResponseEntity.created(location).body(response);
    }

    @Override
    public ResponseEntity<Void> revokeUserRole(
            UUID userId,
            String authority,
            HttpServletRequest servletRequest) {

        UUID revokedBy = userIdResolver.resolveCurrentUserId();

        boolean isRemoved = this.userService.removeUserRole(userId, authority, revokedBy);
        if (!isRemoved) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }

        return ResponseEntity.noContent().build();
    }
}
