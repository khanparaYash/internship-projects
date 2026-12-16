package org.example.orderservice.controller;

import com.example.api.OrdersApi;
import com.example.dto.OrderRequestDto;
import com.example.dto.OrderResponseDto;
import com.example.dto.UpdateOrderStatusRequestDto;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

import org.example.orderservice.mapper.OrderMapper;
import org.example.orderservice.service.OrderService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;


import java.util.List;

@RestController
/**
 * REST controller that delegates order operations to the order application service.
 */
public class OrderController implements OrdersApi {

    private final OrderService orderService;
    private final OrderMapper orderMapper;

    /**
     * Creates an order controller with its required application dependencies.
     *
     * @param orderService service used to execute order operations
     * @param orderMapper mapper used to convert order status values
     */
    public OrderController(OrderService orderService, OrderMapper orderMapper) {
        this.orderService = orderService;
        this.orderMapper = orderMapper;
    }

   @Override
    /**
     * Creates a new order and returns it with HTTP status 201.
     *
     * @param request order details supplied by the caller
     * @return the newly created order
     */
    public ResponseEntity<OrderResponseDto> createOrder(OrderRequestDto request) {
        return ResponseEntity.status(201).body(orderService.createOrder(request));
    }

   @Override
    /**
     * Retrieves an order by its identifier.
     *
     * @param orderId identifier of the order
     * @return the matching order
     */
    public ResponseEntity<OrderResponseDto> getOrderById(Long orderId) {
        return ResponseEntity.ok(orderService.getOrderById(orderId));
    }

    @Override
    /**
     * Retrieves all persisted orders and their items.
     *
     * @return all available orders
     */
    public ResponseEntity<List<OrderResponseDto>> getAllOrders() {
        return ResponseEntity.ok(orderService.getAllOrders());
    }

    @Override
    /**
     * Updates an order to the requested status.
     *
     * @param orderId identifier of the order
     * @param request status update request
     * @return the order with its updated status
     */
    public ResponseEntity<OrderResponseDto> updateStatus(Long orderId, UpdateOrderStatusRequestDto request) {
        return  ResponseEntity.ok(orderService.updateOrderStatus(orderId, orderMapper.mapDtoToEntity(request.getStatus()) ));
    }
    @Override
    /**
     * Processes payment for the identified order.
     *
     * @param orderId identifier of the order
     * @return a confirmation message
     */
    public ResponseEntity<String> payment( Long orderId) {
        orderService.processPayment(orderId);
        return ResponseEntity.ok( "Payment processed successfully for order " + orderId);
    }

    @Override
    /**
     * Cancels the identified order when its status permits cancellation.
     *
     * @param orderId identifier of the order
     * @return a confirmation message
     */
    public ResponseEntity<String> cancelOrder(@PathVariable Long orderId) {
        orderService.cancelOrder(orderId);
        return ResponseEntity.ok("Order cancelled successfully");
    }

}

