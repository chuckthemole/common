
package com.rumpus.common.User.Requests;

import java.time.Instant;

import io.swagger.v3.oas.annotations.media.Schema;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

@Schema(description = "Request used to grant an authority to a user")
public class GrantUserAuthorityRequest {

    @NotBlank
    @Size(max = 100)
    @Pattern(regexp = "^ROLE_[A-Z0-9_]+$", message = "Authority must start with ROLE_ and contain uppercase letters, digits, or underscores")
    @Schema(description = "Name of an existing authority definition", example = "ROLE_DISABLED_USER")
    private String authority;

    @Future
    @Schema(description = "Optional expiration timestamp; null means the assignment does not expire", example = "2027-01-01T00:00:00Z", nullable = true)
    private Instant expiresAt;

    public GrantUserAuthorityRequest() {
    }

    public String getAuthority() {
        return this.authority;
    }

    public void setAuthority(String authority) {
        this.authority = authority;
    }

    public Instant getExpiresAt() {
        return this.expiresAt;
    }

    public void setExpiresAt(Instant expiresAt) {
        this.expiresAt = expiresAt;
    }
}
