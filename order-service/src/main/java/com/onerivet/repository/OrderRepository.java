package com.onerivet.repository;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.onerivet.model.entity.Order;

public interface OrderRepository extends JpaRepository<Order, UUID>{

}
