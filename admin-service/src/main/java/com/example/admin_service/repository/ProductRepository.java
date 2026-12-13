package com.example.admin_service.repository;

import com.example.admin_service.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ProductRepository extends JpaRepository<Product, Integer> {
    List<Product> findAllByOrderByCreatedAtDesc();
    List<Product> findByCategory_CategoryIdOrderByCreatedAtDesc(Integer categoryId);
    List<Product> findByIsActiveTrueOrderByCreatedAtDesc();
    boolean existsByCategory_CategoryId(Integer categoryId);
}
