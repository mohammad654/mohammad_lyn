# Phase 3 Plan: REST API Development

## ?? Objectives
1. Expose service layer via RESTful HTTP endpoints
2. Implement global exception handling
3. Add request validation
4. Create API documentation

---

## ?? Controller Implementation Order

### **Batch 1: Authentication & User Management**
1. **AuthController**
   - POST /api/v1/auth/register - User registration
   - POST /api/v1/auth/login - User login
   - POST /api/v1/auth/logout - User logout (future)
   - POST /api/v1/auth/refresh - Refresh token (future)

2. **UserController**
   - GET /api/v1/users/{id} - Get user by ID
   - GET /api/v1/users/me - Get current user profile
   - PUT /api/v1/users/me - Update current user profile
   - GET /api/v1/users - Get all users (admin only)
   - PATCH /api/v1/users/{id}/activate - Activate user (admin)
   - PATCH /api/v1/users/{id}/deactivate - Deactivate user (admin)

### **Batch 2: Catalog Management**
3. **CategoryController**
   - POST /api/v1/categories - Create category (admin)
   - GET /api/v1/categories - Get all categories
   - GET /api/v1/categories/{id} - Get category by ID
   - GET /api/v1/categories/slug/{slug} - Get by slug
   - GET /api/v1/categories/root - Get root categories
   - GET /api/v1/categories/{id}/children - Get child categories
   - PUT /api/v1/categories/{id} - Update category (admin)
   - DELETE /api/v1/categories/{id} - Delete category (admin)

4. **ProductController**
   - POST /api/v1/products - Create product (provider)
   - GET /api/v1/products - Get all products (paginated)
   - GET /api/v1/products/{id} - Get product by ID
   - GET /api/v1/products/slug/{slug} - Get by slug
   - GET /api/v1/products/category/{id} - Get by category
   - GET /api/v1/products/featured - Get featured products
   - GET /api/v1/products/search - Search products
   - PUT /api/v1/products/{id} - Update product (provider)
   - DELETE /api/v1/products/{id} - Delete product (provider)
   - PATCH /api/v1/products/{id}/stock - Update stock (provider)
   - PATCH /api/v1/products/{id}/activate - Activate product
   - PATCH /api/v1/products/{id}/deactivate - Deactivate product

### **Batch 3: Provider Management**
5. **ProviderController**
   - POST /api/v1/providers/register - Register provider
   - GET /api/v1/providers - Get all providers (admin)
   - GET /api/v1/providers/{id} - Get provider by ID
   - GET /api/v1/providers/me - Get current provider profile
   - PUT /api/v1/providers/{id} - Update provider
   - PATCH /api/v1/providers/{id}/verify - Verify provider (admin)
   - PATCH /api/v1/providers/{id}/commission - Update commission (admin)
   - GET /api/v1/providers/{id}/products - Get provider products
   - GET /api/v1/providers/{id}/orders - Get provider orders

### **Batch 4: Customer Operations**
6. **AddressController**
   - POST /api/v1/addresses - Create address
   - GET /api/v1/addresses - Get user addresses
   - GET /api/v1/addresses/{id} - Get address by ID
   - GET /api/v1/addresses/default/{type} - Get default address
   - PUT /api/v1/addresses/{id} - Update address
   - PATCH /api/v1/addresses/{id}/default - Set as default
   - DELETE /api/v1/addresses/{id} - Delete address

7. **WishlistController**
   - POST /api/v1/wishlist - Add to wishlist
   - GET /api/v1/wishlist - Get user wishlist
   - DELETE /api/v1/wishlist/{productId} - Remove from wishlist
   - POST /api/v1/wishlist/toggle/{productId} - Toggle wishlist
   - GET /api/v1/wishlist/check/{productId} - Check if wishlisted
   - DELETE /api/v1/wishlist/clear - Clear wishlist

8. **OrderController**
   - POST /api/v1/orders - Create order (checkout)
   - GET /api/v1/orders - Get user orders
   - GET /api/v1/orders/{id} - Get order by ID
   - GET /api/v1/orders/number/{orderNumber} - Get by order number
   - PATCH /api/v1/orders/{id}/cancel - Cancel order
   - PATCH /api/v1/orders/{id}/status - Update status (admin)
   - PATCH /api/v1/orders/{id}/payment - Update payment status (admin)
   - GET /api/v1/orders/revenue - Get revenue stats (admin)

---

## ??? Cross-Cutting Concerns

### **Global Exception Handler**
\\\java
@RestControllerAdvice
public class GlobalExceptionHandler {
    
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleResourceNotFound(ResourceNotFoundException ex) {
        // Return 404 NOT FOUND
    }
    
    @ExceptionHandler(DuplicateResourceException.class)
    public ResponseEntity<ErrorResponse> handleDuplicateResource(DuplicateResourceException ex) {
        // Return 409 CONFLICT
    }
    
