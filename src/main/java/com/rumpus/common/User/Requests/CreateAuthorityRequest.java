
package com.rumpus.common.User.Requests;

import io.swagger.v3.oas.annotations.media.Schema;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

@Schema(description = "Request used to create a new authority definition")
public class CreateAuthorityRequest {

    @NotBlank
    @Size(max = 100)
    @Pattern(regexp = "^ROLE_[A-Z0-9_]+$", message = "Authority must start with ROLE_ and contain uppercase letters, digits, or underscores")
    @Schema(description = "Unique authority name", example = "ROLE_DISABLED_USER")
    private String authority;

    public CreateAuthorityRequest() {
    }

    public String getAuthority() {
        return this.authority;
    }

    public void setAuthority(String authority) {
        this.authority = authority;
    }
}
