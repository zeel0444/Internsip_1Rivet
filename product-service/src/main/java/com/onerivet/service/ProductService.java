package com.onerivet.service;

import java.util.List;
import java.util.UUID;

import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;

import com.onerivet.config.RabbitMQConfig;
import com.onerivet.event.ProductCreatedEvent;
import com.onerivet.model.entity.Product;
import com.onerivet.repository.ProductRepository;

import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Service
public class ProductService {

	private final ProductRepository productRepo;
	private final RabbitTemplate rabbitTemplate;
	
	public Product createProduct(Product product) {
		if (product.getStock() == null) {
	        product.setStock(0);
	    }
		Product savedProduct = productRepo.save(product);
		
		

		ProductCreatedEvent event = ProductCreatedEvent.builder()
				.productId(product.getId())
				.category(product.getCategory())
				.price(product.getPrice())
				.name(product.getName())
				.stock(product.getStock()).build();
		
		rabbitTemplate.convertAndSend(RabbitMQConfig.PRODUCT_EXCHANGE,
									  RabbitMQConfig.PRODUCT_CREATED_ROUTINGKEY,
									  event);
		
		return savedProduct;
		
		
	}
	
	public Product getProductById(UUID id) {
        return productRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found with id: " + id));
    }
	
	public List<Product> getAllProducts() {
        return productRepo.findAll();
    }
	
	public Product updateProduct(UUID id, Product updatedProduct) {
        Product existing = getProductById(id);

        existing.setName(updatedProduct.getName());
        existing.setPrice(updatedProduct.getPrice());
        existing.setStock(updatedProduct.getStock());
        existing.setCategory(updatedProduct.getCategory());
 

        return productRepo.save(existing);
    }

    public void deleteProduct(UUID id) {
        Product product = getProductById(id);
        productRepo.delete(product);
    }
	
}
