
package com.rumpus.common.Integrations.github;

import java.util.Map;
import java.util.Objects;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.rumpus.common.BugReport.BugReport;
import com.rumpus.common.BugReport.DTO.BugReportResponse;
import com.rumpus.common.Integrations.github.DTO.GitHubIssueRequest;
import com.rumpus.common.Integrations.github.GitHubAssigneeResolver.IGitHubAssigneeResolver;
import com.rumpus.common.Integrations.github.GitHubIssueClient.IGitHubIssueClient;
import com.rumpus.common.Service.IssueTracker.IIssueTrackerService;
import com.rumpus.common.Service.IssueTracker.IssueTrackerProvider;

@Service
public class IssueTrackerService implements IIssueTrackerService {

    private static final Logger logger = LoggerFactory.getLogger(IssueTrackerService.class);

    private final BugReportIntegration bugReportIntegration;
    private final IGitHubIssueClient gitHubIssueClient;
    private final IGitHubAssigneeResolver assigneeResolver;

    public IssueTrackerService(
            BugReportIntegration bugReportIntegration,
            IGitHubIssueClient gitHubIssueClient,
            IGitHubAssigneeResolver assigneeResolver) {
        this.bugReportIntegration = Objects.requireNonNull(
                bugReportIntegration);

        this.gitHubIssueClient = Objects.requireNonNull(
                gitHubIssueClient);

        this.assigneeResolver = Objects.requireNonNull(
                assigneeResolver);
    }

    @Override
    public IssueTrackerProvider getProvider() {
        return IssueTrackerProvider.GITHUB;
    }

    /**
     * Converts and submits a Rumpus bug report to GitHub.
     *
     * @param bugReport
     *                  internal bug report
     * @return standardized integration response
     */
    @Override
    public BugReportResponse createIssue(
            BugReport bugReport) {
        Objects.requireNonNull(
                bugReport,
                "BugReport cannot be null");

        logger.info(
                "Creating GitHub issue. bugReportId={}",
                bugReport.getId());

        // Resolve Rumpus user IDs to GitHub usernames.
        Map<UUID, String> assigneeMappings = assigneeResolver.getMappings();

        // Convert the internal report into a GitHub API request.
        GitHubIssueRequest request = bugReportIntegration.toGitHubIssue(
                bugReport,
                assigneeMappings);

        // Submit the request through the GitHub HTTP client.
        BugReportResponse response = gitHubIssueClient.createIssue(request, bugReport);

        if (response == null) {
            throw new GitHubIntegrationException(
                    "GitHub returned an empty integration response");
        }

        logger.info(
                "GitHub issue created successfully. bugReportId={}",
                bugReport.getId());

        return response;
    }
}
