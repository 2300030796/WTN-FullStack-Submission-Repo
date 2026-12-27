# NovaKart — Online Shopping & E-Commerce Platform

A complete, fully functional full-stack **Online Shopping and E-Commerce Platform** built with **React.js**, **Spring Boot 3 (Java 21)**, **Spring Security JWT**, **Spring Data JPA / Hibernate**, **MySQL 8**, and **optional Apache Kafka** event streaming.

Designed with a **7-module modular microservices architecture**, real database persistence across **15 relational tables**, transactional checkout with pessimistic-lock inventory safety, simulated payment gateway (UPI / Card / COD), 6-stage visual order tracking, customer reviews, wishlist, and a full Admin Dashboard.

---

## 1. Key Features & Functional Modules

1. **Customer Registration & Login (AuthService)**
   - BCrypt password hashing, JWT authentication, role-based authorization (`ROLE_CUSTOMER`, `ROLE_ADMIN`), protected routes, profile management, and saved shipping addresses.
2. **Product & Category Management (ProductService)**
   - Browse 18 seeded products across 6 categories with custom local product artwork (works 100% offline).
   - Admin can create, edit, and deactivate products and manage categories.
3. **Product Search & Filtering**
   - Live keyword search (name, brand, description), category filter, min/max price range, featured/trending toggles, and sorting (Price Low–High, High–Low, Rating, Newest).
4. **Persistent Shopping Cart (CartService)**
   - Add, update quantity, remove items, automatic subtotal, 5% GST, free shipping threshold (₹999), persisted in MySQL.
5. **Wishlist**
   - Save favorite products, remove from wishlist, and one-click Move to Cart.
6. **Order Placement & Orchestration (OrderService)**
   - Unique order numbers (`NK-YYYYMMDD-XXXXXX`), shipping address capture/selection, order history, and eligible order cancellation with automatic stock restoration.
7. **Simulated Payment Gateway (PaymentService)**
   - Supports **UPI**, **Card (Simulated)**, and **Cash on Delivery (COD)**.
   - Never collects or stores real card numbers/CVVs.
   - Includes a **Simulate Payment Failure** test checkbox proving failed payments never confirm orders, clear the cart, or reduce stock.
8. **Concurrency-Safe Inventory Management (InventoryService)**
   - Tracks real-time stock per product with `PESSIMISTIC_WRITE` (`SELECT ... FOR UPDATE`) locking and DB `CHECK (quantity_available >= 0)` constraint.
   - Admin can monitor low-stock alerts and update inventory.
9. **6-Stage Order Tracking & Reviews (DeliveryService)**
   - Generates unique tracking IDs (`NK-TRK-XXXXXXXX`).
   - Visual stepper tracking:
     1. Order Placed → 2. Payment Confirmed → 3. Processing → 4. Shipped → 5. Out for Delivery → 6. Delivered
   - Admin can update delivery stage, location, and notes; customers immediately see the updated timeline.
   - Customers can submit star ratings (1–5) and reviews.

---

## 2. Technologies Used

- **Frontend**: React 18, Vite 5, Tailwind CSS 3, React Router DOM 6, Axios, Lucide Icons, React Hot Toast
- **Backend**: Java 21, Spring Boot 3.3.5, Spring Web, Spring Security, JWT (`jjwt 0.11.5`), Spring Data JPA, Hibernate, Bean Validation, SpringDoc OpenAPI / Swagger UI, SLF4J/Logback, Spring Kafka
- **Database**: MySQL 8.0 (`ecommerce_db` with 15 normalized relational tables)
- **Testing**: JUnit 5, Mockito
- **Infrastructure (Optional)**: Docker Compose with MySQL 8 and Apache Kafka (KRaft mode)

---

## 3. Project Structure

```
ecommerce-platform/
├── frontend/                   # React.js + Vite + Tailwind CSS application
│   ├── public/images/products/ # 18 offline-safe studio product SVG illustrations
│   └── src/
│       ├── api/                # Centralized Axios client & service wrappers
│       ├── components/         # Navbar, Footer, ProductCard, DeliveryTracker, etc.
│       ├── context/            # AuthContext & CartContext
│       └── pages/              # All 13 complete e-commerce pages
├── backend/                    # Multi-module Maven backend (Java 21)
│   ├── pom.xml                 # Reactor parent POM
│   ├── common-core/            # Entities, DTOs, exceptions, JWT, DomainEventPublisher
│   ├── auth-service/           # Auth, JWT, profile, addresses
│   ├── product-service/        # Products, categories, search, reviews, wishlist
│   ├── inventory-service/      # Stock tracking & pessimistic locking
│   ├── cart-service/           # Persistent shopping cart
│   ├── payment-service/        # Simulated UPI/Card/COD gateway
│   ├── delivery-service/       # Tracking IDs & 6-stage lifecycle
│   ├── order-service/          # Checkout orchestration & admin dashboard
│   └── ecommerce-api-app/      # Unified runnable Spring Boot host (Port 8080)
├── database/
│   ├── schema.sql              # Full MySQL 8 DDL (15 tables, PKs, FKs, constraints)
│   └── sample-data.sql         # Seed categories, products, and inventory
├── documentation/
│   ├── PROJECT_ARCHITECTURE.md
│   └── API_DOCUMENTATION.md
├── scripts/
│   ├── start-backend.bat
│   ├── start-frontend.bat
│   └── start-all.bat
├── docker-compose.yml          # Optional MySQL + Apache Kafka (KRaft)
└── README.md
```

