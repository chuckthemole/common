
package com.rumpus.common.Config.Logging;

import java.util.Objects;

import javax.sql.DataSource;

import org.slf4j.LoggerFactory;
import org.slf4j.ILoggerFactory;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.beans.factory.DisposableBean;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.LoggerContext;

import com.rumpus.common.Config.Database.DatabaseConfig;
import com.rumpus.common.Log.Execution.ExecutionLogAppender;
import com.rumpus.common.Log.Execution.Dao.IExecutionLogDao;
import com.rumpus.common.Log.Execution.Dao.jdbc.ExecutionLogDao;
import com.rumpus.common.Log.Execution.Publisher.ExecutionLogPublisher;
import com.rumpus.common.Log.Execution.Publisher.ExecutionLogStore;
import com.rumpus.common.Log.Execution.Publisher.IExecutionLogPublisher;
import com.rumpus.common.Log.Execution.Publisher.IExecutionLogStore;
import com.rumpus.common.Log.Execution.Service.ExecutionLogService;
import com.rumpus.common.Log.Execution.Service.IExecutionLogService;

@Configuration
@EnableConfigurationProperties({
        ExecutionLoggingProperties.class,
        LoggingTableProperties.class
})
@Import({
        DatabaseConfig.class
})
public class ExecutionLoggingConfig {

    // =========================================================================
    // DAO
    // =========================================================================

    @Bean
    public IExecutionLogDao executionLogDao(
            DataSource dataSource,
            LoggingTableProperties loggingTableProperties) {

        return new ExecutionLogDao(
                dataSource,
                loggingTableProperties.getExecutionLogTable());
    }

    // =========================================================================
    // Service
    // =========================================================================

    @Bean
    public IExecutionLogService executionLogService(
            IExecutionLogDao executionLogDao) {

        return new ExecutionLogService(executionLogDao);
    }

    // =========================================================================
    // Store
    // =========================================================================

    @Bean
    public IExecutionLogStore executionLogStore(
            IExecutionLogDao executionLogDao) {

        return new ExecutionLogStore(executionLogDao);
    }

    // =========================================================================
    // Publisher
    // =========================================================================

    @Bean
    public IExecutionLogPublisher executionLogPublisher(
            ExecutionLoggingProperties properties,
            IExecutionLogStore executionLogStore,
            ApplicationEventPublisher applicationEventPublisher) {

        return new ExecutionLogPublisher(
                executionLogStore,
                applicationEventPublisher,
                properties.getQueueCapacity());
    }

    // =========================================================================
    // Logback Appender Registration
    // =========================================================================

    /**
     * Registers the execution log appender with the Logback root logger.
     *
     * The publisher is supplied as a bean method argument rather than a
     * configuration-class constructor dependency. This avoids a circular
     * dependency during configuration initialization.
     */
    @Bean
    public ExecutionLogAppenderRegistration executionLogAppenderRegistration(
            IExecutionLogPublisher publisher) {

        return new ExecutionLogAppenderRegistration(publisher);
    }

    // =========================================================================
    // Appender Lifecycle
    // =========================================================================

    public static final class ExecutionLogAppenderRegistration
            implements InitializingBean, DisposableBean {

        private static final String APPENDER_NAME = "EXECUTION_LOG_APPENDER";

        private final IExecutionLogPublisher publisher;

        private LoggerContext loggerContext;
        private Logger rootLogger;
        private ExecutionLogAppender appender;

        public ExecutionLogAppenderRegistration(
                IExecutionLogPublisher publisher) {

            this.publisher = Objects.requireNonNull(
                    publisher,
                    "Execution log publisher cannot be null.");
        }

        /**
         * Initializes and attaches the appender after Spring has created
         * the publisher and its dependencies.
         */
        @Override
        public void afterPropertiesSet() {

            ILoggerFactory loggerFactory = LoggerFactory.getILoggerFactory();

            if (!(loggerFactory instanceof LoggerContext context)) {
                throw new IllegalStateException(
                        "Execution logging requires the Logback logging implementation.");
            }

            this.loggerContext = context;

            this.rootLogger = context.getLogger(
                    Logger.ROOT_LOGGER_NAME);

            this.appender = new ExecutionLogAppender();

            this.appender.setContext(context);
            this.appender.setName(APPENDER_NAME);
            this.appender.setPublisher(this.publisher);

            this.appender.start();

            if (!this.appender.isStarted()) {
                throw new IllegalStateException(
                        "Failed to start execution log appender.");
            }

            this.rootLogger.addAppender(this.appender);
        }

        /**
         * Detaches and stops the appender during application shutdown.
         */
        @Override
        public void destroy() {

            if (this.rootLogger != null && this.appender != null) {

                this.rootLogger.detachAppender(this.appender);

                this.appender.stop();
            }
        }
    }
}
