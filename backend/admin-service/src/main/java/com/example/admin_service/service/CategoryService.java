package com.example.admin_service.service;

import com.example.admin_service.dto.CategoryRequest;
import com.example.admin_service.dto.CategoryResponse;
import com.example.admin_service.entity.Admin;
import com.example.admin_service.entity.Category;
import com.example.admin_service.exception.BadRequestException;
import com.example.admin_service.exception.ResourceNotFoundException;
import com.example.admin_service.repository.CategoryRepository;
import com.example.admin_service.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CategoryService {

    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;
    private final AuthService authService;

    @Transactional(readOnly = true)
    public List<CategoryResponse> getAllCategories() {
        return categoryRepository.findAllByOrderByCreatedAtDesc()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public CategoryResponse getCategoryById(Integer id) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found with id: " + id));
        return toResponse(category);
    }

    @Transactional
    public CategoryResponse createCategory(CategoryRequest request, String adminEmail) {
        String cleanName = request.getName().trim();
        if (categoryRepository.existsByNameIgnoreCase(cleanName)) {
            throw new BadRequestException("Category already exists with name: " + cleanName);
        }

        Admin admin = authService.getCurrentAdminByEmail(adminEmail);

        Category category = Category.builder()
                .name(cleanName)
                .imageUrl(blankToNull(request.getImageUrl()))
                .createdBy(admin)
                .build();

        Category saved = categoryRepository.save(category);
        return toResponse(saved);
    }

    @Transactional
    public CategoryResponse updateCategory(Integer id, CategoryRequest request) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found with id: " + id));

        String cleanName = request.getName().trim();
        if (!category.getName().equalsIgnoreCase(cleanName)
                && categoryRepository.existsByNameIgnoreCase(cleanName)) {
            throw new BadRequestException("Category already exists with name: " + cleanName);
        }

        category.setName(cleanName);
        category.setImageUrl(blankToNull(request.getImageUrl()));

        Category updated = categoryRepository.save(category);
        return toResponse(updated);
    }

    @Transactional
    public void deleteCategory(Integer id) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found with id: " + id));

        if (productRepository.existsByCategory_CategoryId(id)) {
            throw new BadRequestException("Cannot delete category because products are linked to it");
        }

        categoryRepository.delete(category);
    }

    private String blankToNull(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }

    private CategoryResponse toResponse(Category category) {
        Admin creator = category.getCreatedBy();
        return CategoryResponse.builder()
                .categoryId(category.getCategoryId())
                .name(category.getName())
                .imageUrl(category.getImageUrl())
                .createdByAdminId(creator != null ? creator.getAdminId() : null)
                .createdByAdminName(creator != null ? creator.getName() : null)
                .createdAt(category.getCreatedAt())
                .build();
    }
}