package com.ecommerce.product.repository;

import com.ecommerce.common.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;
import java.util.Optional;

public interface ProductRepository extends JpaRepository<Product, Long>, JpaSpecificationExecutor<Product> {
    Optional<Product> findBySku(String sku);
    boolean existsBySkuIgnoreCase(String sku);
    List<Product> findByFeaturedTrueAndActiveTrueOrderByUpdatedAtDesc();
    List<Product> findByTrendingTrueAndActiveTrueOrderByUpdatedAtDesc();
    long countByActiveTrue();
}
