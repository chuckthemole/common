package com.rumpus.common.BugReport;

import java.time.Instant;
import java.util.UUID;

/**
 * Represents a bug report
 *
 * <p>
 * This is the canonical internal representation of a bug report. It is
 * intentionally independent of external issue-tracking platforms such as
 * GitHub, Notion, Jira, or Linear.
 * </p>
 *
 * <p>
 * External integrations should translate this model into their respective issue
 * formats rather than modifying this class to accommodate provider-specific
 * fields.
 * </p>
 */
public class BugReport {

    /**
     * Unique identifier for this bug report.
     */
    private UUID id;

    /**
     * Short, descriptive title of the reported issue.
     */
    private String title;

    /**
     * Detailed description of the reported issue.
     */
    private String body;

    /**
     * Current lifecycle state of the bug report.
     */
    private BugReportState state;

    /**
     * Priority assigned to the bug report.
     */
    private BugReportPriority priority;

    /**
     * UUID of the Rumpus user assigned to address this report.
     *
     * <p>
     * Null indicates that the report has not been assigned.
     * </p>
     */
    private UUID assignedTo;

    /**
     * UUID of the Rumpus user who submitted the report.
     */
    private UUID reportedBy;

    /**
     * Category describing the type of issue.
     *
     * <p>
     * Examples include FRONTEND, BACKEND, UI, API, and OTHER.
     * </p>
     */
    private String category;

    /**
     * Environment in which the issue occurred.
     *
     * <p>
     * May include browser, operating system, application version, device
     * information, or other relevant diagnostic details.
     * </p>
     */
    private String environment;

    /**
     * Instructions for reproducing the reported issue.
     */
    private String stepsToReproduce;

    /**
     * Description of the behavior expected by the reporter.
     */
    private String expectedBehavior;

    /**
     * Description of the actual behavior observed by the reporter.
     */
    private String actualBehavior;

    /**
     * Timestamp indicating when the bug report was created.
     */
    private Instant createdAt;

    /**
     * Timestamp indicating when the bug report was last updated.
     */
    private Instant updatedAt;

    // -------------------------------------------------------------------------
    // Constructors
    // -------------------------------------------------------------------------

    /**
     * Default constructor.
     */
    public BugReport() {
    }

    /**
     * Constructs a bug report with its primary descriptive fields.
     *
     * <p>
     * Lifecycle state, priority, user assignments, and timestamps can be populated
     * separately.
     * </p>
     *
     * @param title
     *            short description of the issue
     * @param body
     *            detailed description of the issue
     */
    public BugReport(String title, String body) {
        this.title = title;
        this.body = body;
    }

    /**
     * Constructs a fully populated bug report.
     *
     * @param id
     *            unique identifier for the report
     * @param title
     *            short description of the issue
     * @param body
     *            detailed description of the issue
     * @param state
     *            current lifecycle state
     * @param priority
     *            assigned priority
     * @param assignedTo
     *            UUID of the assigned user, or null
     * @param reportedBy
     *            UUID of the reporting user
     * @param category
     *            issue category
     * @param environment
     *            environment where the issue occurred
     * @param stepsToReproduce
     *            reproduction instructions
     * @param expectedBehavior
     *            expected behavior
     * @param actualBehavior
     *            observed behavior
     * @param createdAt
     *            creation timestamp
     * @param updatedAt
     *            last update timestamp
     */
    public BugReport(
            UUID id,
            String title,
            String body,
            BugReportState state,
            BugReportPriority priority,
            UUID assignedTo,
            UUID reportedBy,
            String category,
            String environment,
            String stepsToReproduce,
            String expectedBehavior,
            String actualBehavior,
            Instant createdAt,
            Instant updatedAt) {

        this.id = id;
        this.title = title;
        this.body = body;
        this.state = state;
        this.priority = priority;
        this.assignedTo = assignedTo;
        this.reportedBy = reportedBy;
        this.category = category;
        this.environment = environment;
        this.stepsToReproduce = stepsToReproduce;
        this.expectedBehavior = expectedBehavior;
        this.actualBehavior = actualBehavior;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    // -------------------------------------------------------------------------
    // Getters and Setters
    // -------------------------------------------------------------------------

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getBody() {
        return body;
    }

    public void setBody(String body) {
        this.body = body;
    }

    public BugReportState getState() {
        return state;
    }

    public void setState(BugReportState state) {
        this.state = state;
    }

    public BugReportPriority getPriority() {
        return priority;
    }

    public void setPriority(BugReportPriority priority) {
        this.priority = priority;
    }

    public UUID getAssignedTo() {
        return assignedTo;
    }

    public void setAssignedTo(UUID assignedTo) {
        this.assignedTo = assignedTo;
    }

    public UUID getReportedBy() {
        return reportedBy;
    }

    public void setReportedBy(UUID reportedBy) {
        this.reportedBy = reportedBy;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getEnvironment() {
        return environment;
    }

    public void setEnvironment(String environment) {
        this.environment = environment;
    }

    public String getStepsToReproduce() {
        return stepsToReproduce;
    }

    public void setStepsToReproduce(String stepsToReproduce) {
        this.stepsToReproduce = stepsToReproduce;
    }

    public String getExpectedBehavior() {
        return expectedBehavior;
    }

    public void setExpectedBehavior(String expectedBehavior) {
        this.expectedBehavior = expectedBehavior;
    }

    public String getActualBehavior() {
        return actualBehavior;
    }

    public void setActualBehavior(String actualBehavior) {
        this.actualBehavior = actualBehavior;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Instant updatedAt) {
        this.updatedAt = updatedAt;
    }
}
