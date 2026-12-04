package com.onerivet.listener;

import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.onerivet.event.ProductCreatedEvent;
import com.onerivet.model.entity.Inventory;
import com.onerivet.repository.InventoryRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Component
@RequiredArgsConstructor
@Slf4j
public class ProductCreatedEventListener {

    private final InventoryRepository inventoryRepository;

    @RabbitListener(queues = "inventory.product-created.queue")
    @Transactional
    public void handleProductCreated(ProductCreatedEvent event) {
        log.info("Received ProductCreatedEvent for productId: {}", event.getProductId());

        if (inventoryRepository.existsById(event.getProductId())) {
            log.warn("Inventory already exists for productId: {}", event.getProductId());
            return;
        }

        Inventory inventory = Inventory.builder()
                .product_id(event.getProductId())
                .quantity(event.getStock() != null ? event.getStock() : 0)
                .reserved(0)
                .productName(event.getName())
                .category(event.getCategory())
                .build();

        inventoryRepository.save(inventory);
        log.info("Inventory created for productId: {} with quantity: {}", 
                 event.getProductId(), inventory.getQuantity());
    }
}