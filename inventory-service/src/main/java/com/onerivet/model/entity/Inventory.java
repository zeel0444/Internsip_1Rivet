package com.onerivet.model.entity;

import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Inventory {

	@Id
	private UUID product_id;
	
	@Builder.Default
	@Column(nullable = false)
	private Integer quantity =0;
	
	@Builder.Default
	private Integer reserved = 0;
	
	private String productName;
	private String category;
	
	
}
