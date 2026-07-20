# Mohammad Ali Store - Quick Reference

## ?? Quick Commands

### Start Application
\\\powershell
mvn spring-boot:run
\\\

### Build Project
\\\powershell
mvn clean install
\\\# Continue QUICK_REFERENCE.md
Add-Content -Path "QUICK_REFERENCE.md" -Value @"

### Run Tests
\\\powershell
mvn test
\\\

### Check Dependencies
\\\powershell
mvn dependency:tree
\\\

---

## ?? Database Quick Queries

### Check Seed Data
\\\sql
USE store;

-- Count all records
SELECT 'users' AS table_name, COUNT(*) AS count FROM users
UNION ALL
SELECT 'categories', COUNT(*) FROM categories
UNION ALL
SELECT 'providers', COUNT(*) FROM providers
UNION ALL
SELECT 'products', COUNT(*) FROM products
UNION ALL
SELECT 'addresses', COUNT(*) FROM addresses
UNION ALL
SELECT 'orders', COUNT(*) FROM orders
UNION ALL
SELECT 'order_items', COUNT(*) FROM order_items
UNION ALL
SELECT 'wishlist', COUNT(*) FROM wishlist
UNION ALL
SELECT 'product_images', COUNT(*) FROM product_images;
\\\

### Check Flyway Status
\\\sql
SELECT installed_rank, version, description, success, installed_on
FROM flyway_schema_history
ORDER BY installed_rank;
\\\

### View Product Catalog
\\\sql
SELECT 
    p.id,
    p.name,
    p.price,
    p.stock_quantity,
    c.name AS category,
    pr.business_name AS provider,
    p.is_active,
    p.is_featured
FROM products p
JOIN categories c ON p.category_id = c.id
JOIN providers pr ON p.provider_id = pr.id
WHERE p.is_deleted = FALSE
ORDER BY p.created_at DESC;
\\\

### View Orders Summary
\\\sql
SELECT 
    o.order_number,
    u.email AS customer,
    o.order_status,
    o.payment_status,
    o.total_amount,
    COUNT(oi.id) AS items_count,
    o.created_at
FROM orders o
JOIN users u ON o.user_id = u.id
LEFT JOIN order_items oi ON o.id = oi.order_id
GROUP BY o.id
ORDER BY o.created_at DESC;
\\\

### Revenue Statistics
\\\sql
-- Total revenue
SELECT SUM(total_amount) AS total_revenue
FROM orders
WHERE payment_status = 'PAID';

-- Revenue by provider
SELECT 
    pr.business_name,
    COUNT(DISTINCT o.id) AS order_count,
    SUM(oi.total_price) AS revenue
FROM providers pr
JOIN order_items oi ON pr.id = oi.provider_id
JOIN orders o ON oi.order_id = o.id
WHERE o.payment_status = 'PAID'
GROUP BY pr.id
ORDER BY revenue DESC;

-- Orders by status
SELECT 
    order_status,
    COUNT(*) AS count,
    SUM(total_amount) AS total_value
FROM orders
GROUP BY order_status;
\\\

---

## ?? Test Credentials

| Role | Email | Password | Use Case |
|------|-------|----------|----------|
| Super Admin | superadmin@store.com | Password123! | Full system access |
| Admin | admin@store.com | Password123! | Manage catalog & users |
| Provider 1 | provider1@techgear.com | Password123! | Electronics seller |
| Provider 2 | provider2@fashionhub.com | Password123! | Fashion seller |
| Provider 3 | provider3@homegoods.com | Password123! | Home goods seller |
| Customer 1 | customer1@email.com | Password123! | Regular buyer |
| Customer 2 | customer2@email.com | Password123! | Regular buyer |

---

## ?? Service Layer Quick Reference

### UserService Methods
\\\java
// Registration & Authentication
userService.registerUser(request)
userService.authenticateUser(loginRequest)

// User Management
userService.getUserById(userId)
userService.getUserByEmail(email)
userService.getAllUsers(pageable)
userService.getUsersByRole(Role.PROVIDER, pageable)
userService.searchUsers(searchTerm, pageable)
userService.updateUser(userId, request)

// Account Management
userService.activateUser(userId)
userService.deactivateUser(userId)
userService.getUserCountByRole(Role.USER)
userService.emailExists(email)
\\\

### CategoryService Methods
\\\java
// Category CRUD
categoryService.createCategory(request)
categoryService.getCategoryById(id)
categoryService.getCategoryBySlug(slug)
categoryService.getAllCategories(pageable)
categoryService.getActiveCategories(pageable)
categoryService.updateCategory(id, request)
categoryService.deleteCategory(id)

// Hierarchy Management
categoryService.getRootCategories()
categoryService.getChildCategories(parentId)

// Search & Utilities
categoryService.searchCategories(name, pageable)
categoryService.slugExists(slug)
\\\

