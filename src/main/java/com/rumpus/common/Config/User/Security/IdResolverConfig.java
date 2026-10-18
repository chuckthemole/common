package com.rumpus.common.Config.User.Security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.rumpus.common.Security.User.AuthenticatedUserIdResolver;
import com.rumpus.common.Security.User.IAuthenticatedUserIdResolver;

@Configuration
public class IdResolverConfig {

    @Bean
    public IAuthenticatedUserIdResolver userIdResolver() {
        return new AuthenticatedUserIdResolver();
    }
}
