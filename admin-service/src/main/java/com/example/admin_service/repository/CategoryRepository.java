package com.example.admin_service.repository;

import com.example.admin_service.entity.Category;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CategoryRepository extends JpaRepository<Category, Integer> {
    boolean existsByNameIgnoreCase(String name);
    List<Category> findAllByOrderByCreatedAtDesc();
}
