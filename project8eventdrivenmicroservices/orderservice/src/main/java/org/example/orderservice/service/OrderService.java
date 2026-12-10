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
public class OrderService {
    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final OrderMapper orderMapper;
    private final CatalogClientService catalogClientService;
    private final PaymentClientService paymentClientService;
    private final OrderEventProducer orderEventProducer;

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

    public OrderResponseDto getOrderById(Long orderId) {
        Order order = orderRepository.findById(orderId).orElseThrow(() -> new ResourceNotFoundException("Order not found"));
        return orderMapper.toDto(order);
    }

    public List<OrderResponseDto> getAllOrders() {
        return orderRepository.findAllWithItems().stream().map(orderMapper::toDto).collect(Collectors.toList());
    }

    @Transactional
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

