
package com.rumpus.common.Config.Integration.GitHub;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.rumpus.common.Integrations.github.BugReportIntegration;
import com.rumpus.common.Integrations.github.IssueTrackerService;
import com.rumpus.common.Integrations.github.GitHubAssigneeResolver.GitHubAssigneeResolver;
import com.rumpus.common.Integrations.github.GitHubAssigneeResolver.IGitHubAssigneeResolver;
import com.rumpus.common.Integrations.github.GitHubIssueClient.GitHubIssueClient;
import com.rumpus.common.Integrations.github.GitHubIssueClient.IGitHubIssueClient;
import com.rumpus.common.Service.IssueTracker.IIssueTrackerService;

@Configuration(proxyBeanMethods = false)
@ConditionalOnProperty(prefix = "properties.integrations.github", name = "enabled", havingValue = "true")
@EnableConfigurationProperties(GitHubProperties.class)
public class GitHubConfig {

    /**
     * Registers the GitHub issue client only when the integration is explicitly
     * enabled.
     */
    @Bean
    public IGitHubIssueClient gitHubIssueClient(
            GitHubProperties properties,
            ObjectMapper objectMapper) {

        return new GitHubIssueClient(
                objectMapper,
                properties.getBaseUrl(),
                properties.getOwner(),
                properties.getRepository(),
                properties.getToken(),
                properties.getApiVersion());
    }

    @Bean
    BugReportIntegration bugReportIntegration() {
        return new BugReportIntegration();
    }

    @Bean
    IGitHubAssigneeResolver gitHubAssigneeResolver(GitHubProperties properties) {
        return GitHubAssigneeResolver.createFromStringMap(properties.getAssigneeMappings());
    }

    @Bean
    public IIssueTrackerService issueTrackerService(
            BugReportIntegration bugReportIntegration,
            IGitHubIssueClient gitHubIssueClient,
            IGitHubAssigneeResolver assigneeResolver) {
        return new IssueTrackerService(
                bugReportIntegration,
                gitHubIssueClient,
                assigneeResolver);
    }
}
