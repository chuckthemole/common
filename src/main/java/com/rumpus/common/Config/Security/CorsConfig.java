package com.rumpus.common.Config.Security;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import com.rumpus.common.Log.CommonLogging;
import com.rumpus.common.Log.ICommonLogger;
import com.rumpus.common.Log.ICommonLogger.LogLevel;
import com.rumpus.common.util.StringUtil;

/**
 * CorsConfig
 * -----------------------------------------------------------------------------
 *
 * Centralized Cross-Origin Resource Sharing configuration.
 *
 * Loads allowed origins, methods, headers, and credential settings from
 * CorsProperties, which are configured through application properties.
 *
 * Spring Security consumes the CorsConfigurationSource bean through
 * HttpSecurity.cors().
 */
@Configuration
@EnableConfigurationProperties({
        CorsProperties.class
})
public class CorsConfig {

    private static final ICommonLogger LOGGER = CommonLogging.createLogger(CorsConfig.class);

    /**
     * Provides the application's CORS configuration to Spring Security.
     *
     * @param corsProperties
     *                       Bound CORS configuration properties.
     * @return Configured CORS configuration source.
     */
    @Bean
    public CorsConfigurationSource corsConfigurationSource(
            CorsProperties corsProperties) {

        LOGGER.logAtLevel(
                LogLevel.DEBUG,
                "Initializing CORS configuration");

        CorsConfiguration configuration = new CorsConfiguration();

        configuration.setAllowedOrigins(corsProperties.getOrigins());
        configuration.setAllowedMethods(corsProperties.getMethods());
        configuration.setAllowedHeaders(corsProperties.getHeaders());
        configuration.setAllowCredentials(corsProperties.isCredentials());

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();

        source.registerCorsConfiguration("/**", configuration);

        LOGGER.logAtLevel(
                LogLevel.INFO,
                "CORS configuration initialized",
                "origins", StringUtil.buildStringFromArgs(corsProperties.getOrigins()),
                "methods", StringUtil.buildStringFromArgs(corsProperties.getMethods()),
                "headers", StringUtil.buildStringFromArgs(corsProperties.getHeaders()),
                "credentials", StringUtil.buildStringFromArgs(corsProperties.isCredentials()));

        return source;
    }
}
