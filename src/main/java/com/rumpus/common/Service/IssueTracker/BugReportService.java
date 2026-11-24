package com.rumpus.common.Service.IssueTracker;

import java.time.Clock;
import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.rumpus.common.BugReport.BugReport;
import com.rumpus.common.BugReport.BugReportState;
import com.rumpus.common.BugReport.DTO.BugReportResponse;
import com.rumpus.common.BugReport.Requests.BugReportRequest;

@Service
public class BugReportService {

    private static final Logger logger = LoggerFactory.getLogger(BugReportService.class);

    private final IIssueTrackerService issueTrackerService;
    private final Clock clock;

    public BugReportService(
            IIssueTrackerService issueTrackerService,
            Clock clock) {
        this.issueTrackerService = Objects.requireNonNull(
                issueTrackerService,
                "IssueTrackerService cannot be null");

        this.clock = Objects.requireNonNull(
                clock,
                "Clock cannot be null");
    }

    /**
     * Creates and submits a bug report to the configured issue tracker.
     *
     * @param request
     *                incoming bug report request
     * @return integration response from the issue tracker
     */
    public BugReportResponse submitBugReport(
            BugReportRequest request) {
        Objects.requireNonNull(
                request,
                "Bug report request cannot be null");

        BugReport bugReport = this.toBugReport(request);

        IssueTrackerProvider provider = issueTrackerService.getProvider();

        logger.info(
                "Submitting bug report. id={}, provider={}, category={}, priority={}",
                bugReport.getId(),
                provider,
                bugReport.getCategory(),
                bugReport.getPriority());

        BugReportResponse response = issueTrackerService.createIssue(bugReport);

        if (response == null) {
            throw new IllegalStateException(
                    "Issue tracker returned a null integration response");
        }

        logger.info(
                "Bug report submission completed. id={}, provider={}",
                bugReport.getId(),
                provider);

        return response;
    }

    /**
     * Maps the incoming request to an internally managed BugReport.
     */
    private BugReport toBugReport(BugReportRequest request) {

        Instant now = Instant.now(clock);

        BugReport bugReport = new BugReport();

        // Request-controlled properties.
        bugReport.setTitle(request.getTitle());
        bugReport.setBody(request.getBody());
        bugReport.setPriority(request.getPriority());
        bugReport.setCategory(request.getCategory());
        bugReport.setEnvironment(request.getEnvironment());
        bugReport.setStepsToReproduce(request.getStepsToReproduce());
        bugReport.setExpectedBehavior(request.getExpectedBehavior());
        bugReport.setActualBehavior(request.getActualBehavior());

        // Backend-controlled properties.
        bugReport.setId(UUID.randomUUID());
        bugReport.setState(BugReportState.OPEN);
        bugReport.setCreatedAt(now);
        bugReport.setUpdatedAt(now);

        return bugReport;
    }
}
