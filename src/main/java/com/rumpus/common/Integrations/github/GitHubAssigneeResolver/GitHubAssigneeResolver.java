package com.rumpus.common.Integrations.github.GitHubAssigneeResolver;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class GitHubAssigneeResolver implements IGitHubAssigneeResolver {

    private final Map<UUID, String> assigneeMappings;

    private GitHubAssigneeResolver(Map<UUID, String> assigneeMappings) {
        this.assigneeMappings = assigneeMappings;
    }

    public static GitHubAssigneeResolver createFromUUIDStringMap(
            Map<UUID, String> assigneeMappings) {
        return new GitHubAssigneeResolver(assigneeMappings);
    }

    public static GitHubAssigneeResolver createFromStringMap(
            Map<String, String> assigneeMappings) {

        if (assigneeMappings == null || assigneeMappings.isEmpty()) {
            return new GitHubAssigneeResolver(Map.of());
        }

        Map<UUID, String> uuidMappings = new HashMap<>();

        for (Map.Entry<String, String> entry : assigneeMappings.entrySet()) {

            String key = entry.getKey();
            String value = entry.getValue();

            if (key == null || key.isBlank()) {
                throw new IllegalArgumentException(
                        "GitHub assignee mapping contains a null or blank UUID key");
            }

            if (value == null || value.isBlank()) {
                throw new IllegalArgumentException(
                        "GitHub assignee mapping for UUID '" + key
                                + "' contains a null or blank GitHub username");
            }

            try {
                UUID userId = UUID.fromString(key.trim());

                uuidMappings.put(userId, value.trim());

            } catch (IllegalArgumentException ex) {
                throw new IllegalArgumentException(
                        "Invalid UUID in GitHub assignee mapping: " + key,
                        ex);
            }
        }

        return new GitHubAssigneeResolver(uuidMappings);
    }

    @Override
    public Map<UUID, String> getMappings() {
        return this.assigneeMappings;
    }
}
