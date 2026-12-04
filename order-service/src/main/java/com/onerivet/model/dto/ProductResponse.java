package com.onerivet.model.dto;

import lombok.Data;
import java.math.BigDecimal;
import java.util.UUID;

@Data
public class ProductResponse {
    private UUID id;
    private String name;
    private BigDecimal price;
    private Integer stock;
    private String category;
}