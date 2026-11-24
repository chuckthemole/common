package com.rumpus.common.Service.IssueTracker;

import org.springframework.stereotype.Service;

import com.rumpus.common.BugReport.BugReport;
import com.rumpus.common.BugReport.DTO.BugReportResponse;

@Service
public interface IIssueTrackerService {

    IssueTrackerProvider getProvider();

    BugReportResponse createIssue(
            BugReport bugReport);

}