### ProviderService Methods
\\\java
// Provider Registration
providerService.registerProvider(request)

// Provider Management
providerService.getProviderById(id)
providerService.getProviderByUserId(userId)
providerService.getAllProviders(pageable)
providerService.getVerifiedProviders(pageable)
providerService.searchProviders(businessName, pageable)
providerService.updateProvider(id, request)

// Admin Operations
providerService.verifyProvider(id)
providerService.unverifyProvider(id)
providerService.updateCommissionRate(id, rate)

// Utilities
providerService.isProvider(userId)
providerService.getProviderCount(true) // verified count
\\\

### ProductService Methods
\\\java
// Product CRUD
productService.createProduct(request, providerId)
productService.getProductById(id)
productService.getProductBySlug(slug)
productService.updateProduct(id, request, providerId)
productService.deleteProduct(id, providerId)

// Product Listing
productService.getAllProducts(pageable)
productService.getProductsByCategory(categoryId, pageable)
productService.getProductsByProvider(providerId, pageable)
productService.getFeaturedProducts(pageable)
productService.searchProducts(searchTerm, pageable)
productService.getProductsByPriceRange(min, max, pageable)

// Inventory Management
productService.getLowStockProducts(providerId)
productService.updateStock(productId, quantity, providerId)
productService.activateProduct(productId, providerId)
productService.deactivateProduct(productId, providerId)

// Admin Operations
productService.toggleFeaturedStatus(productId, isFeatured)

// Utilities
productService.getProductCountByProvider(providerId)
productService.getProductCountByCategory(categoryId)
productService.skuExists(sku)
\\\

### AddressService Methods
\\\java
// Address CRUD
addressService.createAddress(request, userId)
addressService.getAddressById(addressId, userId)
addressService.getUserAddresses(userId)
addressService.getUserAddressesByType(userId, AddressType.SHIPPING)
addressService.updateAddress(addressId, request, userId)
addressService.deleteAddress(addressId, userId)

// Default Management
addressService.getDefaultAddress(userId, AddressType.SHIPPING)
addressService.getAnyDefaultAddress(userId)
addressService.setDefaultAddress(addressId, userId)

// Utilities
addressService.getAddressCount(userId)
addressService.hasAddresses(userId)
\\\

### WishlistService Methods
\\\java
// Wishlist Operations
wishlistService.addToWishlist(productId, userId)
wishlistService.removeFromWishlist(productId, userId)
wishlistService.toggleWishlist(productId, userId)

// Wishlist Retrieval
wishlistService.getUserWishlist(userId, pageable)
wishlistService.getUserWishlistList(userId)
wishlistService.isInWishlist(productId, userId)

// Wishlist Management
wishlistService.clearWishlist(userId)
wishlistService.getWishlistCount(userId)

// Analytics
wishlistService.getProductWishlisters(productId)
wishlistService.getMostWishlistedProducts(limit)
\\\

### OrderService Methods
\\\java
// Order Creation
orderService.createOrder(request, userId)

// Order Retrieval
orderService.getOrderById(orderId, userId)
orderService.getOrderByOrderNumber(orderNumber, userId)
orderService.getUserOrders(userId, pageable)
orderService.getUserOrdersByStatus(userId, OrderStatus.PENDING, pageable)
orderService.getAllOrders(pageable) // Admin
orderService.getOrdersByStatus(OrderStatus.PROCESSING, pageable) // Admin
orderService.getProviderOrders(providerId, pageable)

// Order Management
orderService.updateOrderStatus(orderId, OrderStatus.SHIPPED)
orderService.updatePaymentStatus(orderId, PaymentStatus.PAID)
orderService.cancelOrder(orderId, userId)

// Analytics
orderService.calculateTotalRevenue()
orderService.calculateRevenueByDateRange(startDate, endDate)
orderService.getOrderCount(OrderStatus.DELIVERED)
orderService.getUserOrderCount(userId)
\\\

---

## ??? Project Structure Paths

### Configuration
\\\
src/main/java/com/store/config/
+-- JpaAuditingConfig.java        # JPA auditing
+-- SecurityConfig.java            # PasswordEncoder bean
\\\

### Domain Layer
\\\
src/main/java/com/store/domain/
+-- entity/                        # 9 JPA entities
+-- enums/                         # 4 enums
+-- repository/                    # 9 repositories
\\\

### Application Layer
\\\
src/main/java/com/store/application/
+-- dto/
¦   +-- request/                   # 8 request DTOs
¦   +-- response/                  # 13 response DTOs
+-- mapper/                        # 9 MapStruct mappers
+-- service/                       # 7 service classes
\\\

### Common Layer
\\\
src/main/java/com/store/common/
+-- constants/
¦   +-- AppConstants.java          # Application constants
+-- exception/                     # 6 custom exceptions
\\\

---

## ?? Application Properties Reference

