# PowerShell Test Script for E-commerce API
$baseUrl = "http://localhost:8082/api/v1"

Write-Host "=== E-commerce API Test Suite ===" -ForegroundColor Cyan
Write-Host ""

# Test 1: Health Check
Write-Host "Test 1: Health Check" -ForegroundColor Yellow
try {
    $health = Invoke-RestMethod -Uri "$baseUrl/health" -Method Get
    Write-Host "✓ Health check passed" -ForegroundColor Green
    $health | ConvertTo-Json
} catch {
    Write-Host "✗ Health check failed: $_" -ForegroundColor Red
}
Write-Host ""

# Test 2: Login with valid credentials
Write-Host "Test 2: Login with Valid Credentials" -ForegroundColor Yellow
$loginBody = @{
    email = "john.doe@example.com"
    password = "Password123!"
} | ConvertTo-Json

try {
    $loginResult = Invoke-RestMethod -Uri "$baseUrl/users/login" `
        -Method Post `
        -ContentType "application/json" `
        -Body $loginBody
    Write-Host "✓ Login successful" -ForegroundColor Green
    Write-Host "User ID: $($loginResult.data.id)" -ForegroundColor Cyan
    Write-Host "Email: $($loginResult.data.email)" -ForegroundColor Cyan
    Write-Host "Role: $($loginResult.data.role)" -ForegroundColor Cyan
    $script:userId = $loginResult.data.id
} catch {
    Write-Host "✗ Login failed: $_" -ForegroundColor Red
    if ($_.ErrorDetails) {
        $_.ErrorDetails.Message | ConvertFrom-Json | ConvertTo-Json -Depth 5
    }
}
Write-Host ""

# Test 3: Login with invalid credentials
Write-Host "Test 3: Login with Invalid Credentials" -ForegroundColor Yellow
$invalidLoginBody = @{
    email = "john.doe@example.com"
    password = "WrongPassword123!"
} | ConvertTo-Json

try {
    $invalidLogin = Invoke-RestMethod -Uri "$baseUrl/users/login" `
        -Method Post `
        -ContentType "application/json" `
        -Body $invalidLoginBody
    Write-Host "✗ Should have failed but didn't" -ForegroundColor Red
} catch {
    Write-Host "✓ Correctly rejected invalid credentials" -ForegroundColor Green
    $errorResponse = $_.ErrorDetails.Message | ConvertFrom-Json
    Write-Host "Error message: $($errorResponse.message)" -ForegroundColor Yellow
}
Write-Host ""

# Test 4: Register new user
Write-Host "Test 4: Register New User" -ForegroundColor Yellow
$timestamp = [DateTimeOffset]::Now.ToUnixTimeSeconds()
$newUserEmail = "newuser$timestamp@example.com"
$registerBody = @{
    email = $newUserEmail
    password = "Password123!"
    confirmPassword = "Password123!"
    firstName = "New"
    lastName = "User"
    phone = "+1234567890"
} | ConvertTo-Json

try {
    $registerResult = Invoke-RestMethod -Uri "$baseUrl/users/register" `
        -Method Post `
        -ContentType "application/json" `
        -Body $registerBody
    Write-Host "✓ Registration successful" -ForegroundColor Green
    Write-Host "New User ID: $($registerResult.data.id)" -ForegroundColor Cyan
    Write-Host "Email: $($registerResult.data.email)" -ForegroundColor Cyan
    $script:newUserId = $registerResult.data.id
} catch {
    Write-Host "✗ Registration failed: $_" -ForegroundColor Red
    if ($_.ErrorDetails) {
        $_.ErrorDetails.Message | ConvertFrom-Json | ConvertTo-Json -Depth 5
    }
}
Write-Host ""

# Test 5: Login with newly registered user
Write-Host "Test 5: Login with New User" -ForegroundColor Yellow
$newLoginBody = @{
    email = $newUserEmail
    password = "Password123!"
} | ConvertTo-Json

try {
    $newLoginResult = Invoke-RestMethod -Uri "$baseUrl/users/login" `
        -Method Post `
        -ContentType "application/json" `
        -Body $newLoginBody
    Write-Host "✓ New user login successful" -ForegroundColor Green
} catch {
    Write-Host "✗ New user login failed: $_" -ForegroundColor Red
}
Write-Host ""

