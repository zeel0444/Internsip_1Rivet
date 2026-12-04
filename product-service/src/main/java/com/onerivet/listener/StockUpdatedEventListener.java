package com.onerivet.listener;


import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.onerivet.event.StockUpdatedEvent;
import com.onerivet.repository.ProductRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Component
@RequiredArgsConstructor
@Slf4j
public class StockUpdatedEventListener {

    private final ProductRepository productRepository;

    @RabbitListener(queues = "product.stock-updated.queue")
    @Transactional
    public void handleStockUpdated(StockUpdatedEvent event) {
        log.info("Received StockUpdatedEvent: {}", event);

        productRepository.findById(event.getProductId()).ifPresentOrElse(product -> {
            product.setStock(event.getAvailableQuantity());
            productRepository.save(product);
            log.info("Updated stock for product {} to {}", event.getProductId(), event.getAvailableQuantity());
        }, () -> log.warn("Product not found: {}", event.getProductId()));
    }
}