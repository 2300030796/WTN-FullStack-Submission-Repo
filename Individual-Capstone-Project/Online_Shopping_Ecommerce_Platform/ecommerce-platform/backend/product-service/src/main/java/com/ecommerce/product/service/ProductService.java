package com.ecommerce.product.service;

import com.ecommerce.auth.service.AuthService;
import com.ecommerce.common.entity.Category;
import com.ecommerce.common.entity.Product;
import com.ecommerce.common.entity.Review;
import com.ecommerce.common.entity.User;
import com.ecommerce.common.exception.ConflictException;
import com.ecommerce.common.exception.ResourceNotFoundException;
import com.ecommerce.inventory.service.InventoryService;
import com.ecommerce.product.dto.ProductDtos.*;
import com.ecommerce.product.repository.CategoryRepository;
import com.ecommerce.product.repository.ProductRepository;
import com.ecommerce.product.repository.ReviewRepository;
import jakarta.persistence.criteria.Predicate;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

@Service
public class ProductService {

    private static final Logger log = LoggerFactory.getLogger(ProductService.class);

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final ReviewRepository reviewRepository;
    private final InventoryService inventoryService;
    private final AuthService authService;

    public ProductService(ProductRepository productRepository,
                          CategoryRepository categoryRepository,
                          ReviewRepository reviewRepository,
                          InventoryService inventoryService,
                          AuthService authService) {
        this.productRepository = productRepository;
        this.categoryRepository = categoryRepository;
        this.reviewRepository = reviewRepository;
        this.inventoryService = inventoryService;
        this.authService = authService;
    }

    // ---- Categories ----
    public List<CategoryDto> getAllCategories() {
        return categoryRepository.findAll(Sort.by("name").ascending()).stream().map(this::toCategoryDto).toList();
    }

    @Transactional
    public CategoryDto createCategory(CategoryRequest req) {
        String slug = toSlug(req.name());
        if (categoryRepository.existsByNameIgnoreCase(req.name().trim()) || categoryRepository.existsBySlug(slug)) {
            throw new ConflictException("Category '" + req.name() + "' already exists.");
        }
        Category c = new Category();
        c.setName(req.name().trim());
        c.setSlug(slug);
        c.setDescription(req.description());
        c.setIcon(req.icon() == null || req.icon().isBlank() ? "Package" : req.icon().trim());
        Category saved = categoryRepository.save(c);
        log.info("Created category id={} name={}", saved.getId(), saved.getName());
        return toCategoryDto(saved);
    }

    @Transactional
    public CategoryDto updateCategory(Long id, CategoryRequest req) {
        Category c = categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found with id: " + id));
        c.setName(req.name().trim());
        c.setSlug(toSlug(req.name()));
        c.setDescription(req.description());
        if (req.icon() != null && !req.icon().isBlank()) c.setIcon(req.icon().trim());
        return toCategoryDto(categoryRepository.save(c));
    }

    @Transactional
    public void deleteCategory(Long id) {
        Category c = categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found with id: " + id));
        categoryRepository.delete(c);
    }

