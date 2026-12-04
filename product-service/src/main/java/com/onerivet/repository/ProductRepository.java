package com.onerivet.repository;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.onerivet.model.entity.Product;

public interface ProductRepository extends JpaRepository<Product,UUID> {

}
