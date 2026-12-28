package com.rumpus.common.Config.Scheduled;

import javax.sql.DataSource;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.DependsOn;
import org.springframework.context.annotation.Import;

import com.rumpus.common.Config.Database.DatabaseConfig;
import com.rumpus.common.Scheduled.Dao.IScheduledJobDao;
import com.rumpus.common.Scheduled.Dao.IScheduledJobExecutionDao;
import com.rumpus.common.Scheduled.Dao.jdbc.ScheduledJobDao;
import com.rumpus.common.Scheduled.Dao.jdbc.ScheduledJobExecutionDao;
import com.rumpus.common.Scheduled.Service.IScheduledJobExecutionService;
import com.rumpus.common.Scheduled.Service.IScheduledJobService;
import com.rumpus.common.Scheduled.Service.ScheduledJobExecutionService;
import com.rumpus.common.Scheduled.Service.ScheduledJobService;

@Configuration
@EnableConfigurationProperties({
        ScheduledTableProperties.class,
})
@Import({
        DatabaseConfig.class
})
public class ScheduledConfig {
    @Bean
    IScheduledJobDao scheduledJobDao(
            DataSource dataSource,
            ScheduledTableProperties scheduledTableProperties) {
        return new ScheduledJobDao(dataSource, scheduledTableProperties.getScheduledJobTable());
    }

    @Bean
    @DependsOn("scheduledJobDao")
    IScheduledJobService scheduledJobService(IScheduledJobDao scheduledJobDao) {
        return new ScheduledJobService(scheduledJobDao);
    }

    @Bean
    IScheduledJobExecutionDao scheduledJobExecutionDao(
            DataSource dataSource,
            ScheduledTableProperties scheduledTableProperties) {
        return new ScheduledJobExecutionDao(dataSource,
                scheduledTableProperties.getScheduledJobExecutionTable());
    }

    @Bean
    @DependsOn("scheduledJobExecutionDao")
    IScheduledJobExecutionService scheduledJobExecutionService(
            IScheduledJobExecutionDao scheduledJobExecutionDao,
            IScheduledJobDao scheduledJobDao) {
        return new ScheduledJobExecutionService(scheduledJobExecutionDao, scheduledJobDao);
    }
}
