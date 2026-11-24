package com.rumpus.common.Integrations.github.DTO;

import java.util.List;

/**
 * Represents the payload expected by GitHub's Create Issue API.
 */
public class GitHubIssueRequest {

    private final String title;
    private final String body;
    private final List<String> labels;
    private final List<String> assignees;

    public GitHubIssueRequest(
            String title,
            String body,
            List<String> labels,
            List<String> assignees) {
        this.title = title;
        this.body = body;
        this.labels = List.copyOf(labels);
        this.assignees = List.copyOf(assignees);
    }

    public String getTitle() {
        return title;
    }

    public String getBody() {
        return body;
    }

    public List<String> getLabels() {
        return labels;
    }

    public List<String> getAssignees() {
        return assignees;
    }
}
