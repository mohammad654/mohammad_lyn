# Mohammad Ali Store - Startup Guide

## Prerequisites
- ? Java 23 installed
- ? Maven installed
- ? MySQL 8.x running on localhost:3306
- ? Database named 'store' (auto-created by app)

## Quick Start

### 1. Verify Project Build
\\\powershell
.\verify-build.ps1
\\\

### 2. Start Application
\\\powershell
mvn spring-boot:run
\\\

### 3. Verify Startup
Look for these log messages:
- ? Flyway migrations executed (18 migrations)
- ? HikariPool started
- ? Started MohammadLynApplication in X seconds

### 4. Database Verification
\\\sql
USE store;

-- Check tables
SHOW TABLES;

-- Check seed data
SELECT COUNT(*) FROM users;      -- Should be 10
SELECT COUNT(*) FROM products;   -- Should be 10
SELECT COUNT(*) FROM orders;     -- Should be 10

-- Check Flyway history
SELECT * FROM flyway_schema_history ORDER BY installed_rank;
\\\

## Test Credentials

| Role | Email | Password |
|------|-------|----------|
| Super Admin | superadmin@store.com | Password123! |
| Admin | admin@store.com | Password123! |
| Provider | provider1@techgear.com | Password123! |
| Customer | customer1@email.com | Password123! |

## Service Layer Methods Available

### UserService
- registerUser(request)
- authenticateUser(request)
- getUserById(userId)
- getAllUsers(pageable)
- updateUser(userId, request)
- deactivateUser(userId)

### CategoryService
- createCategory(request)
- getCategoryById(id)
- getAllCategories(pageable)
- getRootCategories()
- getChildCategories(parentId)
- updateCategory(id, request)
- deleteCategory(id)

### ProviderService
- registerProvider(request)
- getProviderById(id)
- getAllProviders(pageable)
- verifyProvider(id)
- updateCommissionRate(id, rate)

### ProductService
- createProduct(request, providerId)
- getProductById(id)
- getProductsByCategory(categoryId, pageable)
- searchProducts(term, pageable)
- updateProduct(id, request, providerId)
- updateStock(id, quantity, providerId)
- deleteProduct(id, providerId)

### AddressService
- createAddress(request, userId)
- getUserAddresses(userId)
- getDefaultAddress(userId, type)
- updateAddress(id, request, userId)
- setDefaultAddress(id, userId)
- deleteAddress(id, userId)

### WishlistService
- addToWishlist(productId, userId)
- removeFromWishlist(productId, userId)
- getUserWishlist(userId, pageable)
- toggleWishlist(productId, userId)
- isInWishlist(productId, userId)

### OrderService
- createOrder(request, userId)
- getOrderById(orderId, userId)
- getUserOrders(userId, pageable)
- updateOrderStatus(orderId, status)
- updatePaymentStatus(orderId, status)
- cancelOrder(orderId, userId)
- calculateTotalRevenue()

## Common Issues

### Issue: Port 8082 already in use
**Solution:** Change port in application.properties or kill the process
\\\powershell
netstat -ano | findstr :8082
taskkill /PID <PID> /F
\\\

### Issue: MySQL connection refused
**Solution:** Ensure MySQL is running
\\\powershell
# Check MySQL status
Get-Service MySQL*

# Start MySQL
Start-Service MySQL80
\\\

### Issue: Flyway validation failed
**Solution:** Drop and recreate database
\\\sql
DROP DATABASE store;
CREATE DATABASE store;
\\\
Then restart application.

## Next Development Steps

1. **REST Controllers** - Expose services via HTTP endpoints
2. **Exception Handling** - @RestControllerAdvice for error responses
3. **Validation** - @Valid annotations in controllers
4. **API Documentation** - Swagger/OpenAPI
5. **JWT Security** - Authentication & authorization
6. **File Upload** - Product image handling
7. **Testing** - Unit & integration tests

## Project Health Checklist

- [ ] Application starts without errors
- [ ] All 18 Flyway migrations applied
- [ ] Seed data loaded (90+ records)
- [ ] MySQL connection pool active
- [ ] DevTools hot reload working
- [ ] Logs show no warnings/errors

## Useful Commands

### Maven
\\\powershell
mvn clean install          # Full build
mvn spring-boot:run        # Start application
mvn test                   # Run tests
mvn dependency:tree        # View dependencies
\\\

### Database
\\\sql
-- View all products
SELECT p.name, c.name AS category, pr.business_name AS provider
FROM products p
JOIN categories c ON p.category_id = c.id
JOIN providers pr ON p.provider_id = pr.id;

-- View order status distribution
SELECT order_status, COUNT(*) FROM orders GROUP BY order_status;

-- View revenue
SELECT SUM(total_amount) FROM orders WHERE payment_status = 'PAID';
\\\

---

**Ready to build REST APIs!** ??
