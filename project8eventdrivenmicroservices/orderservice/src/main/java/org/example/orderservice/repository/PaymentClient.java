package org.example.orderservice.repository;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient("PAYMENTSERVICE")
/**
 * OpenFeign client for payment-service payment requests.
 */
public interface PaymentClient {
    /**
     * Sends an order payment request.
     *
     * @param orderId identifier of the order to pay
     * @return payment service response
     */
    @PostMapping("/api/v1/payment")
    String makePayment(@RequestBody Long orderId);
}
