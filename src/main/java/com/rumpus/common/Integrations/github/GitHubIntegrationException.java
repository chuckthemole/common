package com.rumpus.common.Integrations.github;

public class GitHubIntegrationException extends RuntimeException {

    public GitHubIntegrationException(String message) {
        super(message);
    }

    public GitHubIntegrationException(
            String message,
            Throwable cause) {
        super(message, cause);
    }
}
