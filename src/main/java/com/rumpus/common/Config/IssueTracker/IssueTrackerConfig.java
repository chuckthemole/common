package com.rumpus.common.Config.IssueTracker;

import java.time.Clock;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.rumpus.common.Service.IssueTracker.BugReportService;
import com.rumpus.common.Service.IssueTracker.IIssueTrackerService;

@Configuration
public class IssueTrackerConfig {

    @Bean
    BugReportService bugReportService(
            IIssueTrackerService issueTrackerService,
            Clock clock) {
        return new BugReportService(issueTrackerService, clock);
    }

}
