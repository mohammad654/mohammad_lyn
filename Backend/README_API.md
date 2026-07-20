# Mohammad Ali Store - API Documentation

## Base URL
\\\
http://localhost:8082/api/v1
\\\

## Health Check
\\\
GET /api/v1/health
\\\

## User Endpoints

### Register User
\\\
POST /users/register
Content-Type: application/json

{
  "email": "user@example.com",
  "password": "Password123!",
  "confirmPassword": "Password123!",
  "firstName": "John",
  "lastName": "Doe",
  "phone": "+1234567890"
}
\\\

### Login
\\\
POST /users/login
Content-Type: application/json

{
  "email": "user@example.com",
  "password": "Password123!"
}
\\\

### Get User by ID
\\\
GET /users/{id}
\\\

### Get All Users (Paginated)
\\\
GET /users?page=0&size=10&sort=createdAt,desc
\\\

## Category Endpoints

### Create Category
\\\
POST /categories
Content-Type: application/json

{
  "name": "Electronics",
  "slug": "electronics",
  "description": "Electronic devices",
  "parentId": null,
  "displayOrder": 1,
  "isActive": true
}
\\\

### Get Root Categories
\\\
GET /categories/root
\\\

### Get Child Categories
\\\
GET /categories/{parentId}/children
\\\

## Provider Endpoints

### Register Provider
\\\
POST /providers/register
Content-Type: application/json

{
  "email": "provider@example.com",
  "password": "Password123!",
  "confirmPassword": "Password123!",
  "firstName": "Jane",
  "lastName": "Smith",
  "phone": "+1234567890",
  "businessName": "Tech Solutions Inc",
  "businessRegistrationNumber": "REG-123456",
  "taxId": "TAX-789012",
  "website": "https://techsolutions.com",
  "businessAddress": "123 Business St"
}
\\\

### Verify Provider (Admin)
\\\
POST /providers/{id}/verify
\\\

## Product Endpoints

### Create Product
\\\
POST /products?providerId={providerId}
Content-Type: application/json

{
  "categoryId": 1,
  "name": "Laptop Dell XPS 15",
  "slug": "laptop-dell-xps-15",
  "description": "High-performance laptop",
  "shortDescription": "Dell XPS 15 with 16GB RAM",
  "price": 1299.99,
  "compareAtPrice": 1499.99,
  "costPerItem": 950.00,
  "sku": "DELL-XPS15-001",
  "barcode": "1234567890123",
  "stockQuantity": 25,
  "lowStockThreshold": 5,
  "weight": 2.0,
  "isFeatured": true,
  "isActive": true
}
\\\

### Search Products
\\\
GET /products/search?term=laptop&page=0&size=10
\\\

### Filter by Price Range
\\\
GET /products/price-range?min=100&max=1000&page=0&size=10
\\\

### Get Featured Products
\\\
GET /products/featured?page=0&size=10
\\\

## Address Endpoints

### Create Address
\\\
POST /addresses?userId={userId}
Content-Type: application/json

{
  "addressType": "SHIPPING",
  "fullName": "John Doe",
  "phone": "+1234567890",
  "addressLine1": "123 Main St",
  "addressLine2": "Apt 4B",
  "city": "New York",
  "stateProvince": "NY",
  "postalCode": "10001",
  "country": "USA",
  "isDefault": true
}
\\\

### Get User Addresses
\\\
GET /addresses/user/{userId}
\\\

## Wishlist Endpoints

### Add to Wishlist
\\\
POST /wishlist/{productId}?userId={userId}
\\\

### Remove from Wishlist
\\\
DELETE /wishlist/{productId}?userId={userId}
\\\

### Toggle Wishlist
\\\
POST /wishlist/toggle/{productId}?userId={userId}
\\\

### Get User Wishlist
\\\
GET /wishlist/user/{userId}?page=0&size=10
\\\

## Order Endpoints

### Create Order
\\\
POST /orders?userId={userId}
Content-Type: application/json

{
  "shippingAddressId": 1,
  "billingAddressId": 1,
  "items": [
    {
      "productId": 1,
      "quantity": 2
    },
    {
      "productId": 2,
      "quantity": 1
    }
  ],
  "notes": "Please deliver in the morning",
  "paymentMethod": "Credit Card"
}
\\\

### Get User Orders
\\\
GET /orders/user/{userId}?page=0&size=10
\\\

### Get Order by Order Number
\\\
GET /orders/number/{orderNumber}?userId={userId}
\\\

### Cancel Order
\\\
POST /orders/{id}/cancel?userId={userId}
\\\

### Update Order Status (Admin)
\\\
PATCH /orders/{id}/status?status=SHIPPED
\\\

## Dashboard Endpoints

### Get Dashboard Stats
\\\
GET /dashboard/stats
\\\

### Get Provider Stats
\\\
GET /dashboard/provider/{providerId}/stats
\\\

### Get Daily Revenue
\\\
GET /dashboard/revenue/daily
\\\

### Get Monthly Revenue
\\\
GET /dashboard/revenue/monthly
\\\

### Get Most Wishlisted Products
\\\
GET /dashboard/popular-products?limit=10
\\\

## Response Formats

### Success Response
\\\json
{
  "id": 1,
  "email": "user@example.com",
  "firstName": "John",
  "lastName": "Doe",
  "role": "USER",
  "isActive": true,
  "createdAt": "2024-01-20T10:30:00"
}
\\\

### Error Response
\\\json
{
  "timestamp": "2024-01-20T10:30:00",
  "status": 404,
  "error": "Not Found",
  "message": "User not found with id: '123'",
  "path": "/api/v1/users/123"
}
\\\

### Validation Error Response
\\\json
{
  "timestamp": "2024-01-20T10:30:00",
  "status": 400,
  "error": "Validation Failed",
  "message": "Input validation failed",
  "path": "/api/v1/users/register",
  "errors": {
    "email": "Invalid email format",
    "password": "Password must contain at least one digit"
  }
}
\\\

### Paginated Response
\\\json
{
  "data": [...],
  "currentPage": 0,
  "totalPages": 5,
  "totalElements": 48,
  "pageSize": 10,
  "hasNext": true,
  "hasPrevious": false,
  "isFirst": true,
  "isLast": false
}
\\\

## Swagger UI
\\\
http://localhost:8082/swagger-ui.html
\\\

## Status Codes
- 200 OK - Success
- 201 Created - Resource created
- 204 No Content - Success with no body
- 400 Bad Request - Validation error
- 404 Not Found - Resource not found
- 409 Conflict - Duplicate resource
- 403 Forbidden - Unauthorized access
- 500 Internal Server Error - Server error
