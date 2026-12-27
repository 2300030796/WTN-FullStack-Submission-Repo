-- ============================================================================
-- NovaKart - Sample Seed Data (MySQL 8.x)
-- NOTE: The Spring Boot backend also runs an idempotent DataInitializer on
-- startup that inserts these roles, users (with live BCrypt hashes), categories,
-- products, and inventory if the database is empty.
-- Default Admin:    admin@novakart.com / Admin@123
-- Default Customer: priya@novakart.com / Customer@123
-- ============================================================================

USE ecommerce_db;

INSERT IGNORE INTO roles (id, name, description) VALUES
(1, 'ROLE_CUSTOMER', 'Standard shopping customer account'),
(2, 'ROLE_ADMIN', 'Platform administrator with full management access');

INSERT IGNORE INTO categories (id, name, slug, description, icon) VALUES
(1, 'Electronics', 'electronics', 'Laptops, smartphones, tablets, monitors, and smart gadgets', 'Laptop'),
(2, 'Audio & Accessories', 'audio-accessories', 'Headphones, wireless mice, mechanical keyboards, and speakers', 'Headphones'),
(3, 'Fashion', 'fashion', 'Modern apparel, footwear, and everyday travel backpacks', 'Shirt'),
(4, 'Home & Living', 'home-living', 'Smart appliances, ambient lighting, and kitchen essentials', 'Home'),
(5, 'Fitness & Sports', 'fitness-sports', 'Wearables, running gear, and home workout essentials', 'Dumbbell'),
(6, 'Books & Desk', 'books-desk', 'Ergonomic furniture, desk organizers, and productivity essentials', 'BookOpen');

