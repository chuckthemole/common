
package com.rumpus.common.Integrations.github.DTO;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.rumpus.common.BugReport.DTO.IBugReportIntegrationResponse;
import com.rumpus.common.Service.IssueTracker.IssueTrackerProvider;

/**
 * Represents an issue response returned by the GitHub REST API.
 *
 * <p>
 * This class serves two purposes:
 * </p>
 * <ul>
 * <li>Deserializes GitHub's issue response JSON.</li>
 * <li>Exposes the common issue tracker response contract
 * through {@link IBugReportIntegrationResponse}.</li>
 * </ul>
 *
 * <p>
 * This response represents a successfully created GitHub issue.
 * Failed API requests should be handled by the integration client
 * through exceptions or a separate failure response.
 * </p>
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class GitHubIssueResponse implements IBugReportIntegrationResponse {

    /**
     * GitHub's numeric issue identifier.
     */
    private Long id;

    /**
     * GitHub's human-readable issue number within the repository.
     */
    private Integer number;

    /**
     * API URL for the created issue.
     */
    private String url;

    /**
     * Browser URL for the created issue.
     */
    @JsonProperty("html_url")
    private String htmlUrl;

    /**
     * Issue title.
     */
    private String title;

    /**
     * Current GitHub issue state (e.g. open or closed).
     */
    private String state;

    public GitHubIssueResponse() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Integer getNumber() {
        return number;
    }

    public void setNumber(Integer number) {
        this.number = number;
    }

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }

    public String getHtmlUrl() {
        return htmlUrl;
    }

    public void setHtmlUrl(String htmlUrl) {
        this.htmlUrl = htmlUrl;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getState() {
        return state;
    }

    public void setState(String state) {
        this.state = state;
    }

    // -------------------------------------------------------------------------
    // BugReportIntegrationResponse implementation
    // -------------------------------------------------------------------------

    /**
     * {@inheritDoc}
     */
    @Override
    public IssueTrackerProvider getProvider() {
        return IssueTrackerProvider.GITHUB;
    }

    /**
     * Returns GitHub's numeric issue ID as a string.
     *
     * @return the external issue ID, or null if unavailable
     */
    @Override
    public String getExternalId() {
        return id != null ? id.toString() : null;
    }

    /**
     * Returns the browser-accessible URL for the GitHub issue.
     *
     * @return the issue's HTML URL
     */
    @Override
    public String getExternalUrl() {
        return htmlUrl;
    }

    /**
     * Returns the current state reported by GitHub.
     *
     * @return the GitHub issue state
     */
    @Override
    public String getExternalState() {
        return state;
    }

    /**
     * A deserialized GitHub issue response represents a successful
     * API operation.
     *
     * @return true
     */
    @Override
    public boolean isSuccessful() {
        return true;
    }

    /**
     * Successful GitHub issue responses do not contain an integration
     * error message.
     *
     * @return null
     */
    @Override
    public String getErrorMessage() {
        return null;
    }
}
