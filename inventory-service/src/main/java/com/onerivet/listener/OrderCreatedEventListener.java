package com.onerivet.listener;

import static com.onerivet.config.RabbitMQConfig.INVENTORY_EXCHANGE;
import static com.onerivet.config.RabbitMQConfig.STOCK_UPDATED_ROUTING_KEY;

import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.onerivet.event.OrderCreatedEvent;
import com.onerivet.event.OrderItemEvent;
import com.onerivet.event.StockUpdatedEvent;
import com.onerivet.model.entity.Inventory;
import com.onerivet.repository.InventoryRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Component
@RequiredArgsConstructor
@Slf4j
public class OrderCreatedEventListener {

    private final InventoryRepository inventoryRepository;
    private final RabbitTemplate rabbitTemplate;

    @RabbitListener(queues = "inventory.order-created.queue")
    @Transactional
    public void handleOrderCreated(OrderCreatedEvent event) {
        log.info("Received OrderCreatedEvent for orderId: {}", event.getOrderId());

        for (OrderItemEvent item : event.getItems()) {
            Inventory inventory = inventoryRepository.findById(item.getProductId())
                    .orElseThrow(() -> new RuntimeException("Inventory not found for product: " + item.getProductId()));

            if (inventory.getQuantity() < item.getQuantity()) {
                log.error("Not enough stock for product: {}. Available: {}, Requested: {}",
                        item.getProductId(), inventory.getQuantity(), item.getQuantity());
                // In real system we should publish OrderFailedEvent or compensate
                continue;
            }

            // Reduce stock
            inventory.setQuantity(inventory.getQuantity() - item.getQuantity());
            inventoryRepository.save(inventory);

            log.info("Reduced stock for product {} by {}. New quantity: {}",
                    item.getProductId(), item.getQuantity(), inventory.getQuantity());

            // Publish StockUpdatedEvent so Product Service can update local stock
            StockUpdatedEvent stockEvent = new StockUpdatedEvent(
                    inventory.getProduct_id(),
                    inventory.getQuantity()
            );

            rabbitTemplate.convertAndSend(INVENTORY_EXCHANGE, STOCK_UPDATED_ROUTING_KEY, stockEvent);
        }
    }
}