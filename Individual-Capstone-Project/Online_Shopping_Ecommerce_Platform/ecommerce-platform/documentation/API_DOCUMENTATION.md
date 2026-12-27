# NovaKart E-Commerce Platform — REST API Documentation

**Base URL**: `http://localhost:8080`  
**Interactive Swagger UI**: `http://localhost:8080/swagger-ui.html`  
**OpenAPI JSON Spec**: `http://localhost:8080/v3/api-docs`

All responses wrap data in a consistent JSON envelope:
```json
{
  "success": true,
  "message": "Descriptive message",
  "data": { ... },
  "timestamp": "2026-12-27T11:30:00Z"
}
```

Protected endpoints require header:
```
Authorization: Bearer <JWT_TOKEN>
```

---

## 1. Auth Service (`/api/auth`)

| Method | Endpoint | Auth | Description |
|---|---|---|---|
| POST | `/api/auth/register` | Public | Register a new customer account |
| POST | `/api/auth/login` | Public | Authenticate & receive JWT token |
| GET | `/api/auth/me` | Authenticated | Get current user profile |
| PUT | `/api/auth/me` | Authenticated | Update full name and phone |
| GET | `/api/auth/addresses` | Authenticated | List customer's saved addresses |
| POST | `/api/auth/addresses` | Authenticated | Save a new shipping address |
| DELETE | `/api/auth/addresses/{id}` | Authenticated | Delete a saved address |
| GET | `/api/auth/admin/users` | ADMIN | List all registered users |

## 2. Product, Category, Review & Wishlist (`/api/products`, `/api/categories`, `/api/wishlist`)

| Method | Endpoint | Auth | Description |
|---|---|---|---|
| GET | `/api/products` | Public | Search, filter (`q`, `category`, `categoryId`, `minPrice`, `maxPrice`, `featured`, `trending`), sort (`price_asc`, `price_desc`, `rating`, `newest`) |
| GET | `/api/products/{id}` | Public | Get product details with live stock |
| GET | `/api/products/admin/all` | ADMIN | List all products including inactive |
| POST | `/api/products` | ADMIN | Create product & initialize inventory |
| PUT | `/api/products/{id}` | ADMIN | Update product details & stock |
| DELETE | `/api/products/{id}` | ADMIN | Deactivate (soft-delete) product |
| GET | `/api/products/{id}/reviews` | Public | List customer reviews |
| POST | `/api/products/{id}/reviews` | Authenticated | Submit/update rating (1-5) and review |
| GET | `/api/categories` | Public | List all categories |
| POST | `/api/categories` | ADMIN | Create category |
| PUT | `/api/categories/{id}` | ADMIN | Update category |
| DELETE | `/api/categories/{id}` | ADMIN | Delete category |
| GET | `/api/wishlist` | Authenticated | Get customer's wishlist |
| POST | `/api/wishlist/items/{productId}` | Authenticated | Add product to wishlist |
| DELETE | `/api/wishlist/items/{productId}` | Authenticated | Remove product from wishlist |

## 3. Cart Service (`/api/cart`)

| Method | Endpoint | Auth | Description |
|---|---|---|---|
| GET | `/api/cart` | Authenticated | View cart with subtotal, GST, shipping, total |
| POST | `/api/cart/items` | Authenticated | Add item (`{ productId, quantity }`) |
| PUT | `/api/cart/items/{itemId}` | Authenticated | Update quantity (`{ quantity }`) |
| DELETE | `/api/cart/items/{itemId}` | Authenticated | Remove item from cart |
| DELETE | `/api/cart` | Authenticated | Clear entire cart |

## 4. Order Service (`/api/orders`)

| Method | Endpoint | Auth | Description |
|---|---|---|---|
| POST | `/api/orders/checkout` | Authenticated | Place order with simulated payment (`UPI`, `CARD`, `COD`) |
| GET | `/api/orders/my` | Authenticated | List current customer's order history |
| GET | `/api/orders/{orderId}` | Owner / ADMIN | Get order details |
| POST | `/api/orders/{orderId}/cancel` | Owner / ADMIN | Cancel eligible order & restore stock |
| GET | `/api/orders/admin/all` | ADMIN | List all orders |
| GET | `/api/orders/admin/dashboard` | ADMIN | KPI metrics & recent orders |

## 5. Payment Service (`/api/payments`)

| Method | Endpoint | Auth | Description |
|---|---|---|---|
| GET | `/api/payments/order/{orderId}` | Authenticated | List payment transactions for an order |
| GET | `/api/payments/transaction/{transactionId}` | Authenticated | Lookup transaction details |

## 6. Inventory Service (`/api/inventory`)

| Method | Endpoint | Auth | Description |
|---|---|---|---|
| GET | `/api/inventory/product/{productId}` | Public | Check product stock availability |
| GET | `/api/inventory` | ADMIN | View inventory across all products |
| PUT | `/api/inventory/product/{productId}` | ADMIN | Update stock quantity and reorder level |

## 7. Delivery Service (`/api/deliveries`)

| Method | Endpoint | Auth | Description |
|---|---|---|---|
| GET | `/api/deliveries/track/{trackingId}` | Public | Track order & view 6-stage history |
| GET | `/api/deliveries/order/{orderId}` | Authenticated | Get delivery record for an order |
| GET | `/api/deliveries` | ADMIN | List all deliveries |
| PUT | `/api/deliveries/{trackingId}/stage` | ADMIN | Update stage (`ORDER_PLACED`, `PAYMENT_CONFIRMED`, `PROCESSING`, `SHIPPED`, `OUT_FOR_DELIVERY`, `DELIVERED`) |

## 8. Health Endpoint

| Method | Endpoint | Auth | Description |
|---|---|---|---|
| GET | `/api/health` | Public | Application status check |
