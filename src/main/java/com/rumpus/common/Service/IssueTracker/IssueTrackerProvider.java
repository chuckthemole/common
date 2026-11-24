package com.rumpus.common.Service.IssueTracker;

/**
 * Identifies the external issue tracking providers.
 *
 * <p>
 * This enum is used to identify which external service is responsible for
 * creating, managing, or synchronizing a bug report.
 * </p>
 *
 * <p>
 * Provider specific implementation details should remain within their
 * respective integration packages.
 * </p>
 *
 * <p>
 * When persisting these values, store the enum name as a string rather than its
 * ordinal to avoid persistence issues when new providers are added.
 * </p>
 */
public enum IssueTrackerProvider {

    /**
     * GitHub Issues.
     */
    GITHUB,

    /**
     * Notion databases and pages.
     */
    NOTION,

    /**
     * Atlassian Jira.
     */
    JIRA,

    /**
     * Linear issue tracking.
     */
    LINEAR,

    /**
     * GitLab Issues.
     */
    GITLAB,

    /**
     * Azure DevOps work items.
     */
    AZURE_DEVOPS,

    /**
     * YouTrack issue tracking.
     */
    YOUTRACK,

    /**
     * Redmine issue tracking.
     */
    REDMINE,

    /**
     * Trello boards and cards.
     */
    TRELLO,

    /**
     * A custom or internally developed issue-tracking integration.
     */
    CUSTOM
}
