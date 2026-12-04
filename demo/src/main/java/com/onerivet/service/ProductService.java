package com.onerivet.service;

import java.util.List;

import com.onerivet.entity.Product;
import com.onerivet.exception.ResourceNotFoundException;
import com.onerivet.repository.ProductRepository;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

@ApplicationScoped
public class ProductService {

    @Inject
    ProductRepository productRepository;

    public List<Product> getAll() {
        return productRepository.listAll();
    }

    public Product getById(Long id) {
        Product product = productRepository.findById(id);
        if (product == null) {
            throw new ResourceNotFoundException("Product not found with id: " + id);
        }
        return product;
    }

    @Transactional
    public Product create(Product product) {
        productRepository.persist(product);
        return product;
    }

    @Transactional
    public Product update(Long id, Product product) {
        Product existing = getById(id);
        existing.name = product.name;
        existing.description = product.description;
        existing.price = product.price;
        return existing;
    }

    @Transactional
    public void delete(Long id) {
        Product existing = getById(id);
        productRepository.delete(existing);
    }
}
