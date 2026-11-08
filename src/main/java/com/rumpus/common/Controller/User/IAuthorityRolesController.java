
package com.rumpus.common.Controller.User;

import java.util.List;
import java.util.Set;
import java.util.UUID;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;

import com.rumpus.common.Controller.ICommonController;
import com.rumpus.common.User.CommonAuthority;
import com.rumpus.common.User.UserAuthority;
import com.rumpus.common.User.DTO.UserAuthorityResponse;
import com.rumpus.common.User.Requests.CreateAuthorityRequest;
import com.rumpus.common.User.Requests.GrantUserAuthorityRequest;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;

/**
 * Administrative controller for authority definitions and user-role
 * assignments.
 *
 * <p>
 * Authority definitions describe available roles, such as ROLE_ADMIN and
 * ROLE_DISABLED_USER. UserAuthority represents an assignment of one of those
 * roles to a particular user.
 * </p>
 *
 * <p>
 * The implementation must derive the granting administrator's UUID from the
 * authenticated server-side identity. It must not trust a client-supplied UUID
 * as proof of authorization.
 * </p>
 *
 * <p>
 * Expiration timestamps are expressed as ISO-8601 UTC instants. A null
 * expiration represents a non-expiring assignment.
 * </p>
 */
@RequestMapping(IAuthorityRolesController.PATH_AUTHORITY_ROLES)
@PreAuthorize("hasRole('ADMIN')")
public interface IAuthorityRolesController extends ICommonController {

    String PATH_AUTHORITY_ROLES = "/admin/authority-roles";

    String PATH_AUTHORITIES = "";

    String PATH_USER_ROLES = "/users/{userId}/roles";

    String PATH_USER_ROLE = PATH_USER_ROLES + "/{authority}";

    /**
     * Retrieve all registered authority definitions.
     */
    @GetMapping
    @Operation(summary = "Get authority definitions", description = "Returns all registered role and authority definitions.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Authority definitions retrieved"),
            @ApiResponse(responseCode = "403", description = "Administrator access required")
    })
    ResponseEntity<List<CommonAuthority>> getAuthorities();

    /**
     * Register a new authority definition.
     *
     * Example: ROLE_DISABLED_USER.
     *
     * This creates the role definition; it does not assign that role to any user.
     */
    @PostMapping
    @Operation(summary = "Create authority definition", description = """
            Registers a new authority definition, such as
            ROLE_DISABLED_USER. This does not grant the authority
            to any user.
            """)
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Authority created"),
            @ApiResponse(responseCode = "400", description = "Invalid authority name"),
            @ApiResponse(responseCode = "409", description = "Authority already exists"),
            @ApiResponse(responseCode = "403", description = "Administrator access required")
    })
    ResponseEntity<CommonAuthority> createAuthority(
            @Valid
            @RequestBody
            CreateAuthorityRequest request);

    /**
     * Delete an authority definition.
     *
     * This removes the authority definition; it does not automatically revoke
     * existing user assignments unless explicitly handled by the implementation.
     */
    @DeleteMapping("/{authority}")
    @Operation(summary = "Delete authority definition", description = """
            Deletes an existing authority definition, such as
            ROLE_DISABLED_USER.
            """)
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Authority deleted"),
            @ApiResponse(responseCode = "404", description = "Authority not found"),
            @ApiResponse(responseCode = "409", description = "Authority is currently assigned to users"),
            @ApiResponse(responseCode = "403", description = "Administrator access required")
    })
    ResponseEntity<Void> deleteAuthority(
            @PathVariable("authority")
            String authority);

    /**
     * Retrieve all role assignments for a user.
     */
    @GetMapping(PATH_USER_ROLES)
    @Operation(summary = "Get user authority assignments", description = "Returns the authority assignments for the specified user.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Assignments retrieved"),
            @ApiResponse(responseCode = "404", description = "User not found"),
            @ApiResponse(responseCode = "403", description = "Administrator access required")
    })
    ResponseEntity<Set<UserAuthority>> getUserRoles(
            @Parameter(description = "UUID of the target user")
            @PathVariable("userId")
            UUID userId);

    /**
     * Grant an authority to a user.
     *
     * The implementation records the authenticated administrator's UUID as
     * grantedBy, along with the requested expiration timestamp.
     */
    @PostMapping(PATH_USER_ROLES)
    @Operation(summary = "Grant authority to user", description = """
            Assigns a registered authority to a user. The implementation
            records the authenticated administrator as the grantor and
            stores the optional expiration timestamp.
            """)
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Authority assignment created"),
            @ApiResponse(responseCode = "400", description = "Invalid request or expiration timestamp"),
            @ApiResponse(responseCode = "404", description = "User or authority definition not found"),
            @ApiResponse(responseCode = "409", description = "Conflicting assignment"),
            @ApiResponse(responseCode = "403", description = "Administrator access required")
    })
    ResponseEntity<UserAuthorityResponse> grantUserRole(
            @Parameter(description = "UUID of the target user")
            @PathVariable("userId")
            UUID userId,

            @Valid
            @RequestBody
            GrantUserAuthorityRequest request,

            HttpServletRequest servletRequest);

    /**
     * Remove a user's assignment for a particular authority.
     *
     * This removes the assignment, not the authority definition itself.
     */
    @DeleteMapping(PATH_USER_ROLE)
    @Operation(summary = "Revoke user authority", description = """
            Removes the specified authority assignment from a user.
            The authority definition remains available for other users.
            """)
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Authority assignment removed"),
            @ApiResponse(responseCode = "404", description = "User or assignment not found"),
            @ApiResponse(responseCode = "403", description = "Administrator access required")
    })
    ResponseEntity<Void> revokeUserRole(
            @Parameter(description = "UUID of the target user")
            @PathVariable("userId")
            UUID userId,

            @Parameter(description = "Authority name, such as ROLE_DISABLED_USER")
            @PathVariable("authority")
            String authority,

            HttpServletRequest servletRequest);
}
