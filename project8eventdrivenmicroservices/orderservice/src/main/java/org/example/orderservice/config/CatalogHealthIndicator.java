package org.example.orderservice.config;

import org.example.orderservice.repository.CatalogClient;
import org.jspecify.annotations.Nullable;
import org.springframework.boot.health.contributor.Health;
import org.springframework.boot.health.contributor.HealthIndicator;
import org.springframework.stereotype.Component;

@Component("catalog")
/**
 * Actuator health indicator that verifies catalog-service availability.
 */
public class CatalogHealthIndicator implements HealthIndicator {
    private final CatalogClient catalogClient;

    /**
     * Creates the catalog health indicator.
     *
     * @param catalogClient client used to ping the catalog service
     */
    public CatalogHealthIndicator(CatalogClient catalogClient) {
        this.catalogClient = catalogClient;
    }

    @Override
    /**
     * Checks catalog availability through a ping endpoint.
     *
     * @return an up or down health result with catalog-service details
     */
    public Health health() {
        try {
            catalogClient.ping();

            return Health.up()
                    .withDetail("catalog-service", "Available")
                    .build();

        } catch (Exception e) {
            return Health.down()
                    .withDetail("catalog-service", "Unavailable")
                    .build();
        }
    }
}
