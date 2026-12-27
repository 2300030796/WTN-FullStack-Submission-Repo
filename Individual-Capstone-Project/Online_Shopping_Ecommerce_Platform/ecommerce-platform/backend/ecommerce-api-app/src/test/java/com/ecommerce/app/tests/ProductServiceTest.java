package com.ecommerce.app.tests;

import com.ecommerce.auth.service.AuthService;
import com.ecommerce.common.entity.Category;
import com.ecommerce.common.entity.Inventory;
import com.ecommerce.common.entity.Product;
import com.ecommerce.common.exception.ResourceNotFoundException;
import com.ecommerce.inventory.service.InventoryService;
import com.ecommerce.product.dto.ProductDtos.ProductDto;
import com.ecommerce.product.dto.ProductDtos.ProductRequest;
import com.ecommerce.product.repository.CategoryRepository;
import com.ecommerce.product.repository.ProductRepository;
import com.ecommerce.product.repository.ReviewRepository;
import com.ecommerce.product.service.ProductService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock private ProductRepository productRepository;
    @Mock private CategoryRepository categoryRepository;
    @Mock private ReviewRepository reviewRepository;
    @Mock private InventoryService inventoryService;
    @Mock private AuthService authService;

    private ProductService productService;

    @BeforeEach
    void setUp() {
        productService = new ProductService(productRepository, categoryRepository,
                reviewRepository, inventoryService, authService);
    }

    @Test
    void createProduct_InitializesInventory() {
        Category cat = new Category();
        cat.setId(1L);
        cat.setName("Electronics");
        cat.setSlug("electronics");

        when(productRepository.existsBySkuIgnoreCase("NK-TEST-1")).thenReturn(false);
        when(categoryRepository.findById(1L)).thenReturn(Optional.of(cat));
        when(productRepository.save(any(Product.class))).thenAnswer(inv -> {
            Product p = inv.getArgument(0);
            p.setId(100L);
            return p;
        });

        Inventory inv = new Inventory();
        inv.setQuantityAvailable(15);
        when(inventoryService.initializeInventory(any(Product.class), eq(15), eq(5))).thenReturn(inv);

        ProductDto dto = productService.createProduct(new ProductRequest(
                "nk-test-1", "Test Laptop", "Fast laptop",
                new BigDecimal("50000"), new BigDecimal("55000"),
                "/images/products/laptop.svg", "NovaTech", 1L, 15, true, false, true));

        assertEquals("NK-TEST-1", dto.sku());
        assertEquals(15, dto.stockQuantity());
        assertTrue(dto.inStock());
        verify(inventoryService).initializeInventory(any(Product.class), eq(15), eq(5));
    }

    @Test
    void getProductById_Missing_ThrowsNotFound() {
        when(productRepository.findById(999L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> productService.getProductById(999L));
    }

    @Test
    void deleteProduct_DeactivatesSoftly() {
        Product p = new Product();
        p.setId(5L);
        p.setSku("NK-DEL");
        p.setActive(true);
        when(productRepository.findById(5L)).thenReturn(Optional.of(p));

        productService.deleteProduct(5L);
        assertFalse(p.isActive());
        verify(productRepository).save(p);
    }
}
