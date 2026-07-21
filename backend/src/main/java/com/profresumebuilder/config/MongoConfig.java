package com.profresumebuilder.config;

import com.profresumebuilder.repository.InMemoryResumeRepository;
import com.profresumebuilder.repository.InMemoryUserRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

/**
 * Local development configuration.
 * The app can run without MongoDB by using the in-memory repository implementations.
 */
@Configuration
public class MongoConfig {

    @Bean
    @Primary
    public InMemoryUserRepository inMemoryUserRepository() {
        return new InMemoryUserRepository();
    }

    @Bean
    @Primary
    public InMemoryResumeRepository inMemoryResumeRepository() {
        return new InMemoryResumeRepository();
    }
}
