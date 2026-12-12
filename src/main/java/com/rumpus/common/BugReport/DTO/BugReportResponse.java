package com.rumpus.common.BugReport.DTO;

import java.time.Instant;
import java.util.UUID;

import com.rumpus.common.BugReport.BugReport;
import com.rumpus.common.BugReport.BugReportPriority;
import com.rumpus.common.BugReport.BugReportState;
import com.rumpus.common.Service.IssueTracker.IssueTrackerProvider;

/**
 * Represents the response returned after processing a bug report.
 *
 * <p>
 * This DTO provides a provider agnostic representation of a bug report and its
 * associated issue-tracking information.
 * </p>
 */
public class BugReportResponse {

    /**
     * Unique identifier of the internal bug report.
     */
    private UUID id;

    /**
     * Title of the bug report.
     */
    private String title;

    /**
     * Detailed description of the bug report.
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
     * UUID of the user assigned to the bug report.
     */
    private UUID assignedTo;

    /**
     * UUID of the user who submitted the bug report.
     */
    private UUID reportedBy;

    /**
     * Category of the reported issue.
     */
    private String category;

    /**
     * Environment in which the issue occurred.
     */
    private String environment;

    /**
     * Steps required to reproduce the issue.
     */
    private String stepsToReproduce;

    /**
     * Expected behavior of the application.
     */
    private String expectedBehavior;

    /**
     * Actual observed behavior.
     */
    private String actualBehavior;

    /**
     * Timestamp when the bug report was created.
     */
    private Instant createdAt;

    /**
     * Timestamp when the bug report was last updated.
     */
    private Instant updatedAt;

    /**
     * External issue-tracking provider associated with this report.
     */
    private IssueTrackerProvider provider;

    /**
     * Identifier assigned by the external issue tracker.
     *
     * <p>
     * For example, a GitHub issue number or Notion page ID.
     * </p>
     */
    private String externalId;

    /**
     * URL of the external issue.
     */
    private String externalUrl;

    /**
     * Current state reported by the external issue tracker.
     */
    private String externalState;

    /**
     * Indicates whether the external integration operation succeeded.
     */
    private boolean successful;

    /**
     * Optional error message if external issue creation failed.
     */
    private String errorMessage;

    // -------------------------------------------------------------------------
    // Constructors
    // -------------------------------------------------------------------------

    public BugReportResponse() {
    }

    /**
     * Creates a response from an internal bug report and its external issue
     * tracking integration result.
     *
     * @param bugReport
     *            internal Rumpus bug report
     * @param integrationResponse
     *            result returned by the issue tracker
     */
    public BugReportResponse(
            BugReport bugReport,
            IBugReportIntegrationResponse integrationResponse) {

        this.id = bugReport.getId();
        this.title = bugReport.getTitle();
        this.body = bugReport.getBody();
        this.state = bugReport.getState();
        this.priority = bugReport.getPriority();
        this.assignedTo = bugReport.getAssignedTo();
        this.reportedBy = bugReport.getReportedBy();
        this.category = bugReport.getCategory();
        this.environment = bugReport.getEnvironment();
        this.stepsToReproduce = bugReport.getStepsToReproduce();
        this.expectedBehavior = bugReport.getExpectedBehavior();
        this.actualBehavior = bugReport.getActualBehavior();
        this.createdAt = bugReport.getCreatedAt();
        this.updatedAt = bugReport.getUpdatedAt();

        if (integrationResponse != null) {
            this.provider = integrationResponse.getProvider();
            this.externalId = integrationResponse.getExternalId();
            this.externalUrl = integrationResponse.getExternalUrl();
            this.externalState = integrationResponse.getExternalState();
            this.successful = integrationResponse.isSuccessful();
            this.errorMessage = integrationResponse.getErrorMessage();
        }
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

    public IssueTrackerProvider getProvider() {
        return provider;
    }

    public void setProvider(IssueTrackerProvider provider) {
        this.provider = provider;
    }

    public String getExternalId() {
        return externalId;
    }

    public void setExternalId(String externalId) {
        this.externalId = externalId;
    }

    public String getExternalUrl() {
        return externalUrl;
    }

    public void setExternalUrl(String externalUrl) {
        this.externalUrl = externalUrl;
    }

    public String getExternalState() {
        return externalState;
    }

    public void setExternalState(String externalState) {
        this.externalState = externalState;
    }

    public boolean isSuccessful() {
        return successful;
    }

    public void setSuccessful(boolean successful) {
        this.successful = successful;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }
}
