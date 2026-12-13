package com.example.admin_service.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import com.example.admin_service.dto.ProductRequest;
import com.example.admin_service.dto.ProductResponse;
import com.example.admin_service.dto.StockUpdateRequest;
import com.example.admin_service.service.ProductService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Products", description = "Product management (GET is public, changes need ADMIN or SERVICE)")
@RestController
@RequestMapping("/api/admin/products")
@RequiredArgsConstructor
public class ProductController {

        private final ProductService productService;

        @Operation(summary = "List products", description = "List products with optional categoryId and activeOnly filters")
        @SecurityRequirements
        @ApiResponse(responseCode = "200", description = "Products retrieved")
        @GetMapping
        public ResponseEntity<List<ProductResponse>> getAll(
                        @RequestParam(required = false) Integer categoryId,
                        @RequestParam(required = false) Boolean activeOnly) {
                return ResponseEntity.ok(productService.getAllProducts(categoryId, activeOnly));
        }

        @Operation(summary = "Get a product by id", description = "Return a single product by its identifier")
        @SecurityRequirements
        @ApiResponses({
                        @ApiResponse(responseCode = "200", description = "Product found"),
                        @ApiResponse(responseCode = "404", description = "Product not found")
        })
        @GetMapping("/{id}")
        public ResponseEntity<ProductResponse> getById(@PathVariable Integer id) {
                return ResponseEntity.ok(productService.getProductById(id));
        }

        @Operation(summary = "Create a product", description = "Create a new product under an existing category (ADMIN only)")
        @ApiResponses({
                        @ApiResponse(responseCode = "201", description = "Product created"),
                        @ApiResponse(responseCode = "400", description = "Validation failed or oldPrice < price"),
                        @ApiResponse(responseCode = "401", description = "Missing or invalid token"),
                        @ApiResponse(responseCode = "403", description = "Admin role is required"),
                        @ApiResponse(responseCode = "404", description = "Category not found")
        })
        @PostMapping
        public ResponseEntity<ProductResponse> create(
                        @Valid @RequestBody ProductRequest request,
                        Authentication authentication) {
                ProductResponse created = productService.createProduct(request, authentication.getName());
                return ResponseEntity.status(HttpStatus.CREATED).body(created);
        }

        @Operation(summary = "Update a product", description = "Update product details, pricing, stock, and status (ADMIN only)")
        @ApiResponses({
                        @ApiResponse(responseCode = "200", description = "Product updated"),
                        @ApiResponse(responseCode = "400", description = "Validation failed or oldPrice < price"),
                        @ApiResponse(responseCode = "401", description = "Missing or invalid token"),
                        @ApiResponse(responseCode = "403", description = "Admin role is required"),
                        @ApiResponse(responseCode = "404", description = "Product or category not found")
        })
        @PutMapping("/{id}")
        public ResponseEntity<ProductResponse> update(
                        @PathVariable Integer id,
                        @Valid @RequestBody ProductRequest request) {
                return ResponseEntity.ok(productService.updateProduct(id, request));
        }

        @Operation(summary = "Adjust product stock", description = "Increase or decrease product stock quantity (ADMIN or internal SERVICE only)")
        @ApiResponses({
                        @ApiResponse(responseCode = "200", description = "Stock adjusted"),
                        @ApiResponse(responseCode = "400", description = "Validation failed"),
                        @ApiResponse(responseCode = "401", description = "Missing or invalid token"),
                        @ApiResponse(responseCode = "403", description = "Admin or Service role is required"),
                        @ApiResponse(responseCode = "404", description = "Product not found"),
                        @ApiResponse(responseCode = "409", description = "Product is inactive or insufficient stock")
        })
        @PutMapping("/{id}/stock")
        public ResponseEntity<ProductResponse> adjustStock(
                        @PathVariable Integer id,
                        @Valid @RequestBody StockUpdateRequest request) {
                return ResponseEntity.ok(productService.adjustStock(id, request.getQuantityChange()));
        }

        @Operation(summary = "Delete a product", description = "Delete a product by id (ADMIN only)")
        @ApiResponses({
                        @ApiResponse(responseCode = "204", description = "Product deleted"),
                        @ApiResponse(responseCode = "401", description = "Missing or invalid token"),
                        @ApiResponse(responseCode = "403", description = "Admin role is required"),
                        @ApiResponse(responseCode = "404", description = "Product not found")
        })
        @DeleteMapping("/{id}")
        public ResponseEntity<Void> delete(@PathVariable Integer id) {
                productService.deleteProduct(id);
                return ResponseEntity.noContent().build();
        }
}
