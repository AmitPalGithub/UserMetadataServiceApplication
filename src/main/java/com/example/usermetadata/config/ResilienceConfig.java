package com.example.usermetadata.config;


import io.github.resilience4j.retry.RetryConfig;
import io.github.resilience4j.retry.RetryRegistry;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Conditional;
import org.springframework.context.annotation.Configuration;

import java.time.Duration;
import java.util.Random;

@Configuration
public class ResilienceConfig {

    private static final Random random = new Random();


    @Bean
    @ConditionalOnMissingBean
    public RetryRegistry retryRegistry() {
        RetryConfig retryConfig = RetryConfig.custom()
                .maxAttempts(3)
                .waitDuration(Duration.ofMillis(100))
                .intervalFunction(attempt -> {

                    long baseDelay = 100L * (1L << (attempt - 1));
                    long jitter = (long) (baseDelay * 0.2 * random.nextDouble());
                    return baseDelay + jitter;
                })
                .retryOnException(throwable -> {
                    return throwable instanceof org.springframework.dao.DataAccessException ||
                            throwable instanceof java.sql.SQLException ||
                            throwable instanceof jakarta.persistence.PersistenceException;
                })
                .build();
        return RetryRegistry.of(retryConfig);
    }
}
