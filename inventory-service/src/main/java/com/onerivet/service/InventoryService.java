package com.onerivet.service;

import static com.onerivet.config.RabbitMQConfig.INVENTORY_EXCHANGE;
import static com.onerivet.config.RabbitMQConfig.STOCK_UPDATED_ROUTING_KEY;

import java.util.UUID;

import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.onerivet.event.StockUpdatedEvent;
import com.onerivet.model.entity.Inventory;
import com.onerivet.repository.InventoryRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class InventoryService {

    private final InventoryRepository inventoryRepository;
    private final RabbitTemplate rabbitTemplate;

    public Inventory getInventory(UUID productId) {
        return inventoryRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Inventory not found for product: " + productId));
    }

    @Transactional
    public Inventory addStock(UUID productId, int quantity) {
        Inventory inventory = getInventory(productId);

        inventory.setQuantity(inventory.getQuantity() + quantity);
        Inventory updated = inventoryRepository.save(inventory);

        // Publish event
        StockUpdatedEvent event = new StockUpdatedEvent(
                updated.getProduct_id(),
                updated.getQuantity()
        );

        rabbitTemplate.convertAndSend(INVENTORY_EXCHANGE, STOCK_UPDATED_ROUTING_KEY, event);

        return updated;
    }
}