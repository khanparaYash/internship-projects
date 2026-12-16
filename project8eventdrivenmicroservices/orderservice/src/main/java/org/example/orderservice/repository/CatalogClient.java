package org.example.orderservice.repository;

import org.example.orderservice.dto.ProductSummaryDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

//@FeignClient(name = "catalog-service",
//        url = "http://localhost:8001")
@FeignClient(name = "CATALOGSERVICE")
/**
 * OpenFeign client for catalog product and health endpoints.
 */
public interface CatalogClient {
    /**
     * Retrieves the catalog summary for a product.
     *
     * @param id product identifier
     * @return product summary
     */
    @GetMapping("/api/v1/api/products/{id}/summary")
    ProductSummaryDto getProduct(
            @PathVariable Long id);

    /**
     * Pings the catalog service.
     *
     * @return catalog-service ping response
     */
    @GetMapping("/api/v1/api/products/ping")
    String ping();

    /**
     * Requests a delayed catalog-service response.
     *
     * @param ms requested delay in milliseconds
     * @return delayed-response acknowledgement
     */
    @GetMapping("/api/v1/api/products/delay")
    String delay(@RequestParam int ms);

}
