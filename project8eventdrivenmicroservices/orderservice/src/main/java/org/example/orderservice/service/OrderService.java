package org.example.orderservice.service;

import com.example.dto.OrderItemRequestDto;
import com.example.dto.OrderRequestDto;
import com.example.dto.OrderResponseDto;
import org.example.orderservice.aspect.Auditable;

import org.example.orderservice.dto.ProductSummaryDto;
import org.example.orderservice.entity.Order;
import org.example.orderservice.entity.OrderItem;
import org.example.orderservice.entity.OrderStatus;
import org.example.orderservice.event.OrderEventProducer;
import org.example.orderservice.exception.InsufficientStockException;
import org.example.orderservice.exception.InvalidOperationException;
import org.example.orderservice.exception.ResourceNotFoundException;
import org.example.orderservice.mapper.OrderMapper;
import org.example.orderservice.repository.OrderItemRepository;
import org.example.orderservice.repository.OrderRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
/**
 * Coordinates order persistence, catalog and payment integrations, and order events.
 */
public class OrderService {
    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final OrderMapper orderMapper;
    private final CatalogClientService catalogClientService;
    private final PaymentClientService paymentClientService;
    private final OrderEventProducer orderEventProducer;

    /**
     * Creates an order service with all required repositories and integrations.
     *
     * @param orderRepository repository for orders
     * @param orderItemRepository repository for order items
     * @param orderMapper mapper for order DTOs
     * @param catalogClientService catalog integration service
     * @param paymentClientService payment integration service
     * @param orderEventProducer Kafka order-event publisher
     */
    public OrderService(OrderRepository orderRepository, OrderItemRepository orderItemRepository, OrderMapper orderMapper, CatalogClientService catalogClientService, PaymentClientService paymentClientService, OrderEventProducer orderEventProducer) {
        this.orderRepository = orderRepository;
        this.orderItemRepository = orderItemRepository;
        this.orderMapper = orderMapper;
        this.catalogClientService = catalogClientService;
        this.paymentClientService = paymentClientService;
        this.orderEventProducer = orderEventProducer;
    }

    @Transactional
    @Auditable(action = "CREATE_ORDER")
    /**
     * Creates an order, verifies product quantities and prices, and publishes an order event.
     *
     * @param request order creation request
     * @return the created order as an API DTO
     * @throws InsufficientStockException if an item exceeds available catalog quantity
     * @throws ResourceNotFoundException if a referenced catalog product is not found
     */
    public OrderResponseDto createOrder(OrderRequestDto request) {
        Order newOrder = new Order();
        newOrder.setCustomerEmail(request.getCustomerEmail());
        int totalAmount = 0;
        Order order = orderRepository.save(newOrder);

        for (OrderItemRequestDto item : request.getItems()) {
            //send request to product service to check if the product is available and get the price
            ProductSummaryDto product = catalogClientService.getProduct(item.getProductId());

            if (item.getQuantity() > product.quantity()) {
                throw new InsufficientStockException("Insufficient quantity for product ID: " + item.getProductId());
            }

            OrderItem orderItem = new OrderItem();
            orderItem.setProductId(item.getProductId());
            orderItem.setQuantity(item.getQuantity());
            orderItem.setUnitPrice(product.price());
            orderItem.setLineTotal((long) (item.getQuantity() * product.price()));
            totalAmount += orderItem.getLineTotal();
            orderItem.setOrder(order);
            orderItemRepository.save(orderItem);
            order.getProducts().add(orderItem);
        }
        order.setTotalAmount(totalAmount);
        order=orderRepository.save(order);
        orderEventProducer.publishOrderEvent(order);

        return orderMapper.toDto(order);
    }

    /**
     * Finds an order by identifier.
     *
     * @param orderId identifier of the order
     * @return the matching order DTO
     * @throws ResourceNotFoundException if no order has the requested identifier
     */
    public OrderResponseDto getOrderById(Long orderId) {
        Order order = orderRepository.findById(orderId).orElseThrow(() -> new ResourceNotFoundException("Order not found"));
        return orderMapper.toDto(order);
    }

    /**
     * Retrieves all orders, including their order items.
     *
     * @return all persisted orders as DTOs
     */
    public List<OrderResponseDto> getAllOrders() {
        return orderRepository.findAllWithItems().stream().map(orderMapper::toDto).collect(Collectors.toList());
    }

    @Transactional
    /**
     * Applies a valid status transition to an order and publishes the resulting event.
     *
     * @param orderId identifier of the order
     * @param newStatus requested new status
     * @return the updated order DTO
     * @throws ResourceNotFoundException if the order does not exist
     * @throws InvalidOperationException if the status transition is not allowed
     */
    public OrderResponseDto updateOrderStatus(Long orderId, OrderStatus newStatus) {
        Order order = orderRepository.findById(orderId).orElseThrow(() -> new ResourceNotFoundException("Order not found"));

        if (!order.getStatus().canTransitionTo(newStatus)) {
            throw new InvalidOperationException("Invalid order status transition from " + order.getStatus() + " to " + newStatus);
        }
        order.setStatus(newStatus);

        order=orderRepository.save(order);
        orderEventProducer.publishOrderEvent(order);
        return orderMapper.toDto(order);
    }

    //isolation DEFAULT -  multiple transaction at same time
    //propagation REQUIRED - one transaction call another
    @Transactional
    /**
     * Processes payment for an order that is currently in CREATED status.
     *
     * @param orderId identifier of the order
     * @throws ResourceNotFoundException if the order does not exist
     * @throws InvalidOperationException if the order is not in CREATED status
     */
    public void processPayment(Long orderId) {
        Order order = orderRepository.findById(orderId).orElseThrow(() -> new ResourceNotFoundException("Order not found"));

        if (order.getStatus() != OrderStatus.CREATED) {
            throw new InvalidOperationException("Payment can only be processed for orders in CREATED status");
        }
        String response = paymentClientService.makePayment(orderId);
        if (response.equals("SUCCESS")) {
            order.setStatus(OrderStatus.PAID);
            orderRepository.save(order);

            orderEventProducer.publishOrderEvent(order);
        }

    }

    /**
     * Cancels an order in CREATED or PAID status and publishes the updated event.
     *
     * @param orderId identifier of the order
     * @throws ResourceNotFoundException if the order does not exist
     * @throws InvalidOperationException if the order cannot be cancelled
     */
    public void cancelOrder(Long orderId) {
        Order order = orderRepository.findById(orderId).orElseThrow(() -> new ResourceNotFoundException("Order not found"));

        if (order.getStatus() != OrderStatus.CREATED && order.getStatus() != OrderStatus.PAID) {
            throw new InvalidOperationException("Only orders in CREATED or PAID status can be cancelled");
        }

        order.setStatus(OrderStatus.CANCELLED);
        orderRepository.save(order);
        orderEventProducer.publishOrderEvent(order);
    }
}
