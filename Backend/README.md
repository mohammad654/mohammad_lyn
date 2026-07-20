# Mohammad Ali Store - E-Commerce Platform

## ?? Project Overview
Production-grade e-commerce backend built with Spring Boot 3.3.5, featuring multi-role authentication, wishlist functionality, and comprehensive order management.

---

## ?? Current Status: Phase 2 Complete ?

### ? Completed Steps:
1. **Project Initialization**
   - Spring Boot 3.3.5 application created
   - Maven configuration with all dependencies
   - Main application class configured

2. **Application Configuration**
   - MySQL database connection (database: `store`)
   - Flyway migration setup
   - DevTools hot-reload enabled
   - HikariCP connection pooling configured

3. **Database Schema & Seed Data** ?
   - 9 core tables created with proper relationships
   - 18 Flyway migrations (9 schema + 9 seed data)
   - 90+ seed records across all tables
   - Complete order lifecycle examples

4. **JPA Entities & Enums** ?
   - 9 entity classes with relationships
   - 4 enum types (Role, OrderStatus, PaymentStatus, AddressType)
   - BaseEntity with JPA auditing
   - Proper annotations and constraints

5. **Spring Data JPA Repositories** ?
   - 9 repository interfaces
   - Custom JPQL queries
   - Pagination support
   - Complex filtering methods

6. **DTOs (Data Transfer Objects)** ?
   - 21 DTO classes (8 request, 12 response, 1 utility)
   - Bean validation annotations
   - PageResponse<T> generic wrapper
   - Nested DTO support

7. **MapStruct Mappers** ?
   - 9 mapper interfaces
   - Entity ? DTO conversions
   - @AfterMapping for computed fields
   - Nested mapper composition

8. **Service Layer** ? JUST COMPLETED
   - 7 service classes with business logic
   - Transaction management
   - Custom exception handling
   - Security validations

---

## ??? Project Structure

