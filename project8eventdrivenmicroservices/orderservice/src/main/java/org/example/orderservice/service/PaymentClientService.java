package org.example.orderservice.service;

import feign.FeignException;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import org.example.orderservice.exception.ServiceUnavailableException;
import org.example.orderservice.repository.PaymentClient;
import org.springframework.stereotype.Service;

@Service
/**
 * Wraps payment-service HTTP calls with retry, circuit-breaker, and fallback behavior.
 */
public class PaymentClientService {
    private final PaymentClient paymentClient;

    /**
     * Creates a payment client service.
     *
     * @param paymentClient OpenFeign payment client
     */
    public PaymentClientService(PaymentClient paymentClient) {
        this.paymentClient = paymentClient;
    }

    @Retry(name = "paymentService")
    @CircuitBreaker(name = "paymentService", fallbackMethod = "fallback")
    /**
     * Requests payment processing for an order.
     *
     * @param productId order identifier sent to the payment service
     * @return payment service response
     */
    public String makePayment(Long productId) {
        return paymentClient.makePayment(productId);
    }

    /**
     * Handles payment-service failures, preserving payment-declined HTTP responses.
     *
     * @param productId order identifier requested for payment
     * @param ex exception that triggered the fallback
     * @return never returns normally
     * @throws Exception rethrown payment-declined HTTP errors
     * @throws ServiceUnavailableException for unavailable payment-service failures
     */
    public String fallback(Long productId, Exception ex) throws Exception {
        if (ex instanceof FeignException fe && fe.status() == 402) {
            throw fe; // Payment declined
        }
        throw new ServiceUnavailableException("payment service unavailable, please try again");
    }
}
