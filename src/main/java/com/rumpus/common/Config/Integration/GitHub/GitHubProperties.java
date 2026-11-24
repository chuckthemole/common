
package com.rumpus.common.Config.Integration.GitHub;

import java.time.Duration;
import java.util.HashMap;
import java.util.Map;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

/**
 * Configuration properties for the GitHub integration.
 *
 * Example configuration:
 *
 * rumpus: integrations: github: enabled: true base-url: https://api.github.com
 * owner: my-organization repository: my-repository token: ${GITHUB_TOKEN}
 */
@Validated
@ConfigurationProperties(prefix = "properties.integrations.github")
public class GitHubProperties {

    /**
     * Enables or disables the GitHub integration.
     */
    private boolean enabled = false;

    /**
     * GitHub API base URL.
     *
     * Defaults to the public GitHub API. Can be overridden for GitHub Enterprise.
     */
    @NotBlank
    private String baseUrl = "https://api.github.com";

    /**
     * GitHub organization or repository owner.
     */
    @NotBlank
    private String owner;

    /**
     * Target repository name.
     */
    @NotBlank
    private String repository;

    /**
     * GitHub personal access token or GitHub App installation token.
     *
     * Supply this through an environment variable or secret manager. Never hardcode
     * credentials in application configuration.
     */
    @NotBlank
    private String token;

    /**
     * GitHub REST API version.
     */
    @NotBlank
    private String apiVersion = "2022-11-28";

    /**
     * HTTP connection timeout.
     */
    @NotNull
    private Duration connectTimeout = Duration.ofSeconds(10);

    /**
     * HTTP response/read timeout.
     */
    @NotNull
    private Duration readTimeout = Duration.ofSeconds(15);

    /**
     * Maps internal Rumpus user UUIDs to GitHub usernames.
     *
     * Example: assignee-mappings: "550e8400-e29b-41d4-a716-446655440000":
     * "github-username"
     */
    @Valid
    private Map<String, String> assigneeMappings = new HashMap<>();

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public String getBaseUrl() {
        return baseUrl;
    }

    public void setBaseUrl(String baseUrl) {
        this.baseUrl = baseUrl;
    }

    public String getOwner() {
        return owner;
    }

    public void setOwner(String owner) {
        this.owner = owner;
    }

    public String getRepository() {
        return repository;
    }

    public void setRepository(String repository) {
        this.repository = repository;
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public String getApiVersion() {
        return apiVersion;
    }

    public void setApiVersion(String apiVersion) {
        this.apiVersion = apiVersion;
    }

    public Duration getConnectTimeout() {
        return connectTimeout;
    }

    public void setConnectTimeout(Duration connectTimeout) {
        this.connectTimeout = connectTimeout;
    }

    public Duration getReadTimeout() {
        return readTimeout;
    }

    public void setReadTimeout(Duration readTimeout) {
        this.readTimeout = readTimeout;
    }

    public Map<String, String> getAssigneeMappings() {
        return assigneeMappings;
    }

    public void setAssigneeMappings(Map<String, String> assigneeMappings) {
        this.assigneeMappings = assigneeMappings;
    }
}
