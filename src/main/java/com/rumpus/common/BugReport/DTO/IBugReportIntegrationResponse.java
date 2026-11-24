
package com.rumpus.common.BugReport.DTO;

import com.rumpus.common.Service.IssueTracker.IssueTrackerProvider;

/**
 * Represents the common result of submitting a bug report
 * to an external issue tracking provider.
 *
 * <p>
 * Provider specific response DTOs should implement this interface
 * to expose a consistent set of integration results to Rumpus.
 * </p>
 */
public interface IBugReportIntegrationResponse {

    /**
     * Returns the issue-tracking provider.
     *
     * @return external issue-tracking provider
     */
    IssueTrackerProvider getProvider();

    /**
     * Returns the provider's unique identifier for the issue.
     *
     * @return external issue identifier
     */
    String getExternalId();

    /**
     * Returns the browser URL of the external issue.
     *
     * @return external issue URL
     */
    String getExternalUrl();

    /**
     * Returns the issue's current state according to the provider.
     *
     * @return external issue state
     */
    String getExternalState();

    /**
     * Indicates whether the external issue creation succeeded.
     *
     * @return true if successful; otherwise false
     */
    boolean isSuccessful();

    /**
     * Returns an error message if the integration operation failed.
     *
     * @return error message, or null if no error occurred
     */
    String getErrorMessage();
}
