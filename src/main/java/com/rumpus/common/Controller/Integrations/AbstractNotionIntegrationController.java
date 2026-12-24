package com.rumpus.common.Controller.Integrations;

import com.rumpus.common.Integrations.notion.NotionIntegration;
import com.rumpus.common.Integrations.notion.NotionIntegrationEntry;
import com.rumpus.common.Integrations.notion.NotionIntegrationRegistry;
import com.rumpus.common.Log.CommonLogging;
import com.rumpus.common.Log.ICommonLogger;
import com.rumpus.common.util.StringUtil;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * Abstract controller for exposing Notion integration endpoints (CRUD) without
 * requiring databaseId or pageId in the URL.
 *
 * Provides detailed debug logging through LOGGER.infoLevel() calls for tracing
 * execution, parameter values, and API failures.
 */
public abstract class AbstractNotionIntegrationController {

    private static final ICommonLogger LOGGER = CommonLogging
            .createLogger(AbstractNotionIntegrationController.class);

    // ==============================
    // URL Constants
    // ==============================
    private static final String BASE_PATH = "/integrations/notion/{integrationKey}";
    private static final String DATABASE_PATH = BASE_PATH + "/database";
    private static final String PAGE_PATH = BASE_PATH + "/page";
    private static final String PAGES_PATH = BASE_PATH + "/pages";

    // ==============================
    // Fields
    // ==============================
    private final Map<String, NotionIntegration> notionMap;
    private final NotionIntegrationRegistry notionRegistry;

    // ==============================
    // Constructor
    // ==============================
    public AbstractNotionIntegrationController(
            Map<String, NotionIntegration> notionMap,
            NotionIntegrationRegistry notionRegistry) {
        this.notionMap = notionMap;
        this.notionRegistry = notionRegistry;
    }

    // ==============================
    // Debug Utilities
    // ==============================

    /**
     * Logs all entries currently registered in the NotionIntegrationRegistry.
     * Includes the name, Notion ID, and any other relevant details.
     */
    protected void debugNotionRegistry() {
        if (notionRegistry == null) {
            LOGGER.infoLevel(
                    "debugNotionRegistry() -> WARNING: notionRegistry is null (no entries to display).");
            return;
        }

        LOGGER.infoLevel(
                "debugNotionRegistry() -> Listing all entries in NotionIntegrationRegistry:");
        Map<String, NotionIntegrationEntry> entries = notionRegistry.getAll();
        if (entries == null || entries.isEmpty()) {
            LOGGER.infoLevel("debugNotionRegistry() -> Registry is empty.");
            return;
        }

        for (Map.Entry<String, NotionIntegrationEntry> entry : entries.entrySet()) {
            String name = entry.getKey();
            NotionIntegrationEntry notionEntry = entry.getValue();
            final String id = notionEntry != null ? notionEntry.getNotionId() : "null";
            LOGGER.infoLevel(" - Entry:", name, "Notion ID:", id, "Object:",
                    notionEntry != null ? notionEntry.toString() : "null");
        }
        LOGGER.infoLevel("debugNotionRegistry() -> Registry listing complete. Total entries:",
                String.valueOf(entries.size()));
    }

    /**
     * Logs all NotionIntegration instances currently loaded in the map. Includes
     * their integration key and a summary via toString().
     */
    protected void debugNotionMap() {
        if (notionMap == null) {
            LOGGER.infoLevel(
                    "debugNotionMap() -> WARNING: notionMap is null (no integrations loaded).");
            return;
        }

        LOGGER.infoLevel("debugNotionMap() -> Listing all NotionIntegration instances:");
        if (notionMap.isEmpty()) {
            LOGGER.infoLevel("debugNotionMap() -> No NotionIntegration instances found.");
            return;
        }

        for (Map.Entry<String, NotionIntegration> entry : notionMap.entrySet()) {
            String key = entry.getKey();
            NotionIntegration notion = entry.getValue();
            LOGGER.infoLevel(" - Integration key:", key,
                    "Object:", notion != null ? notion.toString() : "null");
        }
        LOGGER.infoLevel("debugNotionMap() -> Integration listing complete. Total integrations:",
                String.valueOf(notionMap.size()));
    }

    // ==============================
    // Users
    // ==============================

