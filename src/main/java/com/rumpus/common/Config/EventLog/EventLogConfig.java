package com.rumpus.common.Config.EventLog;

import javax.sql.DataSource;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.DependsOn;
import org.springframework.context.annotation.Import;

import com.rumpus.common.Config.Database.DatabaseConfig;
import com.rumpus.common.EventLog.Dao.EventLogDaoJdbc;
import com.rumpus.common.EventLog.Dao.IEventLogDao;
import com.rumpus.common.EventLog.Service.EventLogService;
import com.rumpus.common.EventLog.Service.IEventLogService;

@Configuration
@EnableConfigurationProperties({
        EventLogTableProperties.class,
})
@Import({
        DatabaseConfig.class
})
public class EventLogConfig {

    @Bean
    IEventLogDao eventLogDao(
            DataSource dataSource,
            EventLogTableProperties eventLogTableProperties) {
        return new EventLogDaoJdbc(dataSource, eventLogTableProperties.getEventLogTable());
    }

    @Bean
    @DependsOn("eventLogDao")
    IEventLogService eventLogService(IEventLogDao eventLogDao) {
        return new EventLogService(eventLogDao);
    }
}
