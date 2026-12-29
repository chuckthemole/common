package com.rumpus.common.Config.Scheduled;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

@ConfigurationProperties(prefix = "properties.scheduled")
@Validated
public class ScheduledProperties {

    private boolean enabled = true;

    @NotBlank
    private String threadNamePrefix = "rumpus-scheduler-";

    @Min(1)
    private int poolSize = 5;

    @Min(0)
    private int shutdownWaitSeconds = 30;

    public boolean isEnabled() {
        return this.enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public String getThreadNamePrefix() {
        return this.threadNamePrefix;
    }

    public void setThreadNamePrefix(String threadNamePrefix) {
        this.threadNamePrefix = threadNamePrefix;
    }

    public int getPoolSize() {
        return this.poolSize;
    }

    public void setPoolSize(int poolSize) {
        this.poolSize = poolSize;
    }

    public int getShutdownWaitSeconds() {
        return this.shutdownWaitSeconds;
    }

    public void setShutdownWaitSeconds(int shutdownWaitSeconds) {
        this.shutdownWaitSeconds = shutdownWaitSeconds;
    }
}
