package com.rumpus.common.Integrations.github;

import com.rumpus.common.BugReport.BugReport;
import com.rumpus.common.BugReport.BugReportPriority;
import com.rumpus.common.Integrations.github.DTO.GitHubIssueRequest;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Translates Rumpus BugReport objects into GitHub Issue API requests.
 *
 * <p>
 * This class handles provider specific transformations, including state
 * mapping, priority labels, category labels, and Markdown formatting.
 * </p>
 *
 * <p>
 * It does not perform HTTP requests or manage GitHub authentication.
 * </p>
 */
public class BugReportIntegration {

    private static final String PRIORITY_PREFIX = "priority:";
    private static final String CATEGORY_PREFIX = "category:";

    /**
     * Converts a Rumpus BugReport into a GitHub issue request.
     *
     * @param bugReport
     *                         the internal bug report
     * @param assigneeMappings
     *                         mapping of Rumpus user UUIDs to GitHub usernames
     * @return GitHub-compatible issue request
     */
    public GitHubIssueRequest toGitHubIssue(
            BugReport bugReport,
            Map<UUID, String> assigneeMappings) {

        if (bugReport == null) {
            throw new IllegalArgumentException(
                    "BugReport cannot be null");
        }

        if (bugReport.getTitle() == null
                || bugReport.getTitle().isBlank()) {
            throw new IllegalArgumentException(
                    "BugReport title cannot be blank");
        }

        List<String> labels = buildLabels(bugReport);
        List<String> assignees = buildAssignees(
                bugReport.getAssignedTo(),
                assigneeMappings);

        return new GitHubIssueRequest(
                bugReport.getTitle(),
                buildBody(bugReport),
                labels,
                assignees);
    }

    /**
     * Converts priority and category into GitHub labels.
     *
     * @param bugReport
     *                  internal bug report
     * @return list of GitHub labels
     */
    private List<String> buildLabels(BugReport bugReport) {

        List<String> labels = new ArrayList<>();

        labels.add("bug");

        BugReportPriority priority = bugReport.getPriority();

        if (priority != null) {
            labels.add(PRIORITY_PREFIX
                    + priority.name().toLowerCase());
        }

        String category = bugReport.getCategory();

        if (category != null && !category.isBlank()) {
            labels.add(CATEGORY_PREFIX
                    + normalizeLabel(category));
        }

        return labels;
    }

    /**
     * Resolves an internal Rumpus user UUID to a GitHub username.
     *
     * @param assignedTo
     *                   internal user UUID
     * @param mappings
     *                   user-to-GitHub-account mappings
     * @return GitHub usernames accepted by the Issues API
     */
    private List<String> buildAssignees(
            UUID assignedTo,
            Map<UUID, String> mappings) {

        if (assignedTo == null) {
            return List.of();
        }

        if (mappings == null || mappings.isEmpty()) {
            return List.of();
        }

        String username = mappings.get(assignedTo);

        if (username == null || username.isBlank()) {
            return List.of();
        }

        return List.of(username);
    }

    /**
     * Builds the Markdown body for a GitHub issue.
     *
     * @param bugReport
     *                  internal bug report
     * @return formatted Markdown issue body
     */
    private String buildBody(BugReport bugReport) {

        StringBuilder body = new StringBuilder();

        appendSection(body, "Description", bugReport.getBody());

        appendSection(
                body,
                "Steps to Reproduce",
                bugReport.getStepsToReproduce());

        appendSection(
                body,
                "Expected Behavior",
                bugReport.getExpectedBehavior());

        appendSection(
                body,
                "Actual Behavior",
                bugReport.getActualBehavior());

        appendSection(
                body,
                "Environment",
                bugReport.getEnvironment());

        appendSection(
                body,
                "Category",
                bugReport.getCategory());

        if (bugReport.getReportedBy() != null) {
            appendSection(
                    body,
                    "Reported By",
                    bugReport.getReportedBy().toString());
        }

        appendSection(
                body,
                "Rumpus Bug Report ID",
                bugReport.getId() != null
                        ? bugReport.getId().toString()
                        : null);

        return body.toString().trim();
    }

    /**
     * Appends an optional Markdown section.
     *
     * Empty or null values are omitted.
     *
     * @param body
     *                Markdown builder
     * @param heading
     *                section heading
     * @param content
     *                section content
     */
    private void appendSection(
            StringBuilder body,
            String heading,
            String content) {

        if (content == null || content.isBlank()) {
            return;
        }

        if (!body.isEmpty()) {
            body.append("\n\n");
        }

        body.append("## ")
                .append(heading)
                .append("\n")
                .append(content.trim());
    }

    /**
     * Normalizes a category into a GitHub-friendly label.
     */
    private String normalizeLabel(String value) {

        return value.trim()
                .toLowerCase()
                .replaceAll("[^a-z0-9]+", "-")
                .replaceAll("^-|-$", "");
    }
}