---

## 4. Software Prerequisites

- **Java JDK 21** (`java -version`)
- **Apache Maven 3.9+** (`mvn -version`)
- **Node.js 18+** & **npm** (`node -v`, `npm -v`)
- **MySQL Server 8.0+** running on `localhost:3306`

---

## 5. Default Login Credentials

| Role | Email | Password |
|---|---|---|
| **Admin** | `admin@novakart.com` | `Admin@123` |
| **Demo Customer** | `priya@novakart.com` | `Customer@123` |

*(You can also register new customer accounts directly on the Sign Up page!)*

---

## 6. Database Setup (Windows)

The backend automatically creates `ecommerce_db` if it doesn't exist and runs an **idempotent `DataInitializer`** on startup (roles, users with BCrypt hashes, 6 categories, 18 products, inventory, and sample reviews).

To initialize explicitly using the SQL scripts:

```powershell
# Open PowerShell and run:
Get-Content .\database\schema.sql -Raw | mysql -u root -proot
Get-Content .\database\sample-data.sql -Raw | mysql -u root -proot
```

### Configuring Database Credentials
Default local config in `backend/ecommerce-api-app/src/main/resources/application.yml`:
```yaml
spring:
  datasource:
    url: ${DB_URL:jdbc:mysql://localhost:3306/ecommerce_db?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC}
    username: ${DB_USERNAME:root}
    password: ${DB_PASSWORD:root}
```
Override using environment variables (`DB_URL`, `DB_USERNAME`, `DB_PASSWORD`) without editing source files.

---

## 7. Running the Application on Windows

### Option A: One-Click Batch Scripts
Double-click `scripts\start-all.bat` (or run `start-backend.bat` and `start-frontend.bat` separately).

### Option B: Manual Terminal Commands

**Terminal 1 — Start Spring Boot Backend (Port 8080):**
```powershell
cd ecommerce-platform\backend
mvn clean package
java -jar ecommerce-api-app\target\novakart-backend.jar
```
*(Or during development: `mvn -pl ecommerce-api-app spring-boot:run`)*

**Terminal 2 — Start React Frontend (Port 5173):**
```powershell
cd ecommerce-platform\frontend
npm install
npm run dev
```

### Option C: Running Unit Tests
```powershell
cd ecommerce-platform\backend
mvn test
```

### Option D: Optional Apache Kafka Mode (Docker Compose)
By default, `app.kafka.enabled=false` uses Spring's built-in asynchronous events so you can run locally without Docker. To enable live Apache Kafka:
```powershell
cd ecommerce-platform
docker compose up -d kafka
java -jar backend\ecommerce-api-app\target\novakart-backend.jar --app.kafka.enabled=true
```

---

## 8. Accessing the Application

- **Web Frontend**: http://localhost:5173
- **Backend REST API**: http://localhost:8080/api
- **Health Check**: http://localhost:8080/api/health
- **Swagger / OpenAPI UI**: http://localhost:8080/swagger-ui.html

---

## 9. How to Test the Complete 3-Product Purchase Scenario

1. Open http://localhost:5173 and click **Login** → **Demo Customer** (or register a new account).
2. Add these 3 products to your cart:
   - **NovaBook Pro 15 Laptop** (₹64,999)
   - **SoundPulse ANC Headphones** (₹4,999)
   - **GlidePro Wireless Mouse** (₹1,299)
3. Open **Cart** → verify all 3 products, subtotal (₹71,297), 5% GST (₹3,564.85), Free shipping, and payable total (₹74,861.85).
4. Click **Proceed to Checkout**.
   - *(Optional)* Check **Simulate Payment Failure** first to verify payment failure shows a decline screen, preserves your cart, and does **not** deduct stock!
5. Select **UPI** (or Card / COD), uncheck failure mode, and click **Pay & Place Order**.
6. View the **Order Confirmation** page with unique **Order Number**, **Transaction ID**, and **Tracking ID**.
7. Click **Track Order** to view the visual 6-stage progress tracker.
8. Log out and sign in as **Admin** (`admin@novakart.com` / `Admin@123`).
9. Open **Admin Dashboard → Orders & Delivery** and advance the order to **Shipped** or **Out for Delivery** (and check **Inventory** to verify stock decreased by 1 for each product).
10. Return to the customer view / tracking page and see the live updated delivery stage!

---

## 10. Common Errors & Solutions

| Issue | Solution |
|---|---|
| `Communications link failure` / MySQL error | Ensure MySQL 8 service is running on `localhost:3306` and `root`/`root` credentials match. |
| `Port 8080 already in use` | Stop the existing process or pass `--server.port=8081` (and update `VITE_API_BASE_URL`). |
| `mvn` not recognized | Add Maven `bin/` directory to Windows `PATH` and verify `JAVA_HOME` points to JDK 21. |
| Frontend cannot reach backend (CORS/Network) | Confirm backend is running on `http://localhost:8080/api/health` and frontend runs on `http://localhost:5173`. |
| `401 Unauthorized` on protected routes | Token may have expired or cleared; log in again from `/login`. |