    // ---- Products ----
    public List<ProductDto> searchProducts(String query, Long categoryId, String categorySlug,
                                           BigDecimal minPrice, BigDecimal maxPrice,
                                           Boolean featured, Boolean trending,
                                           String sortBy, boolean includeInactive) {
        Specification<Product> spec = (root, q, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (!includeInactive) {
                predicates.add(cb.isTrue(root.get("active")));
            }
            if (query != null && !query.isBlank()) {
                String pattern = "%" + query.trim().toLowerCase(Locale.ROOT) + "%";
                predicates.add(cb.or(
                        cb.like(cb.lower(root.get("name")), pattern),
                        cb.like(cb.lower(root.get("brand")), pattern),
                        cb.like(cb.lower(root.get("description")), pattern)
                ));
            }
            if (categoryId != null) {
                predicates.add(cb.equal(root.get("category").get("id"), categoryId));
            } else if (categorySlug != null && !categorySlug.isBlank()) {
                predicates.add(cb.equal(root.get("category").get("slug"), categorySlug.trim()));
            }
            if (minPrice != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("price"), minPrice));
            }
            if (maxPrice != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("price"), maxPrice));
            }
            if (Boolean.TRUE.equals(featured)) {
                predicates.add(cb.isTrue(root.get("featured")));
            }
            if (Boolean.TRUE.equals(trending)) {
                predicates.add(cb.isTrue(root.get("trending")));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };

        Sort sort = switch (sortBy == null ? "" : sortBy.toLowerCase(Locale.ROOT)) {
            case "price_asc" -> Sort.by(Sort.Direction.ASC, "price");
            case "price_desc" -> Sort.by(Sort.Direction.DESC, "price");
            case "rating" -> Sort.by(Sort.Direction.DESC, "averageRating");
            case "newest" -> Sort.by(Sort.Direction.DESC, "createdAt");
            default -> Sort.by(Sort.Direction.DESC, "featured").and(Sort.by(Sort.Direction.ASC, "id"));
        };

        return productRepository.findAll(spec, sort).stream().map(this::toProductDto).toList();
    }

    public ProductDto getProductById(Long id) {
        return toProductDto(findProductOrThrow(id));
    }

    public Product findProductOrThrow(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + id));
    }

    public long countActiveProducts() {
        return productRepository.countByActiveTrue();
    }

    @Transactional
    public ProductDto createProduct(ProductRequest req) {
        String sku = req.sku().trim().toUpperCase(Locale.ROOT);
        if (productRepository.existsBySkuIgnoreCase(sku)) {
            throw new ConflictException("A product with SKU '" + sku + "' already exists.");
        }
        Category category = categoryRepository.findById(req.categoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Category not found with id: " + req.categoryId()));

        Product p = new Product();
        p.setSku(sku);
        p.setName(req.name().trim());
        p.setDescription(req.description().trim());
        p.setPrice(req.price());
        p.setOriginalPrice(req.originalPrice());
        p.setImageUrl(req.imageUrl().trim());
        p.setBrand(req.brand().trim());
        p.setCategory(category);
        p.setFeatured(req.featured());
        p.setTrending(req.trending());
        p.setActive(req.active() == null || req.active());

        Product saved = productRepository.save(p);
        int stock = req.initialStock() == null ? 0 : req.initialStock();
        saved.setInventory(inventoryService.initializeInventory(saved, stock, 5));
        log.info("Created product id={} sku={} name={} stock={}", saved.getId(), saved.getSku(), saved.getName(), stock);
        return toProductDto(saved);
    }

    @Transactional
    public ProductDto updateProduct(Long id, ProductRequest req) {
        Product p = findProductOrThrow(id);
        Category category = categoryRepository.findById(req.categoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Category not found with id: " + req.categoryId()));

        p.setSku(req.sku().trim().toUpperCase(Locale.ROOT));
        p.setName(req.name().trim());
        p.setDescription(req.description().trim());
        p.setPrice(req.price());
        p.setOriginalPrice(req.originalPrice());
        p.setImageUrl(req.imageUrl().trim());
        p.setBrand(req.brand().trim());
        p.setCategory(category);
        p.setFeatured(req.featured());
        p.setTrending(req.trending());
        if (req.active() != null) p.setActive(req.active());

        Product saved = productRepository.save(p);
        if (req.initialStock() != null) {
            saved.setInventory(inventoryService.initializeInventory(saved, req.initialStock(), 5));
        }
        log.info("Updated product id={} name={}", saved.getId(), saved.getName());
        return toProductDto(saved);
    }

    @Transactional
    public void deleteProduct(Long id) {
        Product p = findProductOrThrow(id);
        // Soft delete if referenced by past orders, otherwise safe deactivation
        p.setActive(false);
        productRepository.save(p);
        log.info("Deactivated (deleted from catalog) product id={} sku={}", p.getId(), p.getSku());
    }

    // ---- Reviews ----
    public List<ReviewDto> getProductReviews(Long productId) {
        findProductOrThrow(productId);
        return reviewRepository.findByProductIdOrderByCreatedAtDesc(productId).stream().map(this::toReviewDto).toList();
    }

    @Transactional
    public ReviewDto submitReview(Long userId, Long productId, ReviewRequest req) {
        Product product = findProductOrThrow(productId);
        User user = authService.findUserOrThrow(userId);

        Review review = reviewRepository.findByProductIdAndUserId(productId, userId).orElseGet(() -> {
            Review r = new Review();
            r.setProduct(product);
            r.setUser(user);
            return r;
        });
        review.setRating(req.rating());
        review.setTitle(req.title().trim());
        review.setComment(req.comment().trim());
        Review saved = reviewRepository.save(review);

        // Recalculate product rating summary
        List<Review> all = reviewRepository.findByProductIdOrderByCreatedAtDesc(productId);
        double avg = all.stream().mapToInt(Review::getRating).average().orElse(0.0);
        product.setAverageRating(BigDecimal.valueOf(avg).setScale(2, RoundingMode.HALF_UP));
        product.setReviewCount(all.size());
        productRepository.save(product);

        log.info("Review saved for productId={} by userId={} rating={}", productId, userId, req.rating());
        return toReviewDto(saved);
    }

    public ProductDto toProductDto(Product p) {
        int stock = p.getInventory() != null
                ? p.getInventory().getQuantityAvailable()
                : inventoryService.getAvailableQuantity(p.getId());
        return new ProductDto(
                p.getId(),
                p.getSku(),
                p.getName(),
                p.getDescription(),
                p.getPrice(),
                p.getOriginalPrice(),
                p.getImageUrl(),
                p.getBrand(),
                p.getCategory() != null ? p.getCategory().getId() : null,
                p.getCategory() != null ? p.getCategory().getName() : "",
                p.getCategory() != null ? p.getCategory().getSlug() : "",
                p.isFeatured(),
                p.isTrending(),
                p.getAverageRating(),
                p.getReviewCount(),
                stock,
                stock > 0,
                p.isActive()
        );
    }

    private CategoryDto toCategoryDto(Category c) {
        return new CategoryDto(c.getId(), c.getName(), c.getSlug(), c.getDescription(), c.getIcon());
    }

    private ReviewDto toReviewDto(Review r) {
        return new ReviewDto(r.getId(), r.getProduct().getId(), r.getUser().getId(),
                r.getUser().getFullName(), r.getRating(), r.getTitle(), r.getComment(), r.getCreatedAt());
    }

    private String toSlug(String value) {
        return value.trim().toLowerCase(Locale.ROOT)
                .replaceAll("[^a-z0-9]+", "-")
                .replaceAll("^-|-$", "");
    }
}