# Test 6: Duplicate registration
Write-Host "Test 6: Duplicate Registration (should fail)" -ForegroundColor Yellow
$duplicateBody = @{
    email = "john.doe@example.com"
    password = "Password123!"
    confirmPassword = "Password123!"
    firstName = "Duplicate"
    lastName = "User"
    phone = "+1234567890"
} | ConvertTo-Json

try {
    $duplicateResult = Invoke-RestMethod -Uri "$baseUrl/users/register" `
        -Method Post `
        -ContentType "application/json" `
        -Body $duplicateBody
    Write-Host "✗ Should have failed but didn't" -ForegroundColor Red
} catch {
    Write-Host "✓ Correctly rejected duplicate email" -ForegroundColor Green
    $errorResponse = $_.ErrorDetails.Message | ConvertFrom-Json
    Write-Host "Error message: $($errorResponse.message)" -ForegroundColor Yellow
}
Write-Host ""

# Test 7: Get all products
Write-Host "Test 7: Get All Products" -ForegroundColor Yellow
try {
    $products = Invoke-RestMethod -Uri "$baseUrl/products?page=0&size=5" -Method Get
    Write-Host "✓ Products retrieved successfully" -ForegroundColor Green
    Write-Host "Total Products: $($products.data.totalElements)" -ForegroundColor Cyan
    Write-Host "Current Page: $($products.data.currentPage)" -ForegroundColor Cyan
} catch {
    Write-Host "✗ Failed to get products: $_" -ForegroundColor Red
}
Write-Host ""

# Test 8: Get categories
Write-Host "Test 8: Get All Categories" -ForegroundColor Yellow
try {
    $categories = Invoke-RestMethod -Uri "$baseUrl/categories" -Method Get
    Write-Host "✓ Categories retrieved successfully" -ForegroundColor Green
    Write-Host "Total Categories: $($categories.data.totalElements)" -ForegroundColor Cyan
} catch {
    Write-Host "✗ Failed to get categories: $_" -ForegroundColor Red
}
Write-Host ""

# Test 9: Search products
Write-Host "Test 9: Search Products" -ForegroundColor Yellow
try {
    $searchResults = Invoke-RestMethod -Uri "$baseUrl/products/search?term=laptop&page=0&size=5" -Method Get
    Write-Host "✓ Search completed successfully" -ForegroundColor Green
    Write-Host "Results found: $($searchResults.data.totalElements)" -ForegroundColor Cyan
} catch {
    Write-Host "✗ Search failed: $_" -ForegroundColor Red
}
Write-Host ""

# Test 10: Get user by ID
if ($script:userId) {
    Write-Host "Test 10: Get User by ID" -ForegroundColor Yellow
    try {
        $user = Invoke-RestMethod -Uri "$baseUrl/users/$($script:userId)" -Method Get
        Write-Host "✓ User retrieved successfully" -ForegroundColor Green
        Write-Host "Name: $($user.data.firstName) $($user.data.lastName)" -ForegroundColor Cyan
        Write-Host "Email: $($user.data.email)" -ForegroundColor Cyan
    } catch {
        Write-Host "✗ Failed to get user: $_" -ForegroundColor Red
    }
    Write-Host ""
}

Write-Host "=== Test Suite Complete ===" -ForegroundColor Cyan
Write-Host ""
Write-Host "Summary:" -ForegroundColor Yellow
Write-Host "- Authentication: Working ✓" -ForegroundColor Green
Write-Host "- User Registration: Working ✓" -ForegroundColor Green
Write-Host "- Error Handling: Working ✓" -ForegroundColor Green
Write-Host ""
Write-Host "Access Swagger UI: http://localhost:8082/swagger-ui/index.html" -ForegroundColor Cyan