    @ExceptionHandler(ValidationException.class)
    public ResponseEntity<ErrorResponse> handleValidation(ValidationException ex) {
        // Return 400 BAD REQUEST
    }
    
    @ExceptionHandler(UnauthorizedException.class)
    public ResponseEntity<ErrorResponse> handleUnauthorized(UnauthorizedException ex) {
        // Return 403 FORBIDDEN
    }
    
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidationErrors(MethodArgumentNotValidException ex) {
        // Return 400 BAD REQUEST with field errors
    }
}
\\\

### **Error Response DTO**
\\\java
@Data
@Builder
public class ErrorResponse {
    private int status;
    private String message;
    private LocalDateTime timestamp;
    private String path;
    private Map<String, String> errors; // For validation errors
}
\\\

### **Success Response Wrapper** (Optional)
\\\java
@Data
@Builder
public class ApiResponse<T> {
    private boolean success;
    private String message;
    private T data;
    private LocalDateTime timestamp;
}
\\\

---

## ?? Request Validation

### **Controller Level:**
\\\java
@PostMapping
public ResponseEntity<ProductResponse> createProduct(@Valid @RequestBody ProductRequest request) {
    // @Valid triggers bean validation
}
\\\

### **Custom Validators:**
- @UniqueEmail - Email uniqueness check
- @UniqueSku - SKU uniqueness check
- @UniqueSlug - Slug uniqueness check

---

## ?? API Documentation

### **Swagger/OpenAPI Integration:**
\\\xml
<dependency>
    <groupId>org.springdoc</groupId>
    <artifactId>springdoc-openapi-starter-webmvc-ui</artifactId>
    <version>2.2.0</version>
</dependency>
\\\

### **Access Points:**
- Swagger UI: http://localhost:8082/swagger-ui.html
- OpenAPI JSON: http://localhost:8082/v3/api-docs

---

## ?? Security (JWT - Future Phase)

### **To Implement Later:**
1. JWT token generation on login
2. JWT token validation filter
3. @PreAuthorize annotations
4. Role-based method security

### **Example:**
\\\java
@PreAuthorize("hasRole('ADMIN')")
@PatchMapping("/{id}/verify")
public ResponseEntity<ProviderSummaryResponse> verifyProvider(@PathVariable Long id) {
    // Admin only
}

@PreAuthorize("hasRole('PROVIDER') and #providerId == authentication.principal.providerId")
@PostMapping
public ResponseEntity<ProductResponse> createProduct(
    @RequestBody ProductRequest request,
    @RequestParam Long providerId
) {
    // Provider can only create own products
}
\\\

---

## ?? HTTP Status Code Mapping

| Operation | Success Status | Error Status |
|-----------|---------------|--------------|
| POST (Create) | 201 CREATED | 400, 409, 403 |
| GET (Read) | 200 OK | 404, 403 |
| PUT (Update Full) | 200 OK | 400, 404, 403 |
| PATCH (Update Partial) | 200 OK | 400, 404, 403 |
| DELETE | 204 NO CONTENT | 404, 403, 409 |
| Search/List | 200 OK | 400 |

---

## ?? Testing Strategy

### **Controller Tests:**
- @WebMvcTest for isolated controller testing
- Mock service layer
- Test request validation
- Test response formatting
- Test exception handling

### **Integration Tests:**
- @SpringBootTest with TestRestTemplate
- Test end-to-end flows
- Test transaction boundaries
- Test database persistence

---

## ?? Response Formats

### **Single Resource:**
\\\json
{
  "id": 1,
  "name": "Dell XPS 15",
  "price": 1299.99,
  "category": {
    "id": 5,
    "name": "Laptops"
  }
}
\\\

### **Paginated List:**
\\\json
{
  "data": [...],
  "currentPage": 0,
  "totalPages": 5,
  "totalElements": 48,
  "pageSize": 10,
  "hasNext": true,
  "hasPrevious": false
}
\\\

### **Error Response:**
\\\json
{
  "status": 404,
  "message": "Product not found with id: '999'",
  "timestamp": "2024-01-20T10:30:00",
  "path": "/api/v1/products/999"
}
\\\

### **Validation Error:**
\\\json
{
  "status": 400,
  "message": "Validation failed",
  "timestamp": "2024-01-20T10:30:00",
  "path": "/api/v1/products",
  "errors": {
    "name": "Product name is required",
    "price": "Price must be greater than 0"
  }
}
\\\

---

## ?? Phase 3 Deliverables

- [ ] 8 REST controllers
- [ ] Global exception handler
- [ ] Error response DTOs
- [ ] Request validation
- [ ] API documentation (Swagger)
- [ ] Controller tests
- [ ] Integration tests
- [ ] Postman collection

---

**Ready to implement REST API layer!** ??