\\\
C:\Users\mshikhi8\Downloads\mohammad_lyn\
¦
+-- src\
¦   +-- main\
¦   ¦   +-- java\
¦   ¦   ¦   +-- com\store\
¦   ¦   ¦       +-- MohammadLynApplication.java          ?
¦   ¦   ¦       +-- config\                              ?
¦   ¦   ¦       ¦   +-- JpaAuditingConfig.java
¦   ¦   ¦       ¦   +-- SecurityConfig.java
¦   ¦   ¦       +-- domain\                              ?
¦   ¦   ¦       ¦   +-- entity\
¦   ¦   ¦       ¦   ¦   +-- BaseEntity.java
¦   ¦   ¦       ¦   ¦   +-- User.java
¦   ¦   ¦       ¦   ¦   +-- Category.java
¦   ¦   ¦       ¦   ¦   +-- Provider.java
¦   ¦   ¦       ¦   ¦   +-- Product.java
¦   ¦   ¦       ¦   ¦   +-- Address.java
¦   ¦   ¦       ¦   ¦   +-- ProductImage.java
¦   ¦   ¦       ¦   ¦   +-- Order.java
¦   ¦   ¦       ¦   ¦   +-- OrderItem.java
¦   ¦   ¦       ¦   ¦   +-- Wishlist.java
¦   ¦   ¦       ¦   +-- enums\
¦   ¦   ¦       ¦   ¦   +-- Role.java
¦   ¦   ¦       ¦   ¦   +-- OrderStatus.java
¦   ¦   ¦       ¦   ¦   +-- PaymentStatus.java
¦   ¦   ¦       ¦   ¦   +-- AddressType.java
¦   ¦   ¦       ¦   +-- repository\
¦   ¦   ¦       ¦       +-- UserRepository.java
¦   ¦   ¦       ¦       +-- CategoryRepository.java
¦   ¦   ¦       ¦       +-- ProviderRepository.java
¦   ¦   ¦       ¦       +-- ProductRepository.java
¦   ¦   ¦       ¦       +-- AddressRepository.java
¦   ¦   ¦       ¦       +-- ProductImageRepository.java
¦   ¦   ¦       ¦       +-- OrderRepository.java
¦   ¦   ¦       ¦       +-- OrderItemRepository.java
¦   ¦   ¦       ¦       +-- WishlistRepository.java
¦   ¦   ¦       +-- application\                         ?
¦   ¦   ¦       ¦   +-- dto\
¦   ¦   ¦       ¦   ¦   +-- request\
¦   ¦   ¦       ¦   ¦   ¦   +-- UserRegistrationRequest.java
¦   ¦   ¦       ¦   ¦   ¦   +-- UserLoginRequest.java
¦   ¦   ¦       ¦   ¦   ¦   +-- CategoryRequest.java
¦   ¦   ¦       ¦   ¦   ¦   +-- ProviderRegistrationRequest.java
¦   ¦   ¦       ¦   ¦   ¦   +-- ProductRequest.java
¦   ¦   ¦       ¦   ¦   ¦   +-- AddressRequest.java
¦   ¦   ¦       ¦   ¦   ¦   +-- OrderRequest.java
¦   ¦   ¦       ¦   ¦   ¦   +-- WishlistRequest.java
¦   ¦   ¦       ¦   ¦   +-- response\
¦   ¦   ¦       ¦   ¦       +-- UserResponse.java
¦   ¦   ¦       ¦   ¦       +-- CategoryResponse.java
¦   ¦   ¦       ¦   ¦       +-- ProviderSummaryResponse.java
¦   ¦   ¦       ¦   ¦       +-- ProductResponse.java
¦   ¦   ¦       ¦   ¦       +-- ProductImageResponse.java
¦   ¦   ¦       ¦   ¦       +-- AddressResponse.java
¦   ¦   ¦       ¦   ¦       +-- OrderResponse.java
¦   ¦   ¦       ¦   ¦       +-- OrderItemResponse.java
¦   ¦   ¦       ¦   ¦       +-- WishlistResponse.java
¦   ¦   ¦       ¦   ¦       +-- PageResponse.java
¦   ¦   ¦       ¦   +-- mapper\
¦   ¦   ¦       ¦   ¦   +-- UserMapper.java
¦   ¦   ¦       ¦   ¦   +-- CategoryMapper.java
¦   ¦   ¦       ¦   ¦   +-- ProviderMapper.java
¦   ¦   ¦       ¦   ¦   +-- ProductMapper.java
¦   ¦   ¦       ¦   ¦   +-- AddressMapper.java
¦   ¦   ¦       ¦   ¦   +-- ProductImageMapper.java
¦   ¦   ¦       ¦   ¦   +-- OrderMapper.java
¦   ¦   ¦       ¦   ¦   +-- OrderItemMapper.java
¦   ¦   ¦       ¦   ¦   +-- WishlistMapper.java
¦   ¦   ¦       ¦   +-- service\                         ?
¦   ¦   ¦       ¦       +-- UserService.java
¦   ¦   ¦       ¦       +-- CategoryService.java
¦   ¦   ¦       ¦       +-- ProviderService.java
¦   ¦   ¦       ¦       +-- ProductService.java
¦   ¦   ¦       ¦       +-- AddressService.java
¦   ¦   ¦       ¦       +-- WishlistService.java
¦   ¦   ¦       ¦       +-- OrderService.java
¦   ¦   ¦       +-- infrastructure\                      [TODO]
¦   ¦   ¦       ¦   +-- storage\
¦   ¦   ¦       ¦   +-- audit\
¦   ¦   ¦       +-- presentation\                        [TODO: Next step]
¦   ¦   ¦       ¦   +-- controller\
¦   ¦   ¦       ¦   +-- advice\
¦   ¦   ¦       +-- common\                              ?
¦   ¦   ¦           +-- exception\
¦   ¦   ¦           ¦   +-- ResourceNotFoundException.java
¦   ¦   ¦           ¦   +-- DuplicateResourceException.java
¦   ¦   ¦           ¦   +-- ValidationException.java
¦   ¦   ¦           ¦   +-- UnauthorizedException.java
¦   ¦   ¦           ¦   +-- InsufficientStockException.java
¦   ¦   ¦           ¦   +-- BusinessException.java
¦   ¦   ¦           +-- validation\                      [TODO]
¦   ¦   ¦           +-- constants\                       [TODO]
¦   ¦   ¦
¦   ¦   +-- resources\
¦   ¦       +-- application.properties                   ?
¦   ¦       +-- db\
¦   ¦           +-- migration\                           ?
¦   ¦               +-- (V1-V18 SQL files)
¦   ¦
¦   +-- test\
¦       +-- java\
¦           +-- com\store\
¦
+-- Dashboard\                                           ?
+-- pom.xml                                              ?
+-- README.md                                            ?
\\\

---

## ??? Database Schema

### **Tables (9 total):**
1. **users** - Authentication & authorization
2. **categories** - Hierarchical product categories
3. **providers** - Business partner profiles
4. **products** - Product catalog with inventory
5. **addresses** - User shipping/billing addresses
6. **product_images** - Product image gallery
7. **orders** - Order headers with financial data
8. **order_items** - Order line items (immutable snapshots)
9. **wishlist** - User saved products

---

## ?? Architecture Summary

### **Layer Breakdown:**

#### 1. Domain Layer (Entities + Repositories)
- **9 JPA Entities** with proper relationships
- **9 Spring Data Repositories** with custom queries
- Flyway migrations for version control

#### 2. Application Layer (DTOs + Mappers + Services)
- **21 DTOs** (request/response separation)
- **9 MapStruct Mappers** (compile-time code generation)
- **7 Service Classes** with business logic:
  - UserService: Authentication, user management
  - CategoryService: Hierarchical category management
  - ProviderService: Provider registration & verification
  - ProductService: Product catalog & inventory
  - AddressService: Address book management
  - WishlistService: Wishlist operations
  - OrderService: Order processing & lifecycle

#### 3. Configuration Layer
- JPA Auditing (automatic timestamps)
- PasswordEncoder (BCrypt)
- Spring DevTools (hot reload)

