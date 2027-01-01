package com.rumpus.common.Config.Scheduled;

import java.util.List;

import javax.sql.DataSource;

import org.springframework.beans.factory.ObjectProvider;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.scheduling.TaskScheduler;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.scheduling.concurrent.ThreadPoolTaskScheduler;

import com.rumpus.common.Config.Database.DatabaseConfig;
import com.rumpus.common.Log.CommonLogging;
import com.rumpus.common.Log.ICommonLogger;
import com.rumpus.common.Scheduled.ScheduledJobRegistry;
import com.rumpus.common.Scheduled.ScheduledJobScheduler;
import com.rumpus.common.Scheduled.Dao.IScheduledJobDao;
import com.rumpus.common.Scheduled.Dao.IScheduledJobExecutionDao;
import com.rumpus.common.Scheduled.Dao.jdbc.ScheduledJobDao;
import com.rumpus.common.Scheduled.Dao.jdbc.ScheduledJobExecutionDao;
import com.rumpus.common.Scheduled.JobHandler.IScheduledJobHandler;
import com.rumpus.common.Scheduled.ScheduledJobExecutor.IScheduledJobExecutionTracker;
import com.rumpus.common.Scheduled.ScheduledJobExecutor.IScheduledJobExecutor;
import com.rumpus.common.Scheduled.ScheduledJobExecutor.ScheduledJobExecutionTracker;
import com.rumpus.common.Scheduled.ScheduledJobExecutor.ScheduledJobExecutor;
import com.rumpus.common.Scheduled.Service.IScheduledJobExecutionService;
import com.rumpus.common.Scheduled.Service.IScheduledJobService;
import com.rumpus.common.Scheduled.Service.ScheduledJobExecutionService;
import com.rumpus.common.Scheduled.Service.ScheduledJobService;

@Configuration
@EnableConfigurationProperties({
        ScheduledTableProperties.class,
        ScheduledProperties.class,
        ExecutorProperties.class
})
@Import({
        DatabaseConfig.class,
        StringToStatusConverter.class
})
public class ScheduledConfig {

    private static final ICommonLogger LOGGER = CommonLogging.createLogger(ScheduledConfig.class);

    @Bean
    IScheduledJobDao scheduledJobDao(
            DataSource dataSource,
            ScheduledTableProperties scheduledTableProperties) {
        return new ScheduledJobDao(dataSource, scheduledTableProperties.getScheduledJobTable());
    }

    @Bean
    IScheduledJobService scheduledJobService(
            IScheduledJobDao scheduledJobDao,
            ScheduledJobScheduler scheduler) {
        return new ScheduledJobService(scheduledJobDao, scheduler);
    }

    @Bean
    IScheduledJobExecutionDao scheduledJobExecutionDao(
            DataSource dataSource,
            ScheduledTableProperties scheduledTableProperties) {
        return new ScheduledJobExecutionDao(dataSource,
                scheduledTableProperties.getScheduledJobExecutionTable());
    }

    @Bean
    IScheduledJobExecutionTracker scheduledJobExecutionTracker() {
        return new ScheduledJobExecutionTracker();
    }

    @Bean
    IScheduledJobExecutionService scheduledJobExecutionService(
            IScheduledJobExecutionDao scheduledJobExecutionDao,
            IScheduledJobDao scheduledJobDao,
            IScheduledJobExecutor executor,
            IScheduledJobExecutionTracker tracker) {
        return new ScheduledJobExecutionService(
                scheduledJobExecutionDao,
                scheduledJobDao,
                executor,
                tracker);
    }

    @Bean
    ScheduledJobRegistry scheduledJobRegistry(
            List<IScheduledJobHandler> registeredHandlers) {
        return new ScheduledJobRegistry(registeredHandlers);
    }

    @Bean
    IScheduledJobExecutor scheduledJobExecutor(
            ThreadPoolTaskExecutor executor,
            ObjectProvider<ScheduledJobRegistry> registryProvider,
            IScheduledJobExecutionTracker tracker) {
        return new ScheduledJobExecutor(
                executor,
                registryProvider,
                tracker);
    }

    @Bean
    TaskScheduler taskScheduler(ScheduledProperties properties) {
        LOGGER.infoLevel("Configuring scheduled job TaskScheduler");

        ThreadPoolTaskScheduler scheduler = new ThreadPoolTaskScheduler();

        scheduler.setPoolSize(properties.getPoolSize());
        scheduler.setThreadNamePrefix(properties.getThreadNamePrefix());

        // Wait for currently executing jobs during application shutdown.
        scheduler.setWaitForTasksToCompleteOnShutdown(true);
        scheduler.setAwaitTerminationSeconds(properties.getShutdownWaitSeconds());

        // Remove cancelled tasks from the scheduler queue.
        scheduler.setRemoveOnCancelPolicy(true);

        // Prevent scheduler execution errors from terminating future scheduling.
        scheduler.setErrorHandler(
                throwable -> LOGGER.errorLevel("Unhandled scheduled task error: {}",
                        throwable.toString()));

        return scheduler;
    }

    @Bean
    public ThreadPoolTaskExecutor scheduledJobExecutorPool(ExecutorProperties properties) {

        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();

        executor.setCorePoolSize(properties.getCorePoolSize());
        executor.setMaxPoolSize(properties.getMaxPoolSize());
        executor.setQueueCapacity(properties.getQueueCapacity());
        executor.setThreadNamePrefix(properties.getThreadNamePrefix());
        executor.setWaitForTasksToCompleteOnShutdown(true);
        executor.setAwaitTerminationSeconds(properties.getAwaitTerminationSeconds());

        executor.initialize();

        return executor;
    }
}