### Server Configuration
\\\properties
server.port=8082
\\\

### Database Configuration
\\\properties
spring.datasource.url=jdbc:mysql://localhost:3306/store?createDatabaseIfNotExist=true
spring.datasource.username=root
spring.datasource.password=
spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver
\\\

### JPA Configuration
\\\properties
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.MySQL8Dialect
spring.jpa.properties.hibernate.format_sql=true
\\\

### Flyway Configuration
\\\properties
spring.flyway.enabled=true
spring.flyway.locations=classpath:db/migration
spring.flyway.baseline-on-migrate=true
\\\

### DevTools Configuration
\\\properties
spring.devtools.restart.enabled=true
spring.devtools.restart.poll-interval=1000
spring.devtools.restart.quiet-period=400
spring.devtools.livereload.enabled=true
\\\

---

## ?? Maven Dependencies Summary

| Dependency | Version | Purpose |
|------------|---------|---------|
| Spring Boot | 3.3.5 | Framework |
| Spring Data JPA | - | Database access |
| Spring Validation | - | Bean validation |
| MySQL Connector | - | Database driver |
| Flyway | - | Database migrations |
| Lombok | 1.18.30 | Boilerplate reduction |
| MapStruct | 1.5.5 | DTO mapping |
| Jackson | - | JSON serialization |
| DevTools | - | Development tools |

---

## ?? Design Patterns Used

| Pattern | Implementation | Example |
|---------|---------------|---------|
| Repository | Spring Data JPA | UserRepository extends JpaRepository |
| Service Layer | @Service classes | UserService, ProductService |
| DTO | Request/Response objects | UserRequest, UserResponse |
| Mapper | MapStruct interfaces | UserMapper |
| Builder | Lombok @Builder | User.builder().email(...).build() |
| Soft Delete | isDeleted flag | Product.isDeleted = true |
| Auditing | BaseEntity timestamps | created_at, updated_at |
| Pagination | Pageable + Page | Page<Product> findAll(Pageable) |

---

## ?? Order Status Workflow

\\\
PENDING ? CONFIRMED ? PROCESSING ? SHIPPED ? DELIVERED
           ?             ?            ?
        CANCELLED    CANCELLED    (Cannot cancel after shipped)
\\\

**Valid Transitions:**
- PENDING ? CONFIRMED, CANCELLED
- CONFIRMED ? PROCESSING, CANCELLED
- PROCESSING ? SHIPPED, CANCELLED
- SHIPPED ? DELIVERED
- DELIVERED, CANCELLED, REFUNDED ? (Terminal states)

---

## ?? Order Financial Calculation

\\\
Subtotal = Sum of all (item.unitPrice × item.quantity)
Tax = Subtotal × 8% (TAX_RATE)
Shipping = .99 (or  if subtotal >= )
Discount = Applied discount amount
Total = Subtotal + Tax + Shipping - Discount
\\\

---

## ?? Common Queries

### Find Active Products
\\\java
productService.getAllProducts(
    PageRequest.of(0, 10, Sort.by("createdAt").descending())
);
\\\

### Search Products
\\\java
productService.searchProducts(
    "laptop",
    PageRequest.of(0, 10)
);
\\\

### Get Low Stock Products
\\\java
List<ProductResponse> lowStock = productService.getLowStockProducts(providerId);
\\\

### Create Order
\\\java
OrderRequest request = OrderRequest.builder()
    .shippingAddressId(1L)
    .items(List.of(
        new OrderItemRequest(productId1, 2),
        new OrderItemRequest(productId2, 1)
    ))
    .paymentMethod("Credit Card")
    .build();

OrderResponse order = orderService.createOrder(request, userId);
\\\

---

## ?? Troubleshooting

### Application won't start
1. Check MySQL is running: \Get-Service MySQL*\
2. Verify database exists: \SHOW DATABASES LIKE 'store';\
3. Check port 8082 is free: \
etstat -ano | findstr :8082\

### Flyway migration failed
\\\sql
-- Drop and recreate database
DROP DATABASE IF EXISTS store;
CREATE DATABASE store;
\\\
Then restart application.

### Compilation errors
\\\powershell
# Clean and rebuild
mvn clean install -U
\\\

### MapStruct not generating implementations
\\\powershell
# Force rebuild
mvn clean compile
\\\

---

## ?? Useful Links

- Spring# Continue QUICK_REFERENCE.md
Add-Content -Path "QUICK_REFERENCE.md" -Value @"
 Boot Docs: https://docs.spring.io/spring-boot/docs/3.3.5/reference/html/
- Spring Data JPA: https://docs.spring.io/spring-data/jpa/docs/current/reference/html/
- MapStruct: https://mapstruct.org/documentation/stable/reference/html/
- Flyway: https://flywaydb.org/documentation/
- Lombok: https://projectlombok.org/features/

---

**Quick Reference Complete!** ??
