package com.example.admin_service.service;

import com.example.admin_service.dto.ProductRequest;
import com.example.admin_service.dto.ProductResponse;
import com.example.admin_service.entity.Admin;
import com.example.admin_service.entity.Category;
import com.example.admin_service.entity.Product;
import com.example.admin_service.exception.BadRequestException;
import com.example.admin_service.exception.ConflictException;
import com.example.admin_service.exception.ResourceNotFoundException;
import com.example.admin_service.repository.CategoryRepository;
import com.example.admin_service.repository.ProductRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock
    private ProductRepository productRepository;

    @Mock
    private CategoryRepository categoryRepository;

    @Mock
    private AuthService authService;

    @InjectMocks
    private ProductService productService;

    private Product product(int stock, boolean active) {
        Category cat = Category.builder().categoryId(1).name("Electronics").build();
        Admin admin = Admin.builder().adminId(1).name("Admin").email("admin@nova.store").build();
        return Product.builder()
                .productId(1)
                .category(cat)
                .name("Headphones")
                .price(new BigDecimal("129.00"))
                .imageUrl("src/assets/images/headphones.jpg")
                .stockQuantity(stock)
                .isActive(active)
                .createdBy(admin)
                .build();
    }

    @Test
    void adjustStock_deductsSuccessfully() {
        Product p = product(10, true);
        when(productRepository.findById(1)).thenReturn(Optional.of(p));
        when(productRepository.save(any(Product.class))).thenAnswer(inv -> inv.getArgument(0));

        ProductResponse res = productService.adjustStock(1, -3);
        assertEquals(7, res.getStockQuantity());
    }

    @Test
    void adjustStock_restoresSuccessfully() {
        Product p = product(7, true);
        when(productRepository.findById(1)).thenReturn(Optional.of(p));
        when(productRepository.save(any(Product.class))).thenAnswer(inv -> inv.getArgument(0));

        ProductResponse res = productService.adjustStock(1, 3);
        assertEquals(10, res.getStockQuantity());
    }

    @Test
    void adjustStock_insufficientStock_throwsConflict() {
        when(productRepository.findById(1)).thenReturn(Optional.of(product(2, true)));

        assertThrows(ConflictException.class, () -> productService.adjustStock(1, -5));
    }

    @Test
    void adjustStock_inactiveProductDeduction_throwsConflict() {
        when(productRepository.findById(1)).thenReturn(Optional.of(product(10, false)));

        assertThrows(ConflictException.class, () -> productService.adjustStock(1, -1));
    }

    @Test
    void adjustStock_unknownProduct_throwsNotFound() {
        when(productRepository.findById(99)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> productService.adjustStock(99, -1));
    }

    @Test
    void createProduct_oldPriceLowerThanPrice_throwsBadRequest() {
        ProductRequest req = ProductRequest.builder()
                .categoryId(1)
                .name("Watch")
                .price(new BigDecimal("100.00"))
                .oldPrice(new BigDecimal("80.00"))
                .imageUrl("src/assets/images/watch.jpg")
                .stockQuantity(5)
                .build();

        assertThrows(BadRequestException.class, () -> productService.createProduct(req, "admin@nova.store"));
    }
}
