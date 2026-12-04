package com.onerivet.client;

import java.util.UUID;

import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import com.onerivet.model.dto.InventoryResponse;
import com.onerivet.model.dto.ProductResponse;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class ExternalServiceClient {

    private final RestClient.Builder restClientBuilder;

    public ProductResponse getProduct(UUID productId, String token) {
        return restClientBuilder.build()
                .get()
                .uri("http://localhost:8082/api/products/" + productId)
                .header("Authorization", "Bearer " + token)
                .retrieve()
                .body(ProductResponse.class);
    }

    public InventoryResponse getInventory(UUID productId, String token) {
        return restClientBuilder.build()
                .get()
                .uri("http://localhost:8083/api/inventory/" + productId)
                .header("Authorization", "Bearer " + token)
                .retrieve()
                .body(InventoryResponse.class);
    }
}