# NovaKart E-Commerce Platform — Project Architecture

## 1. Architectural Overview

NovaKart follows a **Modular Microservices Architecture** using a **Maven Multi-Module Reactor** in Java 21 / Spring Boot 3.3.5. Each of the seven business services is isolated in its own Maven module with dedicated controllers, services, DTOs, and repositories, backed by a shared `common-core` library and assembled into a unified runnable gateway (`ecommerce-api-app`) on port `8080`.

```
                         ┌──────────────────────────────────────────┐
                         │        React.js Frontend (Vite)          │
                         │  Tailwind CSS · React Router · Axios     │
                         │         http://localhost:5173            │
                         └────────────────────┬─────────────────────┘
                                              │ REST / JSON + JWT Bearer
                                              ▼
                         ┌──────────────────────────────────────────┐
                         │     ecommerce-api-app (Port 8080)        │
                         │  Spring Security · JWT Filter · CORS     │
                         │     Swagger / OpenAPI 3 · Exception      │
                         └────────────────────┬─────────────────────┘
                                              │
        ┌───────────────┬───────────────┬─────┴───────┬───────────────┬───────────────┐
        ▼               ▼               ▼             ▼               ▼               ▼
 ┌─────────────┐ ┌─────────────┐ ┌─────────────┐ ┌──────────┐ ┌──────────────┐ ┌──────────────┐
 │ auth-service│ │product-svc  │ │ cart-service│ │payment-  │ │inventory-svc │ │delivery-svc  │
 │             │ │(+wishlist,  │ │             │ │service   │ │(Pessimistic  │ │(6-Stage      │
 │JWT, BCrypt, │ │ reviews,    │ │Persistent   │ │UPI/Card/ │ │write lock    │ │Tracking &    │
 │Roles, Addr  │ │ categories) │ │MySQL Cart   │ │COD Sim   │ │stock safety) │ │Stage History)│
 └──────┬──────┘ └──────┬──────┘ └──────┬──────┘ └────┬─────┘ └──────┬───────┘ └──────┬───────┘
        └───────────────┴───────────────┴──────┬──────┴──────────────┴────────────────┘
                                               ▼
                                     ┌──────────────────┐
                                     │  order-service   │
                                     │Checkout Saga /   │
                                     │Dashboard KPIs    │
                                     └────────┬─────────┘
                                              │
                    ┌─────────────────────────┴──────────────────────────┐
                    ▼                                                    ▼
         ┌─────────────────────┐                              ┌─────────────────────┐
         │    MySQL 8.0 DB     │                              │  Event Streaming    │
         │    ecommerce_db     │                              │Spring Async Events  │
         │  (15 relational     │                              │+ Optional Apache    │
         │   tables + FKs)     │                              │  Kafka (KRaft)      │
         └─────────────────────┘                              └─────────────────────┘
```

## 2. Maven Module Responsibilities

| Module | Package | Responsibility |
|---|---|---|
| `common-core` | `com.ecommerce.common` | Shared JPA entities (15 tables), enums, exceptions, `GlobalExceptionHandler`, JWT provider & filter, `ApiResponse`, `DomainEventPublisher` (Spring + Kafka) |
| `auth-service` | `com.ecommerce.auth` | Registration, login, BCrypt hashing, JWT generation, role-based access (`ROLE_CUSTOMER`, `ROLE_ADMIN`), profile & addresses |
| `product-service` | `com.ecommerce.product` | Product CRUD, categories, dynamic JPA Specification search/filter/sort, customer ratings/reviews, wishlist |
| `inventory-service` | `com.ecommerce.inventory` | Real-time stock tracking, availability validation, `PESSIMISTIC_WRITE` (`SELECT ... FOR UPDATE`) stock deduction & restoration, admin updates |
| `cart-service` | `com.ecommerce.cart` | Persistent MySQL shopping cart, add/update/remove/clear, automatic subtotal, GST (5%), shipping fee calculation |
| `payment-service` | `com.ecommerce.payment` | Simulated payment gateway (UPI, Card, COD), unique transaction IDs, success/failure handling, refunds (never stores real card credentials) |
| `delivery-service` | `com.ecommerce.delivery` | Unique tracking ID generation (`NK-TRK-XXXXXXXX`), 6-stage lifecycle tracker with JSON history log, admin stage updates |
| `order-service` | `com.ecommerce.order` | Transactional checkout orchestration, order history, cancellation with stock restoration, Admin Dashboard analytics |
| `ecommerce-api-app` | `com.ecommerce.app` | Runnable host app, Spring Security config, OpenAPI config, idempotent `DataInitializer`, optional Kafka consumers |

## 3. End-to-End Checkout & Failure Safety Flow

1. Validate shopping cart is non-empty.
2. Validate stock availability for every cart item via `InventoryService`.
3. Create `Order` and `OrderItem` snapshot records in `PAYMENT_PENDING` state.
4. Process simulated payment via `PaymentService`.
   - **Failure path**: Order marked `PAYMENT_FAILED`, payment marked `FAILED`, **no stock deducted**, **cart preserved**, **no delivery record created**.
   - **Success / COD path**:
     - Lock each product's inventory row (`PESSIMISTIC_WRITE`) and deduct quantity (DB `CHECK (quantity_available >= 0)` also protects integrity).
     - Update order to `CONFIRMED`.
     - Create `Delivery` record with unique tracking ID (`PAYMENT_CONFIRMED` for paid online orders, `ORDER_PLACED` for COD).
     - Clear customer's shopping cart.
     - Publish `OrderCreatedEvent` via `DomainEventPublisher` (Spring events + Kafka when `app.kafka.enabled=true`).

## 4. Database Schema (15 Tables)

`roles`, `users`, `addresses`, `categories`, `products`, `inventory`, `cart`, `cart_items`, `wishlist`, `wishlist_items`, `orders`, `order_items`, `payments`, `deliveries`, `reviews`.

## 5. Dual-Mode Asynchronous Event Architecture

- **Default Local Mode (`app.kafka.enabled=false`)**: Uses Spring's `ApplicationEventPublisher` and `@EventListener` for reliable zero-setup event notifications inside `InventoryService` and `DeliveryService`.
- **Kafka Mode (`app.kafka.enabled=true`)**: Publishes JSON events to Kafka topics `novakart.order.created`, `novakart.payment.succeeded`, and `novakart.delivery.updated`, consumed by `KafkaEventConsumers`.
