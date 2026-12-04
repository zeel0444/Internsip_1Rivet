package com.onerivet.repository;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.onerivet.model.entity.Inventory;

public interface InventoryRepository extends JpaRepository<Inventory, UUID> {
}