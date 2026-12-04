package com.onerivet.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.onerivet.client.ExternalServiceClient;
import com.onerivet.config.RabbitMQConfig;
import com.onerivet.event.OrderCreatedEvent;
import com.onerivet.event.OrderItemEvent;
import com.onerivet.model.dto.CreateOrderRequest;
import com.onerivet.model.dto.InventoryResponse;
import com.onerivet.model.dto.ProductResponse;
import com.onerivet.model.entity.Order;
import com.onerivet.model.entity.OrderItem;
import com.onerivet.model.enums.OrderStatus;
import com.onerivet.repository.OrderRepository;
import com.onerivet.util.TokenUtil;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final RabbitTemplate rabbitTemplate;
    private final ExternalServiceClient externalServiceClient;

    @Transactional
    public Order createOrder(UUID customerId, CreateOrderRequest request) {

        String token = TokenUtil.getCurrentToken();

        Order order = Order.builder()
                .customerId(customerId)
                .status(OrderStatus.PENDING)
                .createdAt(LocalDateTime.now())
                .totalAmount(BigDecimal.ZERO)
                .items(new ArrayList<>())
                .build();

        BigDecimal total = BigDecimal.ZERO;

        for (var itemReq : request.getItems()) {

            // 1. Get product details
            ProductResponse product = externalServiceClient.getProduct(itemReq.getProductId(), token);

            // 2. Check stock from Inventory Service
            InventoryResponse inventory = externalServiceClient.getInventory(itemReq.getProductId(), token);

            if (inventory.getQuantity() < itemReq.getQuantity()) {
                throw new RuntimeException("Insufficient stock for product: " + product.getName() +
                        ". Available: " + inventory.getQuantity());
            }

            OrderItem item = OrderItem.builder()
                    .productId(product.getId())
                    .productName(product.getName())
                    .quantity(itemReq.getQuantity())
                    .price(product.getPrice())
                    .order(order)
                    .build();

            order.getItems().add(item);
            total = total.add(product.getPrice().multiply(BigDecimal.valueOf(itemReq.getQuantity())));
        }

        order.setTotalAmount(total);
        Order savedOrder = orderRepository.save(order);

        // Publish Event
        List<OrderItemEvent> eventItems = savedOrder.getItems().stream()
                .map(i -> OrderItemEvent.builder()
                        .productId(i.getProductId())
                        .quantity(i.getQuantity())
                        .build())
                .collect(Collectors.toList());

        OrderCreatedEvent event = OrderCreatedEvent.builder()
                .orderId(savedOrder.getId())
                .customerId(savedOrder.getCustomerId())
                .items(eventItems)
                .build();

        rabbitTemplate.convertAndSend(
                RabbitMQConfig.ORDER_EXCHANGE,
                RabbitMQConfig.ORDER_CREATED_ROUTING_KEY,
                event
        );

        return savedOrder;
    }

    public Order getOrderById(UUID orderId) {
        return orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found with id: " + orderId));
    }
}