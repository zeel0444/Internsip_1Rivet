package com.onerivet.model.dto;

import java.util.UUID;

import lombok.Data;

@Data
public class InventoryResponse {
	private UUID productId;
    private Integer quantity;
    private Integer reserved;
}
