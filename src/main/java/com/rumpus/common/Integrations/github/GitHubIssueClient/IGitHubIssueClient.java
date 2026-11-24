package com.rumpus.common.Integrations.github.GitHubIssueClient;

import com.rumpus.common.BugReport.BugReport;
import com.rumpus.common.BugReport.DTO.BugReportResponse;
import com.rumpus.common.Integrations.github.DTO.GitHubIssueRequest;

public interface IGitHubIssueClient {

    BugReportResponse createIssue(
            GitHubIssueRequest request, BugReport bugReport);
}