    /**
     * Retrieves and optionally filters the list of Notion users for a given
     * integration key.
     * <p>
     * Supports inclusion and exclusion of specific JSON fields, as well as
     * exclusion of user entries by their names (or other attributes, via the
     * {@code filterJson} utility).
     * </p>
     *
     * <h3>Example Request</h3>
     *
     * <pre>{@code
     * GET /integrations/notion/myKey/users?include=name,email&exclude=avatar_url&type&excludeNames=Alice,Bob
     * }</pre>
     *
     * <h3>Query Parameters</h3>
     * <ul>
     * <li><b>include</b> — Comma-separated list of fields to include in the
     * response (e.g. {@code name,email}).</li>
     * <li><b>exclude</b> — Comma-separated list of fields to exclude from the
     * response (e.g. {@code avatar_url}).</li>
     * <li><b>excludeNames</b> — Comma-separated list of user names (or other
     * matching values) to exclude from results.</li>
     * </ul>
     *
     * <h3>Behavior</h3>
     * <ul>
     * <li>If no filters are provided, returns the full Notion user list
     * unmodified.</li>
     * <li>Otherwise, the response JSON is filtered using
     * {@link StringUtil#filterJson}.</li>
     * <li>Errors in parsing or filtering fall back to the unmodified JSON
     * response.</li>
     * </ul>
     *
     * @param integrationKey
     *            the Notion integration key identifying the target workspace
     * @param include
     *            optional CSV string of fields to include
     * @param exclude
     *            optional CSV string of fields to exclude
     * @param excludeNames
     *            optional CSV string of names (or values) to exclude from the
     *            results
     * @return HTTP 200 OK with filtered JSON, or error status if the Notion API
     *         call fails
     */
    @GetMapping(BASE_PATH + "/users")
    public ResponseEntity<String> getUsers(
            @PathVariable
            String integrationKey,
            @RequestParam(required = false)
            String include,
            @RequestParam(required = false)
            String exclude,
            @RequestParam(required = false, name = "excludeNames")
            String excludeNames) {

        LOGGER.infoLevel("getUsers() -> called with integrationKey:", integrationKey,
                "include:", include, "exclude:", exclude, "excludeNames:", excludeNames);

        // Parse optional CSV parameters into lists
        List<String> includeFields = StringUtil.parseCsv(include);
        List<String> excludeFields = StringUtil.parseCsv(exclude);
        List<String> excludedNames = StringUtil.parseCsv(excludeNames);

        // Delegate API handling to a common request wrapper
        return handleRequest(integrationKey, notion -> {
            LOGGER.infoLevel("getUsers() -> Fetching users for integrationKey:", integrationKey);
            String response = notion.listUsers();
            LOGGER.infoLevel("getUsers() -> Successfully fetched users for integrationKey:",
                    integrationKey);
            LOGGER.infoLevel("getUsers() -> Got raw response length:",
                    String.valueOf(response.length()));

            // If no filters are specified, return the unmodified JSON from Notion
            if (includeFields.isEmpty() && excludeFields.isEmpty() && excludedNames.isEmpty()) {
                return response;
            }

            // Otherwise, apply filtering logic
            return StringUtil.filterJson(
                    response,
                    includeFields,
                    excludeFields,
                    Map.of("name", excludedNames));
        });
    }

    // ==============================
    // CRUD Endpoints
    // ==============================

    @GetMapping(DATABASE_PATH)
    public ResponseEntity<String> getDatabase(
            @PathVariable
            String integrationKey,
            @RequestParam
            String name) {

        LOGGER.infoLevel(
                "AbstractNotionIntegrationController::getDatabase() -> called with integrationKey:",
                integrationKey,
                "name:", name);

        return handleRequest(integrationKey, notion -> {
            LOGGER.infoLevel("getDatabase() -> Fetching databaseId from notionRegistry for name:",
                    name);
            String databaseId = getNotionIdSafely(name);
            LOGGER.infoLevel("getDatabase() -> Querying database with ID:", databaseId);
            String response = notion.queryDatabase(databaseId);
            LOGGER.infoLevel("getDatabase() -> Query successful for database:", name);
            return response;
        });
    }

    @PostMapping(PAGES_PATH)
    public ResponseEntity<String> createPage(
            @PathVariable
            String integrationKey,
            @RequestBody
            String jsonBody,
            @RequestParam
            String name) {

        LOGGER.infoLevel(
                "AbstractNotionIntegrationController::createPage() -> called with integrationKey:",
                integrationKey,
                "database name:", name);
        LOGGER.infoLevel("createPage() -> Payload length:",
                String.valueOf(jsonBody != null ? jsonBody.length() : 0));

        return handleRequest(integrationKey, notion -> {
            LOGGER.infoLevel("createPage() -> Fetching databaseId from notionRegistry for name:",
                    name);
            String databaseId = getNotionIdSafely(name);
            LOGGER.infoLevel("createPage() -> Creating page in databaseId:", databaseId);
            String response = notion.createPage(databaseId, jsonBody);
            LOGGER.infoLevel("createPage() -> Page creation successful for database:", name);
            return response;
        });
    }

