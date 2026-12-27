package com.ecommerce.app.config;

import com.ecommerce.auth.repository.AddressRepository;
import com.ecommerce.auth.repository.RoleRepository;
import com.ecommerce.auth.repository.UserRepository;
import com.ecommerce.common.entity.*;
import com.ecommerce.common.enums.RoleName;
import com.ecommerce.inventory.service.InventoryService;
import com.ecommerce.product.repository.CategoryRepository;
import com.ecommerce.product.repository.ProductRepository;
import com.ecommerce.product.repository.ReviewRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Component
public class DataInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    private final RoleRepository roleRepository;
    private final UserRepository userRepository;
    private final AddressRepository addressRepository;
    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;
    private final ReviewRepository reviewRepository;
    private final InventoryService inventoryService;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(RoleRepository roleRepository,
                           UserRepository userRepository,
                           AddressRepository addressRepository,
                           CategoryRepository categoryRepository,
                           ProductRepository productRepository,
                           ReviewRepository reviewRepository,
                           InventoryService inventoryService,
                           PasswordEncoder passwordEncoder) {
        this.roleRepository = roleRepository;
        this.userRepository = userRepository;
        this.addressRepository = addressRepository;
        this.categoryRepository = categoryRepository;
        this.productRepository = productRepository;
        this.reviewRepository = reviewRepository;
        this.inventoryService = inventoryService;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(String... args) {
        Role customerRole = ensureRole(RoleName.ROLE_CUSTOMER, "Standard shopping customer account");
        Role adminRole = ensureRole(RoleName.ROLE_ADMIN, "Platform administrator with full management access");

        // Ensure default Admin account
        ensureUser("NovaKart Admin", "admin@novakart.com", "9876543210", "Admin@123", adminRole);

        // Ensure demo Customer account with saved address
        User demoCustomer = ensureUser("Priya Sharma", "priya@novakart.com", "9123456789", "Customer@123", customerRole);
        if (addressRepository.findByUserIdOrderByDefaultAddressDescUpdatedAtDesc(demoCustomer.getId()).isEmpty()) {
            Address addr = new Address();
            addr.setUser(demoCustomer);
            addr.setRecipientName("Priya Sharma");
            addr.setPhone("9123456789");
            addr.setStreetAddress("42 MG Road, Indiranagar");
            addr.setCity("Bengaluru");
            addr.setState("Karnataka");
            addr.setPostalCode("560038");
            addr.setCountry("India");
            addr.setDefaultAddress(true);
            addressRepository.save(addr);
        }

        // Seed categories
        Category electronics = ensureCategory("Electronics", "electronics", "Laptops, smartphones, tablets, monitors, and smart gadgets", "Laptop");
        Category audio = ensureCategory("Audio & Accessories", "audio-accessories", "Headphones, wireless mice, mechanical keyboards, and speakers", "Headphones");
        Category fashion = ensureCategory("Fashion", "fashion", "Modern apparel, footwear, and everyday travel backpacks", "Shirt");
        Category home = ensureCategory("Home & Living", "home-living", "Smart appliances, ambient lighting, and kitchen essentials", "Home");
        Category fitness = ensureCategory("Fitness & Sports", "fitness-sports", "Wearables, running gear, and home workout essentials", "Dumbbell");
        Category booksDesk = ensureCategory("Books & Desk", "books-desk", "Ergonomic furniture, desk organizers, and productivity essentials", "BookOpen");

        // Seed 18 rich products if missing (includes case study Laptop, Headphones, Mouse)
        seedProduct("NK-LAP-001", "NovaBook Pro 15 Laptop",
                "Ultra-slim 15.6-inch FHD IPS aluminum laptop powered by an octa-core processor, 16GB DDR5 RAM, 512GB NVMe SSD, backlit keyboard, and 12-hour battery life. Built for coding, design, and multitasking.",
                "64999.00", "74999.00", "/images/products/laptop.svg", "NovaTech", electronics, true, true, "4.70", 2, 25);

        seedProduct("NK-AUD-001", "SoundPulse ANC Headphones",
                "Over-ear wireless headphones with hybrid Active Noise Cancellation, 40mm titanium drivers, spatial audio, plush memory-foam earcups, and 45-hour battery life with USB-C fast charging.",
                "4999.00", "6999.00", "/images/products/headphones.svg", "SoundPulse", audio, true, true, "4.60", 1, 40);

        seedProduct("NK-ACC-001", "GlidePro Wireless Mouse",
                "Ergonomic silent-click dual-mode (Bluetooth + 2.4GHz) wireless mouse with 4000 DPI precision optical sensor, programmable thumb buttons, and rechargeable USB-C battery.",
                "1299.00", "1999.00", "/images/products/mouse.svg", "GlidePro", audio, true, true, "4.50", 1, 60);

        seedProduct("NK-PHN-001", "AeroPhone X1 5G Smartphone",
                "6.7-inch 120Hz AMOLED flagship smartphone with 50MP OIS triple camera, 256GB storage, IP68 water resistance, 5000mAh battery, and 80W fast charging.",
                "38999.00", "44999.00", "/images/products/smartphone.svg", "NovaTech", electronics, true, true, "4.80", 1, 30);

        seedProduct("NK-KEY-001", "MechCraft RGB Mechanical Keyboard",
                "Compact 75% hot-swappable mechanical keyboard with tactile brown switches, PBT double-shot keycaps, gasket mount acoustics, and customizable per-key RGB.",
                "3799.00", "4999.00", "/images/products/keyboard.svg", "MechCraft", audio, false, true, "4.60", 0, 35);

        seedProduct("NK-MON-001", "VisionEdge 27\" 4K Monitor",
                "27-inch IPS 4K UHD studio monitor featuring 99% sRGB accuracy, HDR400 support, USB-C 65W single-cable charging, and an ergonomic height-adjustable stand.",
                "24999.00", "29999.00", "/images/products/monitor.svg", "VisionEdge", electronics, true, false, "4.50", 0, 18);

        seedProduct("NK-TAB-001", "SlatePad Air 11 Tablet",
                "Featherlight 11-inch 2K liquid display tablet with stylus support, quad Dolby Atmos speakers, 128GB storage, and all-day battery for notes and entertainment.",
                "21499.00", "25999.00", "/images/products/tablet.svg", "NovaTech", electronics, false, false, "4.40", 0, 22);

        seedProduct("NK-CAM-001", "Lumina Mirrorless Camera 24MP",
                "Compact APS-C 24.2MP mirrorless camera with 4K/60fps video, fast eye-tracking autofocus, articulating touch screen, and 16-50mm versatile kit lens.",
                "52999.00", "59999.00", "/images/products/camera.svg", "Lumina", electronics, false, false, "4.80", 0, 10);

        seedProduct("NK-SPK-001", "BoomBox Mini Bluetooth Speaker",
                "Portable IP67 waterproof Bluetooth 5.3 speaker with 360-degree punchy bass, built-in mic, stereo pairing, and 18 hours of outdoor playtime.",
                "2499.00", "3499.00", "/images/products/speaker.svg", "SoundPulse", audio, false, true, "4.40", 0, 45);

        seedProduct("NK-GAM-001", "Vortex Pro Wireless Controller",
                "Low-latency wireless gaming controller with Hall-effect joysticks, dual-stage haptic triggers, 20-hour battery, and multi-platform PC/mobile support.",
                "3299.00", "4299.00", "/images/products/controller.svg", "Vortex", audio, false, false, "4.50", 0, 28);

        seedProduct("NK-SHU-001", "StrideMax Running Shoes",
                "Breathable engineered-mesh road running shoes with responsive nitrogen foam cushioning, carbon heel stabilizer, and high-grip rubber outsole.",
                "4299.00", "5999.00", "/images/products/shoes.svg", "StrideMax", fashion, true, true, "4.60", 0, 50);

        seedProduct("NK-JKT-001", "UrbanShield All-Weather Jacket",
                "Water-repellent windproof shell jacket crafted from recycled technical fabric with breathable lining, sealed zippers, and hidden travel pockets.",
                "3499.00", "4999.00", "/images/products/jacket.svg", "UrbanCraft", fashion, false, false, "4.30", 0, 32);

        seedProduct("NK-BAG-001", "NomadPack 28L Laptop Backpack",
                "Anti-theft commuter backpack with padded 16-inch laptop vault, USB pass-through port, luggage strap, and water-resistant ballistic nylon body.",
                "2199.00", "2999.00", "/images/products/backpack.svg", "NomadPack", fashion, true, false, "4.60", 0, 42);

        seedProduct("NK-COF-001", "BrewMaster Smart Coffee Maker",
                "Programmable stainless-steel drip coffee maker with thermal carafe, precision bloom cycle, reusable gold mesh filter, and keep-warm control.",
                "5499.00", "7299.00", "/images/products/coffee-maker.svg", "BrewMaster", home, false, true, "4.50", 0, 16);

        seedProduct("NK-LMP-001", "HaloGlow LED Desk Lamp",
                "Minimalist architect LED desk lamp with stepless dimming, 3 color temperature modes, glare-free diffuser, and integrated wireless phone charger base.",
                "1899.00", "2699.00", "/images/products/desk-lamp.svg", "HaloGlow", home, false, false, "4.40", 0, 55);

        seedProduct("NK-AIR-001", "PureAir H13 HEPA Air Purifier",
                "Quiet 3-stage True HEPA H13 air purifier covering up to 450 sq ft with real-time PM2.5 LED ring, auto mode, and whisper-quiet sleep timer.",
                "8999.00", "11999.00", "/images/products/air-purifier.svg", "PureAir", home, false, false, "4.70", 0, 14);

        seedProduct("NK-WAT-001", "PulseFit Pro Smartwatch",
                "AMOLED GPS fitness smartwatch featuring continuous heart-rate, SpO2, sleep staging, 100+ workout modes, Bluetooth calling, and 10-day battery life.",
                "6999.00", "9999.00", "/images/products/smartwatch.svg", "PulseFit", fitness, true, true, "4.60", 0, 38);

        seedProduct("NK-CHR-001", "ErgoCurve Mesh Office Chair",
                "Breathable Korean mesh ergonomic chair with adaptive lumbar support, 3D armrests, synchronous tilt recline, and heavy-duty aluminum base.",
                "12499.00", "16999.00", "/images/products/chair.svg", "ErgoCurve", booksDesk, false, false, "4.70", 0, 12);

        // Seed sample reviews for flagship products if none exist
        seedReviewIfMissing("NK-LAP-001", demoCustomer, 5, "Incredible performance for coding",
                "Blazing fast compiles, whisper quiet fans, and the display is razor sharp. Best laptop in this price band!");
        seedReviewIfMissing("NK-AUD-001", demoCustomer, 5, "Best-in-class noise cancellation",
                "Blocks out commute and cafe noise effortlessly. Super comfortable even during 4-hour study sessions.");
        seedReviewIfMissing("NK-ACC-001", demoCustomer, 4, "Smooth, silent, and ergonomic",
                "Tracking is super precise on any desk surface and the silent clicks are great for late-night work.");

        log.info("NovaKart DataInitializer finished. Products={}, Customers={}",
                productRepository.count(), userRepository.count());
    }

    private Role ensureRole(RoleName name, String desc) {
        return roleRepository.findByName(name).orElseGet(() -> roleRepository.save(new Role(name, desc)));
    }

    private User ensureUser(String fullName, String email, String phone, String rawPassword, Role role) {
        return userRepository.findByEmailIgnoreCase(email).orElseGet(() -> {
            User u = new User();
            u.setFullName(fullName);
            u.setEmail(email);
            u.setPhone(phone);
            u.setPasswordHash(passwordEncoder.encode(rawPassword));
            u.setRole(role);
            u.setEnabled(true);
            return userRepository.save(u);
        });
    }

    private Category ensureCategory(String name, String slug, String desc, String icon) {
        return categoryRepository.findBySlug(slug).orElseGet(() -> {
            Category c = new Category();
            c.setName(name);
            c.setSlug(slug);
            c.setDescription(desc);
            c.setIcon(icon);
            return categoryRepository.save(c);
        });
    }

    private void seedProduct(String sku, String name, String desc, String price, String originalPrice,
                             String imageUrl, String brand, Category category,
                             boolean featured, boolean trending, String avgRating, int reviewCount, int stock) {
        if (productRepository.findBySku(sku).isPresent()) {
            return;
        }
        Product p = new Product();
        p.setSku(sku);
        p.setName(name);
        p.setDescription(desc);
        p.setPrice(new BigDecimal(price));
        p.setOriginalPrice(new BigDecimal(originalPrice));
        p.setImageUrl(imageUrl);
        p.setBrand(brand);
        p.setCategory(category);
        p.setFeatured(featured);
        p.setTrending(trending);
        p.setAverageRating(new BigDecimal(avgRating));
        p.setReviewCount(reviewCount);
        p.setActive(true);
        Product saved = productRepository.save(p);
        inventoryService.initializeInventory(saved, stock, 5);
    }

    private void seedReviewIfMissing(String sku, User user, int rating, String title, String comment) {
        productRepository.findBySku(sku).ifPresent(product -> {
            if (reviewRepository.findByProductIdAndUserId(product.getId(), user.getId()).isEmpty()) {
                Review r = new Review();
                r.setProduct(product);
                r.setUser(user);
                r.setRating(rating);
                r.setTitle(title);
                r.setComment(comment);
                reviewRepository.save(r);

                List<Review> all = reviewRepository.findByProductIdOrderByCreatedAtDesc(product.getId());
                double avg = all.stream().mapToInt(Review::getRating).average().orElse(0.0);
                product.setAverageRating(BigDecimal.valueOf(avg));
                product.setReviewCount(all.size());
                productRepository.save(product);
            }
        });
    }
}