-- Sample Products (including the exact 3-product case study: Laptop, Headphones, Mouse)
INSERT IGNORE INTO products (sku, name, description, price, original_price, image_url, brand, category_id, featured, trending, average_rating, review_count, active) VALUES
('NK-LAP-001', 'NovaBook Pro 15 Laptop', 'Ultra-slim 15.6-inch FHD IPS aluminum laptop powered by an octa-core processor, 16GB DDR5 RAM, 512GB NVMe SSD, backlit keyboard, and 12-hour battery life. Built for coding, design, and multitasking.', 64999.00, 74999.00, '/images/products/laptop.svg', 'NovaTech', 1, TRUE, TRUE, 4.70, 3, TRUE),
('NK-AUD-001', 'SoundPulse ANC Headphones', 'Over-ear wireless headphones with hybrid Active Noise Cancellation, 40mm titanium drivers, spatial audio, plush memory-foam earcups, and 45-hour battery life with USB-C fast charging.', 4999.00, 6999.00, '/images/products/headphones.svg', 'SoundPulse', 2, TRUE, TRUE, 4.60, 2, TRUE),
('NK-ACC-001', 'GlidePro Wireless Mouse', 'Ergonomic silent-click dual-mode (Bluetooth + 2.4GHz) wireless mouse with 4000 DPI precision optical sensor, programmable thumb buttons, and rechargeable USB-C battery.', 1299.00, 1999.00, '/images/products/mouse.svg', 'GlidePro', 2, TRUE, TRUE, 4.50, 2, TRUE),
('NK-PHN-001', 'AeroPhone X1 5G Smartphone', '6.7-inch 120Hz AMOLED flagship smartphone with 50MP OIS triple camera, 256GB storage, IP68 water resistance, 5000mAh battery, and 80W fast charging.', 38999.00, 44999.00, '/images/products/smartphone.svg', 'NovaTech', 1, TRUE, TRUE, 4.80, 1, TRUE),
('NK-KEY-001', 'MechCraft RGB Mechanical Keyboard', 'Compact 75% hot-swappable mechanical keyboard with tactile brown switches, PBT double-shot keycaps, gasket mount acoustics, and customizable per-key RGB.', 3799.00, 4999.00, '/images/products/keyboard.svg', 'MechCraft', 2, FALSE, TRUE, 4.60, 1, TRUE),
('NK-MON-001', 'VisionEdge 27" 4K Monitor', '27-inch IPS 4K UHD studio monitor featuring 99% sRGB accuracy, HDR400 support, USB-C 65W single-cable charging, and an ergonomic height-adjustable stand.', 24999.00, 29999.00, '/images/products/monitor.svg', 'VisionEdge', 1, TRUE, FALSE, 4.50, 1, TRUE),
('NK-TAB-001', 'SlatePad Air 11 Tablet', 'Featherlight 11-inch 2K liquid display tablet with stylus support, quad Dolby Atmos speakers, 128GB storage, and all-day battery for notes and entertainment.', 21499.00, 25999.00, '/images/products/tablet.svg', 'NovaTech', 1, FALSE, FALSE, 4.40, 1, TRUE),
('NK-CAM-001', 'Lumina Mirrorless Camera 24MP', 'Compact APS-C 24.2MP mirrorless camera with 4K/60fps video, fast eye-tracking autofocus, articulating touch screen, and 16-50mm versatile kit lens.', 52999.00, 59999.00, '/images/products/camera.svg', 'Lumina', 1, FALSE, FALSE, 4.80, 1, TRUE),
('NK-SPK-001', 'BoomBox Mini Bluetooth Speaker', 'Portable IP67 waterproof Bluetooth 5.3 speaker with 360-degree punchy bass, built-in mic, stereo pairing, and 18 hours of outdoor playtime.', 2499.00, 3499.00, '/images/products/speaker.svg', 'SoundPulse', 2, FALSE, TRUE, 4.40, 1, TRUE),
('NK-GAM-001', 'Vortex Pro Wireless Controller', 'Low-latency wireless gaming controller with Hall-effect joysticks, dual-stage haptic triggers, 20-hour battery, and multi-platform PC/mobile support.', 3299.00, 4299.00, '/images/products/controller.svg', 'Vortex', 2, FALSE, FALSE, 4.50, 0, TRUE),
('NK-SHU-001', 'StrideMax Running Shoes', 'Breathable engineered-mesh road running shoes with responsive nitrogen foam cushioning, carbon heel stabilizer, and high-grip rubber outsole.', 4299.00, 5999.00, '/images/products/shoes.svg', 'StrideMax', 3, TRUE, TRUE, 4.60, 1, TRUE),
('NK-JKT-001', 'UrbanShield All-Weather Jacket', 'Water-repellent windproof shell jacket crafted from recycled technical fabric with breathable lining, sealed zippers, and hidden travel pockets.', 3499.00, 4999.00, '/images/products/jacket.svg', 'UrbanCraft', 3, FALSE, FALSE, 4.30, 0, TRUE),
('NK-BAG-001', 'NomadPack 28L Laptop Backpack', 'Anti-theft commuter backpack with padded 16-inch laptop vault, USB pass-through port, luggage strap, and water-resistant ballistic nylon body.', 2199.00, 2999.00, '/images/products/backpack.svg', 'NomadPack', 3, TRUE, FALSE, 4.60, 1, TRUE),
('NK-COF-001', 'BrewMaster Smart Coffee Maker', 'Programmable stainless-steel drip coffee maker with thermal carafe, precision bloom cycle, reusable gold mesh filter, and keep-warm control.', 5499.00, 7299.00, '/images/products/coffee-maker.svg', 'BrewMaster', 4, FALSE, TRUE, 4.50, 0, TRUE),
('NK-LMP-001', 'HaloGlow LED Desk Lamp', 'Minimalist architect LED desk lamp with stepless dimming, 3 color temperature modes, glare-free diffuser, and integrated wireless phone charger base.', 1899.00, 2699.00, '/images/products/desk-lamp.svg', 'HaloGlow', 4, FALSE, FALSE, 4.40, 0, TRUE),
('NK-AIR-001', 'PureAir H13 HEPA Air Purifier', 'Quiet 3-stage True HEPA H13 air purifier covering up to 450 sq ft with real-time PM2.5 LED ring, auto mode, and whisper-quiet sleep timer.', 8999.00, 11999.00, '/images/products/air-purifier.svg', 'PureAir', 4, FALSE, FALSE, 4.70, 0, TRUE),
('NK-WAT-001', 'PulseFit Pro Smartwatch', 'AMOLED GPS fitness smartwatch featuring continuous heart-rate, SpO2, sleep staging, 100+ workout modes, Bluetooth calling, and 10-day battery life.', 6999.00, 9999.00, '/images/products/smartwatch.svg', 'PulseFit', 5, TRUE, TRUE, 4.60, 1, TRUE),
('NK-CHR-001', 'ErgoCurve Mesh Office Chair', 'Breathable Korean mesh ergonomic chair with adaptive lumbar support, 3D armrests, synchronous tilt recline, and heavy-duty aluminum base.', 12499.00, 16999.00, '/images/products/chair.svg', 'ErgoCurve', 6, FALSE, FALSE, 4.70, 0, TRUE);

-- Populate inventory for every product
INSERT IGNORE INTO inventory (product_id, quantity_available, reserved_quantity, reorder_level)
SELECT id,
       CASE sku
           WHEN 'NK-LAP-001' THEN 25
           WHEN 'NK-AUD-001' THEN 40
           WHEN 'NK-ACC-001' THEN 60
           WHEN 'NK-PHN-001' THEN 30
           WHEN 'NK-KEY-001' THEN 35
           WHEN 'NK-MON-001' THEN 18
           WHEN 'NK-TAB-001' THEN 22
           WHEN 'NK-CAM-001' THEN 10
           WHEN 'NK-SPK-001' THEN 45
           WHEN 'NK-GAM-001' THEN 28
           WHEN 'NK-SHU-001' THEN 50
           WHEN 'NK-JKT-001' THEN 32
           WHEN 'NK-BAG-001' THEN 42
           WHEN 'NK-COF-001' THEN 16
           WHEN 'NK-LMP-001' THEN 55
           WHEN 'NK-AIR-001' THEN 14
           WHEN 'NK-WAT-001' THEN 38
           WHEN 'NK-CHR-001' THEN 12
           ELSE 20
       END,
       0,
       5
FROM products;
