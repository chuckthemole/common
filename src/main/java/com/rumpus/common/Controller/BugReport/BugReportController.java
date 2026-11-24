package com.rumpus.common.Controller.BugReport;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.rumpus.common.BugReport.DTO.BugReportResponse;
import com.rumpus.common.BugReport.Requests.BugReportRequest;
import com.rumpus.common.Service.IssueTracker.BugReportService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/bug-reports")
public class BugReportController {

    private final BugReportService bugReportService;

    public BugReportController(BugReportService bugReportService) {
        this.bugReportService = bugReportService;
    }

    @PostMapping
    public ResponseEntity<BugReportResponse> submit(
            @Valid
            @RequestBody
            BugReportRequest request) {

        BugReportResponse response = bugReportService.submitBugReport(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }
}
