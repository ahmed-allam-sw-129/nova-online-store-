package com.example.admin_service.service;

import com.example.admin_service.dto.CategoryRequest;
import com.example.admin_service.entity.Category;
import com.example.admin_service.exception.ConflictException;
import com.example.admin_service.repository.CategoryRepository;
import com.example.admin_service.repository.ProductRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CategoryServiceTest {

    @Mock
    private CategoryRepository categoryRepository;

    @Mock
    private ProductRepository productRepository;

    @Mock
    private AuthService authService;

    @InjectMocks
    private CategoryService categoryService;

    @Test
    void deleteCategory_withLinkedProducts_throwsConflict() {
        Category category = Category.builder().categoryId(1).name("Electronics").build();
        when(categoryRepository.findById(1)).thenReturn(Optional.of(category));
        when(productRepository.existsByCategory_CategoryId(1)).thenReturn(true);

        assertThrows(ConflictException.class, () -> categoryService.deleteCategory(1));
    }

    @Test
    void deleteCategory_withoutProducts_deletesSuccessfully() {
        Category category = Category.builder().categoryId(1).name("Empty").build();
        when(categoryRepository.findById(1)).thenReturn(Optional.of(category));
        when(productRepository.existsByCategory_CategoryId(1)).thenReturn(false);

        categoryService.deleteCategory(1);
        verify(categoryRepository).delete(category);
    }

    @Test
    void createCategory_duplicateName_throwsConflict() {
        when(categoryRepository.existsByNameIgnoreCase("Electronics")).thenReturn(true);

        assertThrows(ConflictException.class,
                () -> categoryService.createCategory(new CategoryRequest("Electronics", null), "admin@nova.store"));
    }
}