#### 4. Exception Handling
- 6 custom exception types
- Domain-specific error messages
- Transaction rollback support

---

## ?? Key Features Implemented

### **User Management**
- ? Registration with password hashing (BCrypt)
- ? Authentication (email + password)
- ? Profile management
- ? Account activation/deactivation
- ? Role-based access (USER, PROVIDER, ADMIN, SUPER_ADMIN)

### **Category Management**
- ? Hierarchical categories (parent-child)
- ? Slug-based URLs
- ? Product count tracking
- ? Circular reference prevention

### **Provider Management**
- ? Combined User + Provider registration
- ? Verification workflow (admin approval)
- ? Commission rate management
- ? Business profile management

### **Product Management**
- ? Provider-owned products
- ? Inventory tracking
- ? Price validation
- ? Featured products
- ? Search & filtering (name, price range, category)
- ? Low stock alerts
- ? Soft delete (preserves order history)

### **Address Management**
- ? Multiple addresses per user
- ? Shipping/Billing differentiation
- ? Default address logic
- ? Auto-reassignment on deletion

### **Wishlist**
- ? Add/remove products
- ? Toggle functionality
- ? Duplicate prevention
- ? Popularity analytics

### **Order Management**
- ? Order creation with stock validation
- ? Automatic stock deduction
- ? Order status workflow (PENDING ? CONFIRMED ? PROCESSING ? SHIPPED ? DELIVERED)
- ? Payment status tracking
- ? Order cancellation with stock restoration
- ? Tax calculation (8%)
- ? Free shipping threshold (\+)
- ? Revenue analytics

---

## ??? Tech Stack

**Backend:**
- Spring Boot 3.3.5
- Spring Data JPA + Hibernate
- MySQL 8.x
- Flyway (Database migrations)
- MapStruct 1.5.5 (DTO mapping)
- Lombok 1.18.30
- BCrypt (Password hashing)

**Build Tools:**
- Maven
- Java 23

**Development:**
- Spring DevTools (Hot reload)
- HikariCP (Connection pooling)
- SLF4J (Logging)

---

## ?? Next Steps (Phase 3)

### **Immediate Next: REST Controllers**
9. **Presentation Layer** - REST API endpoints
   - UserController (auth, profile)
   - CategoryController (CRUD, hierarchy)
   - ProviderController (registration, verification)
   - ProductController (catalog, search, filtering)
   - AddressController (address book)
   - WishlistController (add/remove/list)
   - OrderController (checkout, order history)

10. **Global Exception Handling**
    - @RestControllerAdvice
    - Standardized error responses
    - HTTP status code mapping

11. **Bean Validation**
    - @Valid in controllers
    - Custom validators

12. **API Documentation**
    - Swagger/OpenAPI integration

### **Later Phases:**
- JWT authentication & authorization
- File upload (product images)
- Pagination & sorting
- Production deployment configurations
- Performance optimization
- Unit & integration tests

---

## ?? Service Layer Capabilities

### **Transaction Management**
- @Transactional for data consistency
- Automatic rollback on exceptions
- Read-only optimization

### **Business Validations**
- Email uniqueness
- SKU uniqueness
- Stock availability
- Pricing rules (price > 0, compare price >= price)
- Ownership verification (provider can only modify own products)
- Address limit (max 10 per user)

### **Authorization**
- Ownership checks (users can only access own resources)
- Role-based operations (admin-only features)
- Provider verification requirements

### **Financial Calculations**
- Subtotal = sum of all item totals
- Tax = subtotal * 8%
- Shipping = \.99 (free if subtotal >= \)
- Total = subtotal + tax + shipping - discount

### **Inventory Management**
- Stock deduction on order creation
- Stock restoration on order cancellation
- Low stock alerts (quantity <= threshold)

---

## ?? Security Features

- BCrypt password hashing (10 rounds)
- Password confirmation validation
- Soft delete (prevents data loss)
- Ownership validation on all operations
- Provider verification requirement
- Account activation status checks

---

## ?? Database Seed Data

| Table | Rows | Description |
|-------|------|-------------|
| users | 10 | 1 Super Admin, 1 Admin, 3 Providers, 5 Customers |
| categories | 10 | 4 parent + 6 child categories |
| providers | 3 | All verified businesses |
| products | 10 | Diverse catalog across all categories |
| addresses | 10 | 2 addresses per customer (shipping + billing) |
| orders | 10 | Mixed statuses (pending, shipped, delivered, cancelled) |
| order_items | 13 | Line items for all orders |
| wishlist | 10 | 2 saved items per customer |
| product_images | 10 | 1 primary image per product |

**Test Credentials:**
- All users: password = `Password123!` (BCrypt hashed)
- Super Admin: superadmin@store.com
- Admin: admin@store.com
- Provider: provider1@techgear.com
- Customer: customer1@email.com

---

## ?? License# Continue README.md
Add-Content -Path "README.md" -Value @"
Proprietary - Mohammad Ali Store © 2024

---

**Last Updated:** Step 8 Complete - Service Layer (January 2024)

**Current Phase:** Ready for REST Controller Development
