package com.rumpus.common.Integrations.github.GitHubAssigneeResolver;

import java.util.Map;
import java.util.UUID;

public interface IGitHubAssigneeResolver {

    Map<UUID, String> getMappings();
}
