package com.rumpus.common.BugReport.Requests;

import java.util.UUID;

import com.rumpus.common.BugReport.BugReportPriority;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Represents an incoming bug report submission.
 *
 * <p>
 * This request is provider-agnostic. It represents the data submitted to Rumpus
 * regardless of which external issue tracker receives the resulting bug report.
 * </p>
 *
 * <p>
 * Server-managed properties such as IDs, state, timestamps, and reporter
 * identity should not be trusted from the client.
 * </p>
 */
public class BugReportRequest {

    /**
     * Short description of the reported issue.
     */
    @NotBlank(message = "Bug report title is required.")
    @Size(max = 255, message = "Title cannot exceed 255 characters.")
    private String title;

    /**
     * Detailed description of the reported issue.
     */
    @NotBlank(message = "Bug report description is required.")
    @Size(max = 10000, message = "Description cannot exceed 10000 characters.")
    private String body;

    /**
     * Requested priority of the reported issue.
     */
    private BugReportPriority priority;

    /**
     * Optional category describing the issue.
     */
    @Size(max = 100, message = "Category cannot exceed 100 characters.")
    private String category;

    /**
     * Environment in which the issue occurred.
     */
    @Size(max = 2000, message = "Environment cannot exceed 2000 characters.")
    private String environment;

    /**
     * Steps required to reproduce the issue.
     */
    @Size(max = 5000, message = "Steps cannot exceed 5000 characters.")
    private String stepsToReproduce;

    /**
     * Expected behavior.
     */
    @Size(max = 5000, message = "Expected behavior cannot exceed 5000 characters.")
    private String expectedBehavior;

    /**
     * Actual observed behavior.
     */
    @Size(max = 5000, message = "Actual behavior cannot exceed 5000 characters.")
    private String actualBehavior;

    /**
     * Optional requested assignee.
     *
     * <p>
     * The service must verify that the authenticated user has permission to assign
     * reports.
     * </p>
     */
    private UUID assignedTo;

    // -------------------------------------------------------------------------
    // Constructors
    // -------------------------------------------------------------------------

    public BugReportRequest() {
    }

    // -------------------------------------------------------------------------
    // Getters and Setters
    // -------------------------------------------------------------------------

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

    public BugReportPriority getPriority() {
        return priority;
    }

    public void setPriority(BugReportPriority priority) {
        this.priority = priority;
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

    public UUID getAssignedTo() {
        return assignedTo;
    }

    public void setAssignedTo(UUID assignedTo) {
        this.assignedTo = assignedTo;
    }
}
