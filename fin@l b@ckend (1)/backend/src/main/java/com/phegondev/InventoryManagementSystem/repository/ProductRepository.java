package com.phegondev.InventoryManagementSystem.repository;

import java.util.List; // 🚨 Import List

import org.springframework.data.jpa.repository.JpaRepository;

import com.phegondev.InventoryManagementSystem.entity.Product;

public interface ProductRepository extends JpaRepository<Product, Long> {

    List<Product> findByName(String name);
}