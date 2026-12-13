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
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final AuthService authService;

    @Transactional(readOnly = true)
    public List<ProductResponse> getAllProducts(Integer categoryId, Boolean activeOnly) {
        List<Product> products;
        if (categoryId != null) {
            products = productRepository.findByCategory_CategoryIdOrderByCreatedAtDesc(categoryId);
        } else if (Boolean.TRUE.equals(activeOnly)) {
            products = productRepository.findByIsActiveTrueOrderByCreatedAtDesc();
        } else {
            products = productRepository.findAllByOrderByCreatedAtDesc();
        }

        return products.stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public ProductResponse getProductById(Integer id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + id));
        return toResponse(product);
    }

    @Transactional
    public ProductResponse createProduct(ProductRequest request, String adminEmail) {
        validatePrices(request);

        Category category = categoryRepository.findById(request.getCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Category not found with id: " + request.getCategoryId()
                ));

        Admin admin = authService.getCurrentAdminByEmail(adminEmail);

        Product product = Product.builder()
                .category(category)
                .name(request.getName().trim())
                .description(request.getDescription())
                .price(request.getPrice())
                .oldPrice(request.getOldPrice())
                .imageUrl(request.getImageUrl().trim())
                .badge(request.getBadge())
                .stockQuantity(request.getStockQuantity())
                .isActive(request.getIsActive() != null ? request.getIsActive() : true)
                .createdBy(admin)
                .build();

        Product saved = productRepository.save(product);
        return toResponse(saved);
    }

    @Transactional
    public ProductResponse updateProduct(Integer id, ProductRequest request) {
        validatePrices(request);

        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + id));

        Category category = categoryRepository.findById(request.getCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Category not found with id: " + request.getCategoryId()
                ));

        product.setCategory(category);
        product.setName(request.getName().trim());
        product.setDescription(request.getDescription());
        product.setPrice(request.getPrice());
        product.setOldPrice(request.getOldPrice());
        product.setImageUrl(request.getImageUrl().trim());
        product.setBadge(request.getBadge());
        product.setStockQuantity(request.getStockQuantity());
        if (request.getIsActive() != null) {
            product.setIsActive(request.getIsActive());
        }

        Product updated = productRepository.save(product);
        return toResponse(updated);
    }

    @Transactional
    public ProductResponse adjustStock(Integer id, int quantityChange) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + id));

        if (quantityChange < 0 && !Boolean.TRUE.equals(product.getIsActive())) {
            throw new ConflictException("Product is inactive: " + product.getName());
        }

        int current = product.getStockQuantity() == null ? 0 : product.getStockQuantity();
        int updated = current + quantityChange;
        if (updated < 0) {
            throw new ConflictException("Insufficient stock for product: " + product.getName());
        }

        product.setStockQuantity(updated);
        return toResponse(productRepository.save(product));
    }

    @Transactional
    public void deleteProduct(Integer id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + id));
        productRepository.delete(product);
    }

    private void validatePrices(ProductRequest request) {
        if (request.getOldPrice() != null
                && request.getPrice() != null
                && request.getOldPrice().compareTo(request.getPrice()) < 0) {
            throw new BadRequestException("oldPrice must be greater than or equal to price");
        }
    }

    private ProductResponse toResponse(Product product) {
        Category cat = product.getCategory();
        Admin creator = product.getCreatedBy();
        return ProductResponse.builder()
                .productId(product.getProductId())
                .categoryId(cat != null ? cat.getCategoryId() : null)
                .categoryName(cat != null ? cat.getName() : null)
                .name(product.getName())
                .description(product.getDescription())
                .price(product.getPrice())
                .oldPrice(product.getOldPrice())
                .imageUrl(product.getImageUrl())
                .badge(product.getBadge())
                .stockQuantity(product.getStockQuantity())
                .isActive(product.getIsActive())
                .createdByAdminId(creator != null ? creator.getAdminId() : null)
                .createdAt(product.getCreatedAt())
                .build();
    }
}
