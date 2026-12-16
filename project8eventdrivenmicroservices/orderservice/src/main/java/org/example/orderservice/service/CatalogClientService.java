package org.example.orderservice.service;

import feign.FeignException;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import org.example.orderservice.dto.ProductSummaryDto;
import org.example.orderservice.exception.ServiceUnavailableException;
import org.example.orderservice.repository.CatalogClient;
import org.springframework.stereotype.Service;
import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
/**
 * Wraps catalog-service HTTP calls with retry, circuit-breaker, and fallback behavior.
 */
public class CatalogClientService {
    private final CatalogClient catalogClient;

    /**
     * Creates a catalog client service.
     *
     * @param catalogClient OpenFeign catalog client
     */
    public CatalogClientService(CatalogClient catalogClient) {
        this.catalogClient = catalogClient;
    }

    @Retry(name = "catalogService")
    @CircuitBreaker(name = "catalogService", fallbackMethod = "fallback")
    /**
     * Retrieves a product summary from the catalog service.
     *
     * @param productId identifier of the product
     * @return the product summary
     */
    public ProductSummaryDto getProduct(Long productId) {
        log.info("Calling Catalog summary…");
        return catalogClient.getProduct(productId);
    }

    /**
     * Handles retry or circuit-breaker failures by preserving HTTP client errors or raising
     * a service-unavailable exception.
     *
     * @param productId identifier of the product requested
     * @param ex exception that triggered the fallback
     * @return never returns normally
     * @throws Exception rethrown client HTTP errors
     * @throws ServiceUnavailableException if the catalog service is unavailable
     */
    public ProductSummaryDto fallback(Long productId, Exception ex) throws Exception {
        if (ex instanceof FeignException.NotFound || ex instanceof FeignException.BadRequest) {
            throw ex;
        }
        throw new ServiceUnavailableException("Catalog service unavailable, please try again");
    }
}
