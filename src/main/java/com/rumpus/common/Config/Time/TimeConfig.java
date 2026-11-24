package com.rumpus.common.Config.Time;

import java.time.Clock;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Provides shared time related infrastructure.
 *
 * Application services should inject Clock when they need access to the current
 * time.
 */
@Configuration(proxyBeanMethods = false)
public class TimeConfig {

    /**
     * Provides the application wide system clock using UTC.
     *
     * Using an injectable Clock makes time-dependent application logic predictable
     * and easier to test.
     *
     * @return system clock configured for UTC
     */
    @Bean
    public Clock clock() {
        return Clock.systemUTC();
    }
}