    @PutMapping(PAGE_PATH)
    public ResponseEntity<String> updatePage(
            @PathVariable
            String integrationKey,
            @RequestParam
            String name,
            @RequestBody
            String jsonBody) {

        LOGGER.infoLevel(
                "AbstractNotionIntegrationController::updatePage() -> called with integrationKey:",
                integrationKey,
                "page name:", name);
        LOGGER.infoLevel("updatePage() -> Payload length:",
                String.valueOf(jsonBody != null ? jsonBody.length() : 0));

        return handleRequest(integrationKey, notion -> {
            LOGGER.infoLevel("updatePage() -> Fetching pageId from notionRegistry for name:", name);
            String pageId = getNotionIdSafely(name);
            LOGGER.infoLevel("updatePage() -> Updating pageId:", pageId);
            String response = notion.updatePage(pageId, jsonBody);
            LOGGER.infoLevel("updatePage() -> Update successful for page:", name);
            return response;
        });
    }

    @DeleteMapping(PAGE_PATH)
    public ResponseEntity<String> deletePage(
            @PathVariable
            String integrationKey,
            @RequestParam
            String name) {

        LOGGER.infoLevel(
                "AbstractNotionIntegrationController::deletePage() -> called with integrationKey:",
                integrationKey,
                "page name:", name);

        return handleRequest(integrationKey, notion -> {
            LOGGER.infoLevel("deletePage() -> Fetching pageId from notionRegistry for name:", name);
            String pageId = getNotionIdSafely(name);
            LOGGER.infoLevel("deletePage() -> Archiving (deleting) pageId:", pageId);
            String response = notion.deletePage(pageId);
            LOGGER.infoLevel("deletePage() -> Delete successful for page:", name);
            return response;
        });
    }

    // ==============================
    // Helpers
    // ==============================

    private String getNotionIdSafely(String name) {
        if (notionRegistry == null) {
            LOGGER.infoLevel("getNotionIdSafely() -> ERROR: notionRegistry is null");
            throw new IllegalStateException("Notion registry not initialized");
        }

        final NotionIntegrationEntry notionEntry = notionRegistry.get(name);
        if (notionEntry == null) {
            LOGGER.infoLevel("getNotionIdSafely() -> ERROR: No registry entry found for name:",
                    name);
            throw new IllegalArgumentException("No Notion registry entry for name: " + name);
        }

        String id = notionEntry.getNotionId();
        LOGGER.infoLevel("getNotionIdSafely() -> Found Notion ID for name:", name, "id:", id);
        return id;
    }

    protected NotionIntegration getNotionIntegration(String key) {
        LOGGER.infoLevel("getNotionIntegration() -> Fetching integration with key:", key);
        NotionIntegration notion = notionMap.get(key);
        if (notion == null) {
            LOGGER.infoLevel(
                    "getNotionIntegration() -> WARNING: No NotionIntegration found for key:", key);
        } else {
            LOGGER.infoLevel("getNotionIntegration() -> Found NotionIntegration for key:", key);
        }
        return notion;
    }

    private ResponseEntity<String> handleRequest(String integrationKey, NotionOperation operation) {
        LOGGER.infoLevel("handleRequest() -> Starting request for integrationKey:", integrationKey);

        NotionIntegration notion = notionMap.get(integrationKey);
        if (notion == null) {
            LOGGER.infoLevel("handleRequest() -> ERROR: No NotionIntegration found for key:",
                    integrationKey);
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("No Notion integration found for key: " + integrationKey);
        }

        try {
            LOGGER.infoLevel("handleRequest() -> Executing operation for key:", integrationKey);
            String result = operation.execute(notion);
            LOGGER.infoLevel("handleRequest() -> Operation successful for key:", integrationKey);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            LOGGER.infoLevel("handleRequest() -> ERROR during Notion API call for key:",
                    integrationKey,
                    "Exception type:", e.getClass().getSimpleName(),
                    "Message:", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error calling Notion API: " + e.getMessage());
        }
    }

    // ==============================
    // Functional Interface
    // ==============================
    @FunctionalInterface
    private interface NotionOperation {
        String execute(NotionIntegration notion) throws Exception;
    }
}
