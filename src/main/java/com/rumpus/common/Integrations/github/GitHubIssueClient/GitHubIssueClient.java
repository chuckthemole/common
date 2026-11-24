package com.rumpus.common.Integrations.github.GitHubIssueClient;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.Objects;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import com.rumpus.common.Integrations.AbstractIntegration;
import com.rumpus.common.BugReport.BugReport;
import com.rumpus.common.BugReport.DTO.BugReportResponse;
import com.rumpus.common.Integrations.github.GitHubIntegrationException;
import com.rumpus.common.Integrations.github.DTO.GitHubIssueRequest;
import com.rumpus.common.Integrations.github.DTO.GitHubIssueResponse;

public class GitHubIssueClient extends AbstractIntegration
        implements
        IGitHubIssueClient {

    private static final Logger logger = LoggerFactory.getLogger(GitHubIssueClient.class);

    private static final int CREATED_STATUS = 201;

    private static final String ACCEPT_HEADER = "application/vnd.github+json";

    private static final String CONTENT_TYPE = "application/json";

    /**
     * Jackson object mapper used to serialize GitHub issue requests and deserialize
     * GitHub API responses.
     */
    private final ObjectMapper objectMapper;

    /**
     * Base URL for the GitHub REST API. Defaults to https://api.github.com.
     */
    private final String baseUrl;

    /**
     * GitHub organization or user that owns the target repository.
     */
    private final String owner;

    /**
     * Name of the GitHub repository where issues will be created.
     */
    private final String repository;

    /**
     * GitHub authentication token used to authorize API requests. Must be kept
     * secret and excluded from application logs.
     */
    private final String token;

    /**
     * GitHub REST API version included in the X-GitHub-Api-Version header.
     */
    private final String apiVersion;

    public GitHubIssueClient(
            ObjectMapper objectMapper,
            String baseUrl,
            String owner,
            String repository,
            String token,
            String apiVersion) {
        this.objectMapper = Objects.requireNonNull(
                objectMapper,
                "ObjectMapper cannot be null");

        this.baseUrl = requireConfig(baseUrl, "GitHub base URL");
        this.owner = requireConfig(owner, "GitHub repository owner");
        this.repository = requireConfig(repository, "GitHub repository");
        this.token = requireConfig(token, "GitHub access token");
        this.apiVersion = requireConfig(apiVersion, "GitHub API version");
    }

    /**
     * Creates an issue in the configured GitHub repository.
     *
     * Converts the supplied GitHub issue request to JSON, submits it through
     * AbstractIntegration, validates the HTTP response, and maps the GitHub
     * response into Rumpus's integration response DTO.
     *
     * @param request
     *                GitHub-compatible issue creation request
     * @return standardized Rumpus integration response
     * @throws GitHubIntegrationException
     *                                    if serialization, communication, or
     *                                    response processing fails
     */
    @Override
    public BugReportResponse createIssue(
            GitHubIssueRequest request,
            BugReport bugReport) {

        Objects.requireNonNull(
                request,
                "GitHub issue request cannot be null");

        String url = buildIssueUrl();

        logger.info(
                "Creating GitHub issue. repository={}/{}",
                owner,
                repository);

        try {
            // Serialize the GitHub issue request.
            String requestBody = objectMapper.writeValueAsString(request);

            // Prepare GitHub API authentication and content headers.
            Map<String, String> headers = Map.of(
                    "Authorization", "Bearer " + token,
                    "Accept", ACCEPT_HEADER,
                    "Content-Type", CONTENT_TYPE,
                    "X-GitHub-Api-Version", apiVersion);

            // Log metadata only. Never log the token or issue contents.
            logRequest(
                    "POST",
                    url,
                    Map.of(
                            "Accept", ACCEPT_HEADER,
                            "Content-Type", CONTENT_TYPE,
                            "X-GitHub-Api-Version", apiVersion),
                    "[request body omitted]");

            // Execute the HTTP request through the shared integration layer.
            IntegrationHttpResponse httpResponse = postForResponse(url, headers, requestBody);

            int statusCode = httpResponse.statusCode();
            String responseBody = httpResponse.body();

            // GitHub returns HTTP 201 Created for successful issue creation.
            if (statusCode != CREATED_STATUS) {

                logger.error(
                        "GitHub issue creation failed. repository={}/{}, status={}",
                        owner,
                        repository,
                        statusCode);

                throw new GitHubIntegrationException(
                        "GitHub issue creation failed with HTTP status: "
                                + statusCode);
            }

            if (responseBody == null || responseBody.isBlank()) {

                logger.error(
                        "GitHub returned an empty response body. repository={}/{}",
                        owner,
                        repository);

                throw new GitHubIntegrationException(
                        "GitHub returned an empty issue response");
            }

            // Map the GitHub response into the common Rumpus DTO.
            GitHubIssueResponse githubResponse = objectMapper.readValue(
                    responseBody,
                    GitHubIssueResponse.class);

            if (githubResponse == null) {
                throw new GitHubIntegrationException(
                        "Unable to deserialize GitHub issue response");
            }

            BugReportResponse response = new BugReportResponse(bugReport, githubResponse);

            logger.info(
                    "GitHub issue created successfully. repository={}/{}",
                    owner,
                    repository);

            return response;

        } catch (JsonProcessingException ex) {

            logger.error(
                    "Failed to process GitHub issue JSON. repository={}/{}",
                    owner,
                    repository,
                    ex);

            throw new GitHubIntegrationException(
                    "Failed to process GitHub issue JSON",
                    ex);

        } catch (IOException ex) {

            logger.error(
                    "GitHub HTTP communication failed. repository={}/{}",
                    owner,
                    repository,
                    ex);

            throw new GitHubIntegrationException(
                    "Failed to communicate with GitHub",
                    ex);
        }
    }

    /**
     * Constructs the GitHub Create Issue API endpoint.
     */
    private String buildIssueUrl() {

        return baseUrl.replaceAll("/+$", "")
                + "/repos/"
                + encodePathSegment(owner)
                + "/"
                + encodePathSegment(repository)
                + "/issues";
    }

    /**
     * URL-encodes individual repository path segments.
     */
    private String encodePathSegment(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8)
                .replace("+", "%20");
    }

    /**
     * Validates required integration configuration.
     */
    private String requireConfig(String value, String propertyName) {

        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(
                    propertyName + " must be configured");
        }

        return value.trim();
    }

    @Override
    public String toString() {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'toString'");
    }
}
