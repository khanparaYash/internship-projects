package org.example.orderservice.config;


import feign.FeignException;
import io.github.resilience4j.common.retry.configuration.RetryConfigCustomizer;

import org.example.orderservice.exception.ServiceUnavailableException;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;


@Configuration
/**
 * Configures Resilience4j retry predicates for downstream service clients.
 */
public class RetryingConfig {
    @Bean
    /**
     * Configures catalog retries only for application service-unavailable failures.
     *
     * @return catalog retry customizer
     */
    public RetryConfigCustomizer catalogRetryCustomizer() {
        return RetryConfigCustomizer.of(
                "catalogService",
                builder -> builder.retryOnException(ex -> ex instanceof ServiceUnavailableException fe)
        );
    }

    @Bean
    /**
     * Configures payment retries only for application service-unavailable failures.
     *
     * @return payment retry customizer
     */
    public RetryConfigCustomizer paymentRetryCustomizer() {
        return RetryConfigCustomizer.of(
                "paymentService",
                builder -> builder.retryOnException(ex -> ex instanceof ServiceUnavailableException fe)
        );
    }
}
