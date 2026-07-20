V1
-- Users table: Stores all user types (USER, ADMIN, SUPER_ADMIN, PROVIDER)
CREATE TABLE users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    email VARCHAR(100) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    first_name VARCHAR(50) NOT NULL,
    last_name VARCHAR(50) NOT NULL,
    phone VARCHAR(20),
    role ENUM('USER', 'ADMIN', 'SUPER_ADMIN', 'PROVIDER') NOT NULL DEFAULT 'USER',
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    email_verified BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_email (email),
    INDEX idx_role (role),
    INDEX idx_active (is_active)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

V2
-- Categories table: Product categorization with hierarchy support
CREATE TABLE categories (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL UNIQUE,
    slug VARCHAR(100) NOT NULL UNIQUE,
    description TEXT,
    parent_id BIGINT NULL,
    display_order INT NOT NULL DEFAULT 0,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (parent_id) REFERENCES categories(id) ON DELETE SET NULL,
    INDEX idx_parent (parent_id),
    INDEX idx_slug (slug),
    INDEX idx_active (is_active)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

V3
-- Providers table: Business partners who list products
CREATE TABLE providers (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL UNIQUE,
    business_name VARCHAR(150) NOT NULL,
    business_registration_number VARCHAR(50),
    tax_id VARCHAR(50),
    website VARCHAR(255),
    business_address TEXT,
    commission_rate DECIMAL(5,2) NOT NULL DEFAULT 10.00,
    is_verified BOOLEAN NOT NULL DEFAULT FALSE,
    verification_date TIMESTAMP NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_user (user_id),
    INDEX idx_verified (is_verified)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

V4
-- Products table: Core product catalog with provider ownership
CREATE TABLE products (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    provider_id BIGINT NOT NULL,
    category_id BIGINT NOT NULL,
    name VARCHAR(200) NOT NULL,
    slug VARCHAR(200) NOT NULL UNIQUE,
    description TEXT,
    short_description VARCHAR(500),
    price DECIMAL(10,2) NOT NULL,
    compare_at_price DECIMAL(10,2),
    cost_per_item DECIMAL(10,2),
    sku VARCHAR(100) UNIQUE,
    barcode VARCHAR(100),
    stock_quantity INT NOT NULL DEFAULT 0,
    low_stock_threshold INT NOT NULL DEFAULT 10,
    weight DECIMAL(8,2),
    is_featured BOOLEAN NOT NULL DEFAULT FALSE,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    is_deleted BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (provider_id) REFERENCES providers(id) ON DELETE CASCADE,
    FOREIGN KEY (category_id) REFERENCES categories(id) ON DELETE RESTRICT,
    INDEX idx_provider (provider_id),
    INDEX idx_category (category_id),
    INDEX idx_slug (slug),
    INDEX idx_sku (sku),
    INDEX idx_active_featured (is_active, is_featured),
    INDEX idx_price (price),
    FULLTEXT idx_search (name, description)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

V5

-- Addresses table: User shipping/billing addresses
CREATE TABLE addresses (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    address_type ENUM('SHIPPING', 'BILLING') NOT NULL DEFAULT 'SHIPPING',
    full_name VARCHAR(100) NOT NULL,
    phone VARCHAR(20) NOT NULL,
    address_line1 VARCHAR(255) NOT NULL,
    address_line2 VARCHAR(255),
    city VARCHAR(100) NOT NULL,
    state_province VARCHAR(100) NOT NULL,
    postal_code VARCHAR(20) NOT NULL,
    country VARCHAR(100) NOT NULL DEFAULT 'USA',
    is_default BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_user (user_id),
    INDEX idx_default (user_id, is_default)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

V6
-- Orders table: Customer purchase records
CREATE TABLE orders (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    order_number VARCHAR(50) NOT NULL UNIQUE,
    order_status ENUM('PENDING', 'CONFIRMED', 'PROCESSING', 'SHIPPED', 'DELIVERED', 'CANCELLED', 'REFUNDED') NOT NULL DEFAULT 'PENDING',
    payment_status ENUM('PENDING', 'PAID', 'FAILED', 'REFUNDED') NOT NULL DEFAULT 'PENDING',
    payment_method VARCHAR(50),
    subtotal DECIMAL(10,2) NOT NULL,
    tax_amount DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    shipping_cost DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    discount_amount DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    total_amount DECIMAL(10,2) NOT NULL,
    shipping_address_id BIGINT NOT NULL,
    billing_address_id BIGINT,
    notes TEXT,
    cancelled_at TIMESTAMP NULL,
    shipped_at TIMESTAMP NULL,
    delivered_at TIMESTAMP NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE RESTRICT,
    FOREIGN KEY (shipping_address_id) REFERENCES addresses(id) ON DELETE RESTRICT,
    FOREIGN KEY (billing_address_id) REFERENCES addresses(id) ON DELETE RESTRICT,
    INDEX idx_user (user_id),
    INDEX idx_order_number (order_number),
    INDEX idx_status (order_status),
    INDEX idx_created (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

V7
-- Order Items table: Line items for each order (immutable after order placement)
CREATE TABLE order_items (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_id BIGINT NOT NULL,
    product_id BIGINT NOT NULL,
    provider_id BIGINT NOT NULL,
    product_name VARCHAR(200) NOT NULL,
    product_sku VARCHAR(100),
    quantity INT NOT NULL,
    unit_price DECIMAL(10,2) NOT NULL,
    total_price DECIMAL(10,2) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (order_id) REFERENCES orders(id) ON DELETE CASCADE,
    FOREIGN KEY (product_id) REFERENCES products(id) ON DELETE RESTRICT,
    FOREIGN KEY (provider_id) REFERENCES providers(id) ON DELETE RESTRICT,
    INDEX idx_order (order_id),
    INDEX idx_product (product_id),
    INDEX idx_provider (provider_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

V8 
-- Wishlist table: User's saved products (authenticated users only)
-- Note: Guest wishlist will be session-based in application layer
CREATE TABLE wishlist (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    product_id BIGINT NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (product_id) REFERENCES products(id) ON DELETE CASCADE,
    UNIQUE KEY unique_user_product (user_id, product_id),
    INDEX idx_user (user_id),
    INDEX idx_product (product_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

V9
-- Product Images table: Multiple images per product with ordering
CREATE TABLE product_images (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    product_id BIGINT NOT NULL,
    image_url VARCHAR(500) NOT NULL,
    alt_text VARCHAR(200),
    display_order INT NOT NULL DEFAULT 0,
    is_primary BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (product_id) REFERENCES products(id) ON DELETE CASCADE,
    INDEX idx_product (product_id),
    INDEX idx_primary (product_id, is_primary)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

C:\Users\mshikhi8\Downloads\mohammad_lyn\src\main\resources\application.properties

spring.application.name=store
# correct server port property
server.port=8082
# how many items per page
app.page.size=10

# ---------------------------
# MySQL datasource (update values below)
# ---------------------------
# Replace username/password/database as needed. Example DB name: store_db

spring.datasource.url=jdbc:mysql://localhost:3306/store?createDatabaseIfNotExist=true
spring.datasource.username=root
spring.datasource.password=
spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver

# JPA / Hibernate
# jpa:
# hibernate:
# ddl-auto
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.MySQL8Dialect

# HikariCP (connection pool) sensible defaults
spring.datasource.hikari.maximum-pool-size=10
spring.datasource.hikari.minimum-idle=2

# If you want to enable SQL formatting in logs
spring.jpa.properties.hibernate.format_sql=true

# Flyway Configuration
spring.flyway.enabled=true
spring.flyway.locations=classpath:db/migration
spring.flyway.baseline-on-migrate=true
spring.flyway.out-of-order=false
spring.flyway.validate-on-migrate=true

# Spring Boot DevTools - Auto-reload (hot reload) configuration
# Enable restart when files change (Java files, properties, templates, etc.)
# Spring Boot DevTools - Auto-reload configuration
spring.devtools.restart.enabled=true
# Decrease polling interval for faster detection of changes
spring.devtools.restart.poll-interval=1000
spring.devtools.restart.quiet-period=400
# Enable live reload for browser refresh
spring.devtools.livereload.enabled=true
# Don't exclude these directories (remove this line if you have issues)
# spring.devtools.restart.exclude=META-INF/**,public/**,static/**
# End MySQL config

# application.properties
spring.thymeleaf.prefix=classpath:/templates/
spring.thymeleaf.suffix=.html
spring.thymeleaf.cache=false


C:\Users\mshikhi8\Downloads\mohammad_lyn\pom.xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0" xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
        xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 https://maven.apache.org/xsd/maven-4.0.0.xsd">
        <modelVersion>4.0.0</modelVersion>
        <parent>
                <groupId>org.springframework.boot</groupId>
                <artifactId>spring-boot-starter-parent</artifactId>
                <version>3.3.5</version>
                <relativePath/>
        </parent>
        <groupId>com.store</groupId>
        <artifactId>mohammad_lyn</artifactId>
        <version>0.0.1-SNAPSHOT</version>
        <name>Mohammad Ali Store</name>
        <description>E-commerce platform with multi-role authentication</description>
        
        <properties>
                <java.version>23</java.version>
                <mapstruct.version>1.5.5.Final</mapstruct.version>
                <lombok.version>1.18.30</lombok.version>
        </properties>
        
        <dependencies>
                <!-- Spring Boot Starters -->
                <dependency>
                        <groupId>org.springframework.boot</groupId>
                        <artifactId>spring-boot-starter-web</artifactId>
                </dependency>
                
                <dependency>
                        <groupId>org.springframework.boot</groupId>
                        <artifactId>spring-boot-starter-data-jpa</artifactId>
                </dependency>
                
                <dependency>
                        <groupId>org.springframework.boot</groupId>
                        <artifactId>spring-boot-starter-validation</artifactId>
                </dependency>
                
                <dependency>
                        <groupId>org.springframework.boot</groupId>
                        <artifactId>spring-boot-devtools</artifactId>
                        <scope>runtime</scope>
                        <optional>true</optional>
                </dependency>
                
                <!-- Database -->
                <dependency>
                        <groupId>com.mysql</groupId>
                        <artifactId>mysql-connector-j</artifactId>
                        <scope>runtime</scope>
                </dependency>
                
                <!-- Flyway -->
                <dependency>
                        <groupId>org.flywaydb</groupId>
                        <artifactId>flyway-core</artifactId>
                </dependency>
                
                <dependency>
                        <groupId>org.flywaydb</groupId>
                        <artifactId>flyway-mysql</artifactId>
                </dependency>
                
                <!-- Lombok -->
                <dependency>
                        <groupId>org.projectlombok</groupId>
                        <artifactId>lombok</artifactId>
                        <version>${lombok.version}</version>
                        <scope>provided</scope>
                </dependency>
                
                <!-- MapStruct -->
                <dependency>
                        <groupId>org.mapstruct</groupId>
                        <artifactId>mapstruct</artifactId>
                        <version>${mapstruct.version}</version>
                </dependency>
                
                <dependency>
                        <groupId>org.mapstruct</groupId>
                        <artifactId>mapstruct-processor</artifactId>
                        <version>${mapstruct.version}</version>
                        <scope>provided</scope>
                </dependency>
                
                <!-- Jackson -->
                <dependency>
                        <groupId>com.fasterxml.jackson.core</groupId>
                        <artifactId>jackson-databind</artifactId>
                </dependency>
                
                <dependency>
                        <groupId>com.fasterxml.jackson.datatype</groupId>
                        <artifactId>jackson-datatype-jsr310</artifactId>
                </dependency>
                
                <!-- Testing -->
                <dependency>
                        <groupId>org.springframework.boot</groupId>
                        <artifactId>spring-boot-starter-test</artifactId>
                        <scope>test</scope>
                </dependency>
                
        
        <!-- OpenAPI/Swagger Documentation -->
        <dependency>
            <groupId>org.springdoc</groupId>
            <artifactId>springdoc-openapi-starter-webmvc-ui</artifactId>
            <version>2.2.0</version>
        </dependency>        
        <!-- Spring Security (for PasswordEncoder only) -->
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-security</artifactId>
        </dependency></dependencies>

        <build>
                <plugins>
                        <plugin>
                                <groupId>org.springframework.boot</groupId>
                                <artifactId>spring-boot-maven-plugin</artifactId>
                                <configuration>
                                        <excludes>
                                                <exclude>
                                                        <groupId>org.projectlombok</groupId>
                                                        <artifactId>lombok</artifactId>
                                                </exclude>
                                        </excludes>
                                </configuration>
                        </plugin>
                        
                        <plugin>
                                <groupId>org.apache.maven.plugins</groupId>
                                <artifactId>maven-compiler-plugin</artifactId>
                                <version>3.11.0</version>
                                <configuration>
                                        <source>23</source>
                                        <target>23</target>
                                        <annotationProcessorPaths>
                                                <path>
                                                        <groupId>org.projectlombok</groupId>
                                                        <artifactId>lombok</artifactId>
                                                        <version>${lombok.version}</version>
                                                </path>
                                                <path>
                                                        <groupId>org.mapstruct</groupId>
                                                        <artifactId>mapstruct-processor</artifactId>
                                                        <version>${mapstruct.version}</version>
                                                </path>
                                                <path>
                                                        <groupId>org.projectlombok</groupId>
                                                        <artifactId>lombok-mapstruct-binding</artifactId>
                                                        <version>0.2.0</version>
                                                </path>
                                        </annotationProcessorPaths>
                                        <compilerArgs>
                                                <arg>-parameters</arg>
                                        </compilerArgs>
                                </configuration>
                        </plugin>
                </plugins>
        </build>
</projectPS C:\Users\mshikhi8\Downloads\mohammad_lyn> tree "C:\Users\mshikhi8\Downloads\mohammad_lyn" /F
Folder PATH listing for volume System
Volume serial number is 000001F0 167A:1CCC
C:\USERS\MSHIKHI8\DOWNLOADS\MOHAMMAD_LYN
│   .gitattributes
│   .gitignore
│   cleanall.md
│   mvnw
│   mvnw.cmd
│   PHASE2_SUMMARY.md
│   PHASE3_PLAN.md
│   pom.xml
│   projectall.md
│   PROJECT_STATUS.md
│   prompt.md
│   QUICK_REFERENCE.md
│   README.md
│   README_API.md
│   START.md
│   verify-build.ps1
│   
├───.github
│   └───modernize
│       └───java-upgrade
│           │   .gitignore
│           │   
│           └───hooks
│               └───scripts
│                       recordToolUse.ps1
│                       recordToolUse.sh
│                       
├───.mvn
│   └───wrapper
│           maven-wrapper.properties
│           
├───.vscode
│       settings.json
│       
├───logs
│       mohammad-ali-store-dev.log
│       
├───src
│   ├───main
│   │   ├───java
│   │   │   └───com
│   │   │       └───store
│   │   │           │   MohammadLynApplication.java
│   │   │           │   
│   │   │           ├───application
│   │   │           │   ├───dto
│   │   │           │   │   ├───request
│   │   │           │   │   │       AddressRequest.java
│   │   │           │   │   │       CategoryRequest.java
│   │   │           │   │   │       OrderRequest.java
│   │   │           │   │   │       ProductRequest.java
│   │   │           │   │   │       ProviderRegistrationRequest.java
│   │   │           │   │   │       UserLoginRequest.java
│   │   │           │   │   │       UserRegistrationRequest.java
│   │   │           │   │   │       WishlistRequest.java
│   │   │           │   │   │       
│   │   │           │   │   └───response
│   │   │           │   │           AddressResponse.java
│   │   │           │   │           CategoryResponse.java
│   │   │           │   │           OrderItemResponse.java
│   │   │           │   │           OrderResponse.java
│   │   │           │   │           PageResponse.java
│   │   │           │   │           ProductImageResponse.java
│   │   │           │   │           ProductResponse.java
│   │   │           │   │           ProviderSummaryResponse.java
│   │   │           │   │           UserResponse.java
│   │   │           │   │           WishlistResponse.java
│   │   │           │   │           
│   │   │           │   ├───mapper
│   │   │           │   │       AddressMapper.java
│   │   │           │   │       CategoryMapper.java
│   │   │           │   │       OrderItemMapper.java
│   │   │           │   │       OrderMapper.java
│   │   │           │   │       ProductImageMapper.java
│   │   │           │   │       ProductMapper.java
│   │   │           │   │       ProviderMapper.java
│   │   │           │   │       UserMapper.java
│   │   │           │   │       WishlistMapper.java
│   │   │           │   │       
│   │   │           │   └───service
│   │   │           │           AddressService.java
│   │   │           │           CategoryService.java
│   │   │           │           OrderService.java
│   │   │           │           ProductService.java
│   │   │           │           ProviderService.java
│   │   │           │           UserService.java
│   │   │           │           WishlistService.java
│   │   │           │           
│   │   │           ├───common
│   │   │           │   ├───constants
│   │   │           │   │       AppConstants.java
│   │   │           │   │       
│   │   │           │   ├───exception
│   │   │           │   │       BusinessException.java
│   │   │           │   │       DuplicateResourceException.java
│   │   │           │   │       InsufficientStockException.java
│   │   │           │   │       ResourceNotFoundException.java
│   │   │           │   │       UnauthorizedException.java
│   │   │           │   │       ValidationException.java
│   │   │           │   │       
│   │   │           │   ├───util
│   │   │           │   │       DateTimeUtil.java
│   │   │           │   │       PriceCalculator.java
│   │   │           │   │       SlugGenerator.java
│   │   │           │   │       
│   │   │           │   └───validation
│   │   │           │           PasswordMatch.java
│   │   │           │           PasswordMatchValidatorImpl.java
│   │   │           │           
│   │   │           ├───config
│   │   │           │       AsyncConfig.java
│   │   │           │       JpaAuditingConfig.java
│   │   │           │       OpenApiConfig.java
│   │   │           │       SecurityConfig.java
│   │   │           │       WebConfig.java
│   │   │           │       
│   │   │           ├───domain
│   │   │           │   ├───entity
│   │   │           │   │       Address.java
│   │   │           │   │       BaseEntity.java
│   │   │           │   │       Category.java
│   │   │           │   │       Order.java
│   │   │           │   │       OrderItem.java
│   │   │           │   │       Product.java
│   │   │           │   │       ProductImage.java
│   │   │           │   │       Provider.java
│   │   │           │   │       User.java
│   │   │           │   │       Wishlist.java
│   │   │           │   │       
│   │   │           │   ├───enums
│   │   │           │   │       AddressType.java
│   │   │           │   │       OrderStatus.java
│   │   │           │   │       PaymentStatus.java
│   │   │           │   │       Role.java
│   │   │           │   │       
│   │   │           │   └───repository
│   │   │           │           AddressRepository.java
│   │   │           │           CategoryRepository.java
│   │   │           │           OrderItemRepository.java
│   │   │           │           OrderRepository.java
│   │   │           │           ProductImageRepository.java
│   │   │           │           ProductRepository.java
│   │   │           │           ProviderRepository.java
│   │   │           │           UserRepository.java
│   │   │           │           WishlistRepository.java
│   │   │           │           
│   │   │           ├───infrastructure
│   │   │           │   ├───event
│   │   │           │   │       OrderCreatedEvent.java
│   │   │           │   │       OrderEventListener.java
│   │   │           │   │       
│   │   │           │   └───seeder
│   │   │           │           DataSeeder.java
│   │   │           │           
│   │   │           └───presentation
│   │   │               ├───advice
│   │   │               │       ApiResponse.java
│   │   │               │       ErrorResponse.java
│   │   │               │       GlobalExceptionHandler.java
│   │   │               │       ValidationErrorResponse.java
│   │   │               │       
│   │   │               └───controller
│   │   │                       AddressController.java
│   │   │                       CategoryController.java
│   │   │                       DashboardController.java
│   │   │                       HealthController.java
│   │   │                       OrderController.java
│   │   │                       ProductController.java
│   │   │                       ProviderController.java
│   │   │                       UserController.java
│   │   │                       WishlistController.java
│   │   │                       
│   │   └───resources
│   │       │   application.properties
│   │       │   
│   │       └───db
│   │           └───migration
│   │                   V10__seed_users.sql
│   │                   V11__seed_categories.sql
│   │                   V12__seed_providers.sql
│   │                   V13__seed_products.sql
│   │                   V14__seed_addresses.sql
│   │                   V15__seed_product_images.sql
│   │                   V16__seed_orders.sql
│   │                   V17__seed_order_items.sql
│   │                   V18__seed_wishlist.sql
│   │                   V1__create_users_table.sql
│   │                   V2__create_categories_table.sql
│   │                   V3__create_providers_table.sql
│   │                   V4__create_products_table.sql
│   │                   V5__create_addresses_table.sql
│   │                   V6__create_orders_table.sql
│   │                   V7__create_order_items_table.sql
│   │                   V8__create_wishlist_table.sql
│   │                   V9__create_product_images_table.sql
│   │                   
│   └───test
│       ├───java
│       │   └───com
│       │       └───store
│       │           ├───mohammad_lyn
│       │           │       MohammadLynApplicationTests.java
│       │           │       
│       │           └───presentation
│       │               └───controller
│       │                       UserControllerTest.java
│       │                       
│       └───resources
│               application-test.properties
│               
└───target
    ├───classes
    │   │   application.properties
    │   │   
    │   ├───com
    │   │   └───store
    │   │       │   MohammadLynApplication.class
    │   │       │   
    │   │       ├───application
    │   │       │   ├───dto
    │   │       │   │   ├───request
    │   │       │   │   │       AddressRequest$AddressRequestBuilder.class
    │   │       │   │   │       AddressRequest.class
    │   │       │   │   │       CategoryRequest$CategoryRequestBuilder.class
    │   │       │   │   │       CategoryRequest.class
    │   │       │   │   │       OrderRequest$OrderItemRequest$OrderItemRequestBuilder.class
    │   │       │   │   │       OrderRequest$OrderItemRequest.class
    │   │       │   │   │       OrderRequest$OrderRequestBuilder.class
    │   │       │   │   │       OrderRequest.class
    │   │       │   │   │       ProductRequest$ProductRequestBuilder.class
    │   │       │   │   │       ProductRequest.class
    │   │       │   │   │       ProviderRegistrationRequest$ProviderRegistrationRequestBuilder.class
    │   │       │   │   │       ProviderRegistrationRequest.class
    │   │       │   │   │       UserLoginRequest$UserLoginRequestBuilder.class
    │   │       │   │   │       UserLoginRequest.class
    │   │       │   │   │       UserRegistrationRequest$UserRegistrationRequestBuilder.class
    │   │       │   │   │       UserRegistrationRequest.class
    │   │       │   │   │       WishlistRequest$WishlistRequestBuilder.class
    │   │       │   │   │       WishlistRequest.class
    │   │       │   │   │       
    │   │       │   │   └───response
    │   │       │   │           AddressResponse$AddressResponseBuilder.class
    │   │       │   │           AddressResponse.class
    │   │       │   │           CategoryResponse$CategoryResponseBuilder.class
    │   │       │   │           CategoryResponse.class
    │   │       │   │           OrderItemResponse$OrderItemResponseBuilder.class
    │   │       │   │           OrderItemResponse.class
    │   │       │   │           OrderResponse$OrderResponseBuilder.class
    │   │       │   │           OrderResponse.class
    │   │       │   │           PageResponse$PageResponseBuilder.class
    │   │       │   │           PageResponse.class
    │   │       │   │           ProductImageResponse$ProductImageResponseBuilder.class
    │   │       │   │           ProductImageResponse.class
    │   │       │   │           ProductResponse$ProductResponseBuilder.class
    │   │       │   │           ProductResponse.class
    │   │       │   │           ProviderSummaryResponse$ProviderSummaryResponseBuilder.class
    │   │       │   │           ProviderSummaryResponse.class
    │   │       │   │           UserResponse$UserResponseBuilder.class
    │   │       │   │           UserResponse.class
    │   │       │   │           WishlistResponse$WishlistResponseBuilder.class
    │   │       │   │           WishlistResponse.class
    │   │       │   │           
    │   │       │   ├───mapper
    │   │       │   │       AddressMapper.class
    │   │       │   │       AddressMapperImpl.class
    │   │       │   │       CategoryMapper.class
    │   │       │   │       CategoryMapperImpl.class
    │   │       │   │       OrderItemMapper.class
    │   │       │   │       OrderItemMapperImpl.class
    │   │       │   │       OrderMapper.class
    │   │       │   │       OrderMapperImpl.class
    │   │       │   │       ProductImageMapper.class
    │   │       │   │       ProductImageMapperImpl.class
    │   │       │   │       ProductMapper.class
    │   │       │   │       ProductMapperImpl.class
    │   │       │   │       ProviderMapper.class
    │   │       │   │       ProviderMapperImpl.class
    │   │       │   │       UserMapper.class
    │   │       │   │       UserMapperImpl.class
    │   │       │   │       WishlistMapper.class
    │   │       │   │       WishlistMapperImpl.class
    │   │       │   │       
    │   │       │   └───service
    │   │       │           AddressService.class
    │   │       │           CategoryService.class
    │   │       │           OrderService$1.class
    │   │       │           OrderService.class
    │   │       │           ProductService.class
    │   │       │           ProviderService.class
    │   │       │           UserService.class
    │   │       │           WishlistService.class
    │   │       │           
    │   │       ├───common
    │   │       │   ├───constants
    │   │       │   │       AppConstants.class
    │   │       │   │       
    │   │       │   ├───exception
    │   │       │   │       BusinessException.class
    │   │       │   │       DuplicateResourceException.class
    │   │       │   │       InsufficientStockException.class
    │   │       │   │       ResourceNotFoundException.class
    │   │       │   │       UnauthorizedException.class
    │   │       │   │       ValidationException.class
    │   │       │   │       
    │   │       │   ├───util
    │   │       │   │       DateTimeUtil.class
    │   │       │   │       PriceCalculator.class
    │   │       │   │       SlugGenerator.class
    │   │       │   │       
    │   │       │   └───validation
    │   │       │           PasswordMatch.class
    │   │       │           PasswordMatchValidatorImpl.class
    │   │       │           
    │   │       ├───config
    │   │       │       AsyncConfig.class
    │   │       │       JpaAuditingConfig.class
    │   │       │       OpenApiConfig.class
    │   │       │       SecurityConfig.class
    │   │       │       WebConfig.class
    │   │       │       
    │   │       ├───domain
    │   │       │   ├───entity
    │   │       │   │       Address$AddressBuilder.class
    │   │       │   │       Address.class
    │   │       │   │       BaseEntity.class
    │   │       │   │       Category$CategoryBuilder.class
    │   │       │   │       Category.class
    │   │       │   │       Order$OrderBuilder.class
    │   │       │   │       Order.class
    │   │       │   │       OrderItem$OrderItemBuilder.class
    │   │       │   │       OrderItem.class
    │   │       │   │       Product$ProductBuilder.class
    │   │       │   │       Product.class
    │   │       │   │       ProductImage$ProductImageBuilder.class
    │   │       │   │       ProductImage.class
    │   │       │   │       Provider$ProviderBuilder.class
    │   │       │   │       Provider.class
    │   │       │   │       User$UserBuilder.class
    │   │       │   │       User.class
    │   │       │   │       Wishlist$WishlistBuilder.class
    │   │       │   │       Wishlist.class
    │   │       │   │       
    │   │       │   ├───enums
    │   │       │   │       AddressType.class
    │   │       │   │       OrderStatus.class
    │   │       │   │       PaymentStatus.class
    │   │       │   │       Role.class
    │   │       │   │       
    │   │       │   └───repository
    │   │       │           AddressRepository.class
    │   │       │           CategoryRepository.class
    │   │       │           OrderItemRepository.class
    │   │       │           OrderRepository.class
    │   │       │           ProductImageRepository.class
    │   │       │           ProductRepository.class
    │   │       │           ProviderRepository.class
    │   │       │           UserRepository.class
    │   │       │           WishlistRepository.class
    │   │       │           
    │   │       ├───infrastructure
    │   │       │   ├───event
    │   │       │   │       OrderCreatedEvent.class
    │   │       │   │       OrderEventListener.class
    │   │       │   │       
    │   │       │   └───seeder
    │   │       │           DataSeeder.class
    │   │       │           
    │   │       └───presentation
    │   │           ├───advice
    │   │           │       ApiResponse$ApiResponseBuilder.class
    │   │           │       ApiResponse.class
    │   │           │       ErrorResponse$ErrorResponseBuilder.class
    │   │           │       ErrorResponse.class
    │   │           │       GlobalExceptionHandler.class
    │   │           │       ValidationErrorResponse$ValidationErrorResponseBuilder.class
    │   │           │       ValidationErrorResponse.class
    │   │           │       
    │   │           └───controller
    │   │                   AddressController.class
    │   │                   CategoryController.class
    │   │                   DashboardController.class
    │   │                   HealthController.class
    │   │                   OrderController.class
    │   │                   ProductController.class
    │   │                   ProviderController.class
    │   │                   UserController.class
    │   │                   WishlistController.class
    │   │                   
    │   └───db
    │       └───migration
    │               V10__seed_users.sql
    │               V11__seed_categories.sql
    │               V12__seed_providers.sql
    │               V13__seed_products.sql
    │               V14__seed_addresses.sql
    │               V15__seed_product_images.sql
    │               V16__seed_orders.sql
    │               V17__seed_order_items.sql
    │               V18__seed_wishlist.sql
    │               V1__create_users_table.sql
    │               V2__create_categories_table.sql
    │               V3__create_providers_table.sql
    │               V4__create_products_table.sql
    │               V5__create_addresses_table.sql
    │               V6__create_orders_table.sql
    │               V7__create_order_items_table.sql
    │               V8__create_wishlist_table.sql
    │               V9__create_product_images_table.sql
    │               
    ├───generated-sources
    │   └───annotations
    │       └───com
    │           └───store
    │               └───application
    │                   └───mapper
    │                           AddressMapperImpl.java
    │                           CategoryMapperImpl.java
    │                           OrderItemMapperImpl.java
    │                           OrderMapperImpl.java
    │                           ProductImageMapperImpl.java
    │                           ProductMapperImpl.java
    │                           ProviderMapperImpl.java
    │                           UserMapperImpl.java
    │                           WishlistMapperImpl.java
    │                           
    ├───generated-test-sources
    │   └───test-annotations
    ├───maven-status
    │   └───maven-compiler-plugin
    │       ├───compile
    │       │   └───default-compile
    │       │           createdFiles.lst
    │       │           inputFiles.lst
    │       │           
    │       └───testCompile
    │           └───default-testCompile
    │                   createdFiles.lst
    │                   inputFiles.lst
    │                   
    └───test-classes
        │   application-test.properties
        │   
        └───com
            └───store
                ├───mohammad_lyn
                │       MohammadLynApplicationTests.class
                │       
                └───presentation
                    └───controller
                            UserControllerTest.class


2. Core Entities
BaseEntity.java
@MappedSuperclass
@EntityListeners(AuditingEntityListener.class)
public abstract class BaseEntity {
    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @LastModifiedDate
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}

User.java
@Entity
@Table(name = "users")
public class User extends BaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false, unique = true)
    private String email;
    
    @Column(name = "password_hash", nullable = false)
    private String passwordHash;
    
    @Column(name = "first_name", nullable = false)
    private String firstName;
    
    @Column(name = "last_name", nullable = false)
    private String lastName;
    
    private String phone;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Role role;
    
    @Column(name = "is_active", nullable = false)
    private Boolean isActive = true;
    
    @Column(name = "email_verified", nullable = false)
    private Boolean emailVerified = false;
}

Provider.java
@Entity
@Table(name = "providers")
public class Provider extends BaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @OneToOne
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;
    
    @Column(name = "business_name", nullable = false)
    private String businessName;
    
    @Column(name = "business_registration_number")
    private String businessRegistrationNumber;
    
    @Column(name = "tax_id")
    private String taxId;
    
    private String website;
    
    @Column(name = "business_address", columnDefinition = "TEXT")
    private String businessAddress;
    
    @Column(name = "commission_rate", nullable = false, precision = 5, scale = 2)
    private BigDecimal commissionRate = BigDecimal.valueOf(10.00);
    
    @Column(name = "is_verified", nullable = false)
    private Boolean isVerified = false;
    
    @Column(name = "verification_date")
    private LocalDateTime verificationDate;
}

Category.java
@Entity
@Table(name = "categories")
public class Category extends BaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false, unique = true)
    private String name;
    
    @Column(nullable = false, unique = true)
    private String slug;
    
    @Column(columnDefinition = "TEXT")
    private String description;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "parent_id")
    private Category parent;
    
    @Column(name = "display_order", nullable = false)
    private Integer displayOrder = 0;
    
    @Column(name = "is_active", nullable = false)
    private Boolean isActive = true;
}

Product.java
@Entity
@Table(name = "products")
public class Product extends BaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "provider_id", nullable = false)
    private Provider provider;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id", nullable = false)
    private Category category;
    
    @Column(nullable = false)
    private String name;
    
    @Column(nullable = false, unique = true)
    private String slug;
    
    @Column(columnDefinition = "TEXT")
    private String description;
    
    @Column(name = "short_description")
    private String shortDescription;
    
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal price;
    
    @Column(name = "compare_at_price", precision = 10, scale = 2)
    private BigDecimal compareAtPrice;
    
    @Column(name = "cost_per_item", precision = 10, scale = 2)
    private BigDecimal costPerItem;
    
    @Column(unique = true)
    private String sku;
    
    private String barcode;
    
    @Column(name = "stock_quantity", nullable = false)
    private Integer stockQuantity = 0;
    
    @Column(name = "low_stock_threshold", nullable = false)
    private Integer lowStockThreshold = 10;
    
    @Column(precision = 8, scale = 2)
    private BigDecimal weight;
    
    @Column(name = "is_featured", nullable = false)
    private Boolean isFeatured = false;
    
    @Column(name = "is_active", nullable = false)
    private Boolean isActive = true;
    
    @Column(name = "is_deleted", nullable = false)
    private Boolean isDeleted = false;
}

ProductImage.java
@Entity
@Table(name = "product_images")
public class ProductImage extends BaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;
    
    @Column(name = "image_url", nullable = false)
    private String imageUrl;
    
    @Column(name = "alt_text")
    private String altText;
    
    @Column(name = "display_order", nullable = false)
    private Integer displayOrder = 0;
    
    @Column(name = "is_primary", nullable = false)
    private Boolean isPrimary = false;
}

Address.java
@Entity
@Table(name = "addresses")
public class Address extends BaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "address_type", nullable = false)
    private AddressType addressType;
    
    @Column(name = "full_name", nullable = false)
    private String fullName;
    
    @Column(nullable = false)
    private String phone;
    
    @Column(name = "address_line1", nullable = false)
    private String addressLine1;
    
    @Column(name = "address_line2")
    private String addressLine2;
    
    @Column(nullable = false)
    private String city;
    
    @Column(name = "state_province", nullable = false)
    private String stateProvince;
    
    @Column(name = "postal_code", nullable = false)
    private String postalCode;
    
    @Column(nullable = false)
    private String country = "USA";
    
    @Column(name = "is_default", nullable = false)
    private Boolean isDefault = false;
}

Order.java
@Entity
@Table(name = "orders")
public class Order extends BaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;
    
    @Column(name = "order_number", nullable = false, unique = true)
    private String orderNumber;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "order_status", nullable = false)
    private OrderStatus orderStatus = OrderStatus.PENDING;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "payment_status", nullable = false)
    private PaymentStatus paymentStatus = PaymentStatus.PENDING;
    
    @Column(name = "payment_method")
    private String paymentMethod;
    
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal subtotal;
    
    @Column(name = "tax_amount", nullable = false, precision = 10, scale = 2)
    private BigDecimal taxAmount = BigDecimal.ZERO;
    
    @Column(name = "shipping_cost", nullable = false, precision = 10, scale = 2)
    private BigDecimal shippingCost = BigDecimal.ZERO;
    
    @Column(name = "discount_amount", nullable = false, precision = 10, scale = 2)
    private BigDecimal discountAmount = BigDecimal.ZERO;
    
    @Column(name = "total_amount", nullable = false, precision = 10, scale = 2)
    private BigDecimal totalAmount;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "shipping_address_id", nullable = false)
    private Address shippingAddress

continue



Lyn

Order.java (continued)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "billing_address_id")
    private Address billingAddress;
    
    @Column(columnDefinition = "TEXT")
    private String notes;
    
    @Column(name = "cancelled_at")
    private LocalDateTime cancelledAt;
    
    @Column(name = "shipped_at")
    private LocalDateTime shippedAt;
    
    @Column(name = "delivered_at")
    private LocalDateTime deliveredAt;
    
    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<OrderItem> orderItems = new ArrayList<>();
}

OrderItem.java
@Entity
@Table(name = "order_items")
public class OrderItem extends BaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id", nullable = false)
    private Order order;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "provider_id", nullable = false)
    private Provider provider;
    
    @Column(name = "product_name", nullable = false)
    private String productName;
    
    @Column(name = "product_sku")
    private String productSku;
    
    @Column(nullable = false)
    private Integer quantity;
    
    @Column(name = "unit_price", nullable = false, precision = 10, scale = 2)
    private BigDecimal unitPrice;
    
    @Column(name = "total_price", nullable = false, precision = 10, scale = 2)
    private BigDecimal totalPrice;
}

Wishlist.java
@Entity
@Table(name = "wishlist", 
    uniqueConstraints = @UniqueConstraint(columnNames = {"user_id", "product_id"}))
public class Wishlist {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;
    
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now();
}

3. Enums
Role.java
public enum Role {
    USER,
    PROVIDER,
    ADMIN,
    SUPER_ADMIN
}

OrderStatus.java
public enum OrderStatus {
    PENDING,
    CONFIRMED,
    PROCESSING,
    SHIPPED,
    DELIVERED,
    CANCELLED,
    REFUNDED
}

PaymentStatus.java
public enum PaymentStatus {
    PENDING,
    PAID,
    FAILED,
    REFUNDED
}

AddressType.java
public enum AddressType {
    SHIPPING,
    BILLING
}

4. Repositories
UserRepository.java
@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email);
    boolean existsByEmail(String email);
    Page<User> findByRole(Role role, Pageable pageable);
    Page<User> findByIsActive(Boolean isActive, Pageable pageable);
    @Query("SELECT u FROM User u WHERE LOWER(u.firstName) LIKE LOWER(CONCAT('%', :searchTerm, '%')) " +
           "OR LOWER(u.lastName) LIKE LOWER(CONCAT('%', :searchTerm, '%')) " +
           "OR LOWER(u.email) LIKE LOWER(CONCAT('%', :searchTerm, '%'))")
    Page<User> searchUsers(@Param("searchTerm") String searchTerm, Pageable pageable);
    long countByRole(Role role);
}

CategoryRepository.java
@Repository
public interface CategoryRepository extends JpaRepository<Category, Long> {
    Optional<Category> findBySlug(String slug);
    boolean existsBySlug(String slug);
    @Query("SELECT c FROM Category c WHERE c.parent IS NULL AND c.isActive = true ORDER BY c.displayOrder ASC")
    List<Category> findRootCategories();
    @Query("SELECT c FROM Category c WHERE c.parent.id = :parentId AND c.isActive = true ORDER BY c.displayOrder ASC")
    List<Category> findByParentId(@Param("parentId") Long parentId);
    Page<Category> findByIsActive(Boolean isActive, Pageable pageable);
    long countByParentId(Long parentId);
}

ProviderRepository.java
@Repository
public interface ProviderRepository extends JpaRepository<Provider, Long> {
    Optional<Provider> findByUserId(Long userId);
    boolean existsByUserId(Long userId);
    Page<Provider> findByIsVerified(Boolean isVerified, Pageable pageable);
    @Query("SELECT p FROM Provider p WHERE LOWER(p.businessName) LIKE LOWER(CONCAT('%', :businessName, '%'))")
    Page<Provider> searchByBusinessName(@Param("businessName") String businessName, Pageable pageable);
    long countByIsVerified(Boolean isVerified);
}

ProductRepository.java
@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {
    Optional<Product> findBySlugAndIsDeletedFalse(String slug);
    Optional<Product> findBySkuAndIsDeletedFalse(String sku);
    boolean existsBySku(String sku);
    @Query("SELECT p FROM Product p WHERE p.category.id = :categoryId AND p.isActive = true AND p.isDeleted = false")
    Page<Product> findByCategoryId(@Param("categoryId") Long categoryId, Pageable pageable);
    @Query("SELECT p FROM Product p WHERE p.provider.id = :providerId AND p.isActive = true AND p.isDeleted = false")
    Page<Product> findByProviderId(@Param("providerId") Long providerId, Pageable pageable);
    @Query("SELECT p FROM Product p WHERE p.isFeatured = true AND p.isActive = true AND p.isDeleted = false")
    Page<Product> findFeaturedProducts(Pageable pageable);
    @Query("SELECT p FROM Product p WHERE p.price BETWEEN :minPrice AND :maxPrice AND p.isActive = true AND p.isDeleted = false")
    Page<Product> findByPriceRange(@Param("minPrice") BigDecimal minPrice, @Param("maxPrice") BigDecimal maxPrice, Pageable pageable);
    @Query("SELECT p FROM Product p WHERE (LOWER(p.name) LIKE LOWER(CONCAT('%', :searchTerm, '%')) " +
           "OR LOWER(p.description) LIKE LOWER(CONCAT('%', :searchTerm, '%'))) AND p.isActive = true AND p.isDeleted = false")
    Page<Product> searchProducts(@Param("searchTerm") String searchTerm, Pageable pageable);
    @Query("SELECT p FROM Product p WHERE p.stockQuantity <= p.lowStockThreshold " +
           "AND (:providerId IS NULL OR p.provider.id = :providerId) AND p.isActive = true AND p.isDeleted = false")
    List<Product> findLowStockProducts(@Param("providerId") Long providerId);
    long countByProviderId(Long providerId);
    long countByCategoryId(Long categoryId);
}

AddressRepository.java
@Repository
public interface AddressRepository extends JpaRepository<Address, Long> {
    List<Address> findByUserId(Long userId);
    List<Address> findByUserIdAndAddressType(Long userId, AddressType addressType);
    Optional<Address> findByUserIdAndAddressTypeAndIsDefaultTrue(Long userId, AddressType addressType);
    Optional<Address> findByUserIdAndIsDefaultTrue(Long userId);
    long countByUserId(Long userId);
    @Modifying
    @Query("UPDATE Address a SET a.isDefault = false WHERE a.user.id = :userId AND a.addressType = :addressType")
    void unsetDefaultAddresses(@Param("userId") Long userId, @Param("addressType") AddressType addressType);
    boolean existsByUserId(Long userId);
    void deleteByUserId(Long userId);
}

OrderRepository.java
@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {
    Optional<Order> findByOrderNumber(String orderNumber);
    Page<Order> findByUserIdOrderByCreatedAtDesc(Long userId, Pageable pageable);
    Page<Order> findByOrderStatus(OrderStatus orderStatus, Pageable pageable);
    Page<Order> findByUserIdAndOrderStatus(Long userId, OrderStatus orderStatus, Pageable pageable);
    @Query("SELECT DISTINCT o FROM Order o JOIN o.orderItems oi WHERE oi.provider.id = :providerId ORDER BY o.createdAt DESC")
    Page<Order> findOrdersByProviderId(@Param("providerId") Long providerId, Pageable pageable);
    long countByOrderStatus(OrderStatus orderStatus);
    long countByUserId(Long userId);
    @Query("SELECT COALESCE(SUM(o.totalAmount), 0) FROM Order o WHERE o.paymentStatus = 'PAID'")
    BigDecimal calculateTotalRevenue();
    @Query("SELECT COALESCE(SUM(o.totalAmount), 0) FROM Order o WHERE o.paymentStatus = 'PAID' " +
           "AND o.createdAt BETWEEN :startDate AND :endDate")
    BigDecimal calculateRevenueByDateRange(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);
}

OrderItemRepository.java
@Repository
public interface OrderItemRepository extends JpaRepository<OrderItem, Long> {
    List<OrderItem> findByOrderId(Long orderId);
    List<OrderItem> findByProductId(Long productId);
    List<OrderItem> findByProviderId(Long providerId);
    @Query("SELECT COALESCE(SUM(oi.totalPrice), 0) FROM OrderItem oi WHERE oi.provider.id = :providerId AND oi.order.paymentStatus = 'PAID'")
    BigDecimal calculateProviderRevenue(@Param("providerId") Long providerId);
}

WishlistRepository.java
@Repository
public interface WishlistRepository extends JpaRepository<Wishlist, Long> {
    Page<Wishlist> findByUserIdOrderByCreatedAtDesc(Long userId, Pageable pageable);
    List<Wishlist> findByUserId(Long userId);
    boolean existsByUserIdAndProductId(Long userId, Long productId);
    Optional<Wishlist> findByUserIdAndProductId(Long userId, Long productId);
    void deleteByUserIdAndProductId(Long userId, Long productId);
    long countByUserId(Long userId);
    void deleteByUserId(Long userId);
    long countByProductId(Long productId);
}

5. DTOs
UserRegistrationRequest.java
public class UserRegistrationRequest {
    @NotBlank @Email
    private String email;
    @NotBlank @Size(min = 8)
    @Pattern(regexp = "^(?=.*[0-9])(?=.*[a-z])(?=.*[A-Z])(?=.*[@#$%^&+=]).*$")
    private String password;
    @NotBlank
    private String confirmPassword;
    @NotBlank @Size(max = 50)
    private String firstName;
    @NotBlank @Size(max = 50)
    private String lastName;
    @Pattern(regexp = "^\\+?[1-9]\\d{1,14}$")
    private String phone;
}

UserResponse.java
public class UserResponse {
    private Long id;
    private String email;
    private String firstName;
    private String lastName;
    private String phone;
    private Role role;
    private Boolean isActive;
    private Boolean emailVerified;
    private LocalDateTime createdAt;
}

CategoryRequest.java
public class CategoryRequest {
    @NotBlank @Size(max = 100)
    private String name;
    @NotBlank @Size(max = 100)
    @Pattern(regexp = "^[a-z0-9]+(?:-[a-z0-9]+)*$")
    private String slug;
    private String description;
    private Long parentId;
    private Integer displayOrder;
    private Boolean isActive;
}

ProductRequest.java
public class ProductRequest {
    @NotNull
    private Long categoryId;
    @NotBlank @Size(max = 200)
    private String name;
    @NotBlank @Size(max = 200)
    @Pattern(regexp = "^[a-z0-9]+(?:-[a-z0-9]+)*$")
    private String slug;
    private String description;
    private String shortDescription;
    @NotNull @DecimalMin("0.01")
    private BigDecimal price;
    private BigDecimal compareAtPrice;
    private BigDecimal costPerItem;
    private String sku;
    private String barcode;
    @NotNull @Min(0)
    private Integer stockQuantity;
    private Integer lowStockThreshold;
    private BigDecimal weight;
    private Boolean isFeatured;
    private Boolean isActive;
}

OrderRequest.java
public class OrderRequest {
    @NotNull
    private Long shippingAddressId;
    private Long billingAddressId;
    @NotEmpty @Valid
    private List<OrderItemRequest> items;
    private String notes;
    @NotBlank
    private String paymentMethod;

    public static class OrderItemRequest {
        @NotNull
        private Long productId;
        @NotNull @Min(1) @Max(999)
        private Integer quantity;
    }
}

PageResponse.java
public class PageResponse<T> {
    private List<T> data;
    private int currentPage;
    private int totalPages;
    private long totalElements;
    private int pageSize;
    private boolean hasNext;
    private boolean hasPrevious;

    public static <T> PageResponse<T> of(Page<T> page) {
        return PageResponse.<T>builder()
                .data(page.getContent())
                .currentPage(page.getNumber())
                .totalPages(page.getTotalPages())
                .totalElements(page.getTotalElements())
                .pageSize(page.getSize())
                .hasNext(page.hasNext())
                .hasPrevious(page.hasPrevious())
                .build();
    }
}

6. Mappers
UserMapper.java
@Mapper(componentModel = "spring")
public interface UserMapper {
    UserResponse toResponse(User user);
    
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "passwordHash", ignore = true)
    @Mapping(target = "role", constant = "USER")
    User toEntity(UserRegistrationRequest request);
}

ProductMapper.java
@Mapper(componentModel = "spring", uses = {CategoryMapper.class, ProviderMapper.class})
public interface ProductMapper {
    @Mapping(target = "inStock", expression = "java(product.getStockQuantity() > 0)")
    @Mapping(target = "isLowStock", expression = "

continue



Lyn

    @Mapping(target = "isLowStock", expression = "java(product.getStockQuantity() <= product.getLowStockThreshold())")
    ProductResponse toResponse(Product product);
    
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "provider", ignore = true)
    @Mapping(target = "category", ignore = true)
    @Mapping(target = "isDeleted", constant = "false")
    Product toEntity(ProductRequest request);
}

OrderMapper.java
@Mapper(componentModel = "spring", uses = {OrderItemMapper.class, AddressMapper.class, UserMapper.class})
public interface OrderMapper {
    @Mapping(target = "customer", source = "user")
    @Mapping(target = "items", source = "orderItems")
    OrderResponse toResponse(Order order);
    
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "user", ignore = true)
    @Mapping(target = "orderNumber", ignore = true)
    @Mapping(target = "orderItems", ignore = true)
    Order toEntity(OrderRequest request);
}

OrderItemMapper.java
@Mapper(componentModel = "spring", uses = {ProviderMapper.class})
public interface OrderItemMapper {
    @Mapping(target = "productId", source = "product.id")
    @Mapping(target = "productSlug", source = "product.slug")
    OrderItemResponse toResponse(OrderItem orderItem);
    
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "order", ignore = true)
    @Mapping(target = "productName", source = "product.name")
    @Mapping(target = "productSku", source = "product.sku")
    @Mapping(target = "unitPrice", source = "product.price")
    @Mapping(target = "totalPrice", expression = "java(product.getPrice().multiply(java.math.BigDecimal.valueOf(quantity)))")
    OrderItem createFromProduct(Product product, Integer quantity);
}

7. Services
UserService.java
@Service
@Transactional(readOnly = true)
public class UserService {
    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public UserResponse registerUser(UserRegistrationRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateResourceException("User", "email", request.getEmail());
        }
        if (!request.getPassword().equals(request.getConfirmPassword())) {
            throw new IllegalArgumentException("Passwords do not match");
        }
        
        User user = userMapper.toEntity(request);
        user.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        user.setRole(Role.USER);
        
        User savedUser = userRepository.save(user);
        return userMapper.toResponse(savedUser);
    }

    public UserResponse authenticateUser(UserLoginRequest request) {
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new ResourceNotFoundException("User", "email", request.getEmail()));
        
        if (!user.getIsActive()) {
            throw new IllegalArgumentException("Account is inactive");
        }
        if (!passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
            throw new IllegalArgumentException("Invalid credentials");
        }
        
        return userMapper.toResponse(user);
    }

    public PageResponse<UserResponse> getAllUsers(Pageable pageable) {
        Page<User> users = userRepository.findAll(pageable);
        return PageResponse.of(users.map(userMapper::toResponse));
    }
}

ProductService.java
@Service
@Transactional(readOnly = true)
public class ProductService {
    private final ProductRepository productRepository;
    private final ProviderRepository providerRepository;
    private final CategoryRepository categoryRepository;
    private final ProductMapper productMapper;

    @Transactional
    public ProductResponse createProduct(ProductRequest request, Long providerId) {
        Provider provider = providerRepository.findById(providerId)
                .orElseThrow(() -> new ResourceNotFoundException("Provider", "id", providerId));
        
        if (!provider.getIsVerified()) {
            throw new ValidationException("Only verified providers can add products");
        }
        
        Category category = categoryRepository.findById(request.getCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Category", "id", request.getCategoryId()));
        
        if (request.getSku() != null && productRepository.existsBySku(request.getSku())) {
            throw new DuplicateResourceException("Product", "SKU", request.getSku());
        }
        
        Product product = productMapper.toEntity(request);
        product.setProvider(provider);
        product.setCategory(category);
        
        Product savedProduct = productRepository.save(product);
        return productMapper.toResponse(savedProduct);
    }

    public ProductResponse getProductById(Long productId) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product", "id", productId));
        
        if (product.getIsDeleted()) {
            throw new ResourceNotFoundException("Product", "id", productId);
        }
        
        return productMapper.toResponse(product);
    }

    public PageResponse<ProductResponse> searchProducts(String searchTerm, Pageable pageable) {
        Page<Product> products = productRepository.searchProducts(searchTerm, pageable);
        return PageResponse.of(products.map(productMapper::toResponse));
    }

    @Transactional
    public void updateStock(Long productId, Integer quantity, Long providerId) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product", "id", productId));
        
        if (!product.getProvider().getId().equals(providerId)) {
            throw new UnauthorizedException("You can only update your own products");
        }
        
        product.setStockQuantity(quantity);
        productRepository.save(product);
    }
}

OrderService.java
@Service
@Transactional(readOnly = true)
public class OrderService {
    private final OrderRepository orderRepository;
    private final UserRepository userRepository;
    private final AddressRepository addressRepository;
    private final ProductRepository productRepository;
    private final OrderMapper orderMapper;
    private final OrderItemMapper orderItemMapper;
    
    private static final BigDecimal TAX_RATE = BigDecimal.valueOf(0.08);
    private static final BigDecimal FREE_SHIPPING_THRESHOLD = BigDecimal.valueOf(50.00);
    private static final BigDecimal STANDARD_SHIPPING_COST = BigDecimal.valueOf(9.99);

    @Transactional
    public OrderResponse createOrder(OrderRequest request, Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));
        
        Address shippingAddress = addressRepository.findById(request.getShippingAddressId())
                .orElseThrow(() -> new ResourceNotFoundException("Address", "id", request.getShippingAddressId()));
        
        Order order = orderMapper.toEntity(request);
        order.setUser(user);
        order.setShippingAddress(shippingAddress);
        order.setOrderNumber(generateOrderNumber());
        
        List<OrderItem> orderItems = new ArrayList<>();
        BigDecimal subtotal = BigDecimal.ZERO;
        
        for (OrderRequest.OrderItemRequest itemRequest : request.getItems()) {
            Product product = productRepository.findById(itemRequest.getProductId())
                    .orElseThrow(() -> new ResourceNotFoundException("Product", "id", itemRequest.getProductId()));
            
            if (product.getStockQuantity() < itemRequest.getQuantity()) {
                throw new InsufficientStockException(product.getName(), itemRequest.getQuantity(), product.getStockQuantity());
            }
            
            OrderItem orderItem = orderItemMapper.createFromProduct(product, itemRequest.getQuantity());
            orderItem.setOrder(order);
            orderItems.add(orderItem);
            
            product.setStockQuantity(product.getStockQuantity() - itemRequest.getQuantity());
            productRepository.save(product);
            
            subtotal = subtotal.add(orderItem.getTotalPrice());
        }
        
        order.setOrderItems(orderItems);
        order.setSubtotal(subtotal);
        order.setTaxAmount(subtotal.multiply(TAX_RATE));
        order.setShippingCost(calculateShippingCost(subtotal));
        order.setTotalAmount(subtotal.add(order.getTaxAmount()).add(order.getShippingCost()));
        
        Order savedOrder = orderRepository.save(order);
        return orderMapper.toResponse(savedOrder);
    }

    public PageResponse<OrderResponse> getUserOrders(Long userId, Pageable pageable) {
        Page<Order> orders = orderRepository.findByUserIdOrderByCreatedAtDesc(userId, pageable);
        return PageResponse.of(orders.map(orderMapper::toResponse));
    }

    @Transactional
    public OrderResponse updateOrderStatus(Long orderId, OrderStatus newStatus) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order", "id", orderId));
        
        order.setOrderStatus(newStatus);
        
        if (newStatus == OrderStatus.SHIPPED) {
            order.setShippedAt(LocalDateTime.now());
        } else if (newStatus == OrderStatus.DELIVERED) {
            order.setDeliveredAt(LocalDateTime.now());
        }
        
        Order updatedOrder = orderRepository.save(order);
        return orderMapper.toResponse(updatedOrder);
    }

    private String generateOrderNumber() {
        return "ORD-" + LocalDateTime.now().getYear() + "-" + 
               String.format("%06d", UUID.randomUUID().hashCode() & 0xFFFFFF);
    }

    private BigDecimal calculateShippingCost(BigDecimal subtotal) {
        return subtotal.compareTo(FREE_SHIPPING_THRESHOLD) >= 0 ? BigDecimal.ZERO : STANDARD_SHIPPING_COST;
    }
}

WishlistService.java
@Service
@Transactional(readOnly = true)
public class WishlistService {
    private final WishlistRepository wishlistRepository;
    private final UserRepository userRepository;
    private final ProductRepository productRepository;
    private final WishlistMapper wishlistMapper;

    @Transactional
    public WishlistResponse addToWishlist(Long productId, Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));
        
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product", "id", productId));
        
        if (wishlistRepository.existsByUserIdAndProductId(userId, productId)) {
            throw new DuplicateResourceException("Product already in wishlist");
        }
        
        Wishlist wishlist = Wishlist.builder()
                .user(user)
                .product(product)
                .build();
        
        Wishlist savedWishlist = wishlistRepository.save(wishlist);
        return wishlistMapper.toResponse(savedWishlist);
    }

    @Transactional
    public void removeFromWishlist(Long productId, Long userId) {
        wishlistRepository.deleteByUserIdAndProductId(userId, productId);
    }

    public PageResponse<WishlistResponse> getUserWishlist(Long userId, Pageable pageable) {
        Page<Wishlist> wishlist = wishlistRepository.findByUserIdOrderByCreatedAtDesc(userId, pageable);
        return PageResponse.of(wishlist.map(wishlistMapper::toResponse));
    }

    public boolean isInWishlist(Long productId, Long userId) {
        return wishlistRepository.existsByUserIdAndProductId(userId, productId);
    }
}

8. Controllers
UserController.java
@RestController
@RequestMapping("/api/v1/users")
public class UserController {
    private final UserService userService;

    @PostMapping("/register")
    public ResponseEntity<UserResponse> register(@Valid @RequestBody UserRegistrationRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(userService.registerUser(request));
    }

    @PostMapping("/login")
    public ResponseEntity<UserResponse> login(@Valid @RequestBody UserLoginRequest request) {
        return ResponseEntity.ok(userService.authenticateUser(request));
    }

    @GetMapping("/{id}")
    public ResponseEntity<UserResponse> getUserById(@PathVariable Long id) {
        return ResponseEntity.ok(userService.getUserById(id));
    }

    @GetMapping
    public ResponseEntity<PageResponse<UserResponse>> getAllUsers(Pageable pageable) {
        return ResponseEntity.ok(userService.getAllUsers(pageable));
    }
}

ProductController.java
@RestController
@RequestMapping("/api/v1/products")
public class ProductController {
    private final ProductService productService;

    @PostMapping
    public ResponseEntity<ProductResponse> createProduct(@Valid @RequestBody ProductRequest request, @RequestParam Long providerId) {
        return ResponseEntity.status(HttpStatus.CREATED).body(productService.createProduct(request, providerId));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProductResponse> getProductById(@PathVariable Long id) {
        return ResponseEntity.ok(productService.getProductById(id));
    }

    @GetMapping("/search")
    public ResponseEntity<PageResponse<ProductResponse>> searchProducts(@RequestParam String term, Pageable pageable) {
        return ResponseEntity.ok(productService.searchProducts(term, pageable));
    }

    @GetMapping("/featured")
    public ResponseEntity<PageResponse<ProductResponse>> getFeaturedProducts(Pageable pageable) {
        return ResponseEntity.ok(productService.getFeaturedProducts(pageable));
    }

    @PatchMapping("/{id}/stock")
    public ResponseEntity<Void> updateStock(@PathVariable Long id, @RequestParam Integer quantity, @RequestParam Long providerId) {
        productService.updateStock(id, quantity, providerId);
        return ResponseEntity.noContent().build();
    }
}

OrderController.java
@RestController
@RequestMapping("/api/v1/orders")
public class OrderController {
    private final OrderService orderService;

    @PostMapping
    public ResponseEntity<OrderResponse> createOrder(@Valid @RequestBody OrderRequest request, @RequestParam Long userId) {
        return ResponseEntity.status(HttpStatus.CREATED).body(orderService.createOrder(request, userId));
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<PageResponse<OrderResponse>> getUserOrders(@PathVariable Long userId, Pageable pageable) {
        return ResponseEntity.ok(orderService.getUserOrders(userId, pageable));
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<OrderResponse> updateOrderStatus(@PathVariable Long id, @RequestParam OrderStatus status) {
        return ResponseEntity.ok(orderService.updateOrderStatus(id, status));
    }
}

WishlistController.java
@RestController
@RequestMapping("/api/v1/wishlist")
public class WishlistController {
    private final WishlistService wishlistService;

    @PostMapping("/{productId}")
    public ResponseEntity<WishlistResponse> addToWishlist(@PathVariable Long productId, @RequestParam Long userId) {
        return ResponseEntity.status(HttpStatus.CREATED).body(wishlistService.addToWishlist(productId, userId));
    }

    @DeleteMapping("/{productId}")
    public ResponseEntity<Void> removeFromWishlist(@PathVariable

continue



Lyn

    @DeleteMapping("/{productId}")
    public ResponseEntity<Void> removeFromWishlist(@PathVariable Long productId, @RequestParam Long userId) {
        wishlistService.removeFromWishlist(productId, userId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<PageResponse<WishlistResponse>> getUserWishlist(@PathVariable Long userId, Pageable pageable) {
        return ResponseEntity.ok(wishlistService.getUserWishlist(userId, pageable));
    }

    @GetMapping("/check/{productId}")
    public ResponseEntity<Boolean> isInWishlist(@PathVariable Long productId, @RequestParam Long userId) {
        return ResponseEntity.ok(wishlistService.isInWishlist(productId, userId));
    }
}

9. Exception Handling
Custom Exceptions
public class ResourceNotFoundException extends RuntimeException {
    public ResourceNotFoundException(String resourceName, String fieldName, Object fieldValue) {
        super(String.format("%s not found with %s: '%s'", resourceName, fieldName, fieldValue));
    }
}

public class DuplicateResourceException extends RuntimeException {
    public DuplicateResourceException(String resourceName, String fieldName, Object fieldValue) {
        super(String.format("%s already exists with %s: '%s'", resourceName, fieldName, fieldValue));
    }
}

public class ValidationException extends RuntimeException {
    public ValidationException(String message) {
        super(message);
    }
}

public class UnauthorizedException extends RuntimeException {
    public UnauthorizedException(String message) {
        super(message);
    }
}

public class InsufficientStockException extends RuntimeException {
    public InsufficientStockException(String productName, int requested, int available) {
        super(String.format("Insufficient stock for '%s'. Requested: %d, Available: %d", 
                            productName, requested, available));
    }
}

GlobalExceptionHandler.java
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleResourceNotFoundException(ResourceNotFoundException ex, WebRequest request) {
        ErrorResponse error = ErrorResponse.builder()
                .timestamp(LocalDateTime.now())
                .status(HttpStatus.NOT_FOUND.value())
                .error("Not Found")
                .message(ex.getMessage())
                .path(request.getDescription(false).replace("uri=", ""))
                .build();
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
    }

    @ExceptionHandler(DuplicateResourceException.class)
    public ResponseEntity<ErrorResponse> handleDuplicateResourceException(DuplicateResourceException ex, WebRequest request) {
        ErrorResponse error = ErrorResponse.builder()
                .timestamp(LocalDateTime.now())
                .status(HttpStatus.CONFLICT.value())
                .error("Conflict")
                .message(ex.getMessage())
                .path(request.getDescription(false).replace("uri=", ""))
                .build();
        return ResponseEntity.status(HttpStatus.CONFLICT).body(error);
    }

    @ExceptionHandler(ValidationException.class)
    public ResponseEntity<ErrorResponse> handleValidationException(ValidationException ex, WebRequest request) {
        ErrorResponse error = ErrorResponse.builder()
                .timestamp(LocalDateTime.now())
                .status(HttpStatus.BAD_REQUEST.value())
                .error("Validation Error")
                .message(ex.getMessage())
                .path(request.getDescription(false).replace("uri=", ""))
                .build();
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
    }

    @ExceptionHandler(UnauthorizedException.class)
    public ResponseEntity<ErrorResponse> handleUnauthorizedException(UnauthorizedException ex, WebRequest request) {
        ErrorResponse error = ErrorResponse.builder()
                .timestamp(LocalDateTime.now())
                .status(HttpStatus.FORBIDDEN.value())
                .error("Forbidden")
                .message(ex.getMessage())
                .path(request.getDescription(false).replace("uri=", ""))
                .build();
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(error);
    }

    @ExceptionHandler(InsufficientStockException.class)
    public ResponseEntity<ErrorResponse> handleInsufficientStockException(InsufficientStockException ex, WebRequest request) {
        ErrorResponse error = ErrorResponse.builder()
                .timestamp(LocalDateTime.now())
                .status(HttpStatus.BAD_REQUEST.value())
                .error("Insufficient Stock")
                .message(ex.getMessage())
                .path(request.getDescription(false).replace("uri=", ""))
                .build();
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ValidationErrorResponse> handleMethodArgumentNotValidException(MethodArgumentNotValidException ex, WebRequest request) {
        Map<String, String> errors = new HashMap<>();
        ex.getBindingResult().getAllErrors().forEach(error -> {
            String fieldName = ((FieldError) error).getField();
            String errorMessage = error.getDefaultMessage();
            errors.put(fieldName, errorMessage);
        });

        ValidationErrorResponse error = ValidationErrorResponse.builder()
                .timestamp(LocalDateTime.now())
                .status(HttpStatus.BAD_REQUEST.value())
                .error("Validation Failed")
                .message("Input validation failed")
                .path(request.getDescription(false).replace("uri=", ""))
                .errors(errors)
                .build();
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
    }
}

ErrorResponse.java
@Data
@Builder
public class ErrorResponse {
    private LocalDateTime timestamp;
    private int status;
    private String error;
    private String message;
    private String path;
}

ValidationErrorResponse.java
@Data
@Builder
public class ValidationErrorResponse {
    private LocalDateTime timestamp;
    private int status;
    private String error;
    private String message;
    private String path;
    private Map<String, String> errors;
}

10. Configuration
SecurityConfig.java
@Configuration
public class SecurityConfig {
    
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}

JpaAuditingConfig.java
@Configuration
@EnableJpaAuditing
public class JpaAuditingConfig {
}

WebConfig.java
@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/api/**")
                .allowedOrigins("http://localhost:3000", "http://localhost:4200")
                .allowedMethods("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS")
                .allowedHeaders("*")
                .allowCredentials(true)
                .maxAge(3600);
    }
}

AsyncConfig.java
@Configuration
@EnableAsync
public class AsyncConfig {
}

11. Application Properties
spring.application.name=store
server.port=8082

# MySQL
spring.datasource.url=jdbc:mysql://localhost:3306/store?createDatabaseIfNotExist=true
spring.datasource.username=root
spring.datasource.password=
spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver

# JPA/Hibernate
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.MySQL8Dialect
spring.jpa.properties.hibernate.format_sql=true

# Flyway
spring.flyway.enabled=true
spring.flyway.locations=classpath:db/migration
spring.flyway.baseline-on-migrate=true

# HikariCP
spring.datasource.hikari.maximum-pool-size=10
spring.datasource.hikari.minimum-idle=2

# DevTools
spring.devtools.restart.enabled=true
spring.devtools.livereload.enabled=true

# Jackson
spring.jackson.serialization.write-dates-as-timestamps=false
spring.jackson.time-zone=UTC

# Logging
logging.level.com.store=DEBUG
logging.level.org.springframework.web=INFO
logging.level.org.hibernate.SQL=DEBUG

12. Key Relationships
Entity Relationships
User ↔ Provider: One-to-One

User can be a Provider
Provider profile extends User entity
Provider ↔ Product: One-to-Many

Provider owns multiple Products
Each Product belongs to one Provider
Category ↔ Category: Self-referencing (Parent-Child)

Category can have parent Category
Supports hierarchical categorization
Category ↔ Product: One-to-Many

Category contains multiple Products
Each Product belongs to one Category
User ↔ Address: One-to-Many

User has multiple Addresses
Each Address belongs to one User
User ↔ Order: One-to-Many

User places multiple Orders
Each Order belongs to one User
Order ↔ OrderItem: One-to-Many (Cascade ALL)

Order contains multiple OrderItems
OrderItems deleted when Order deleted
Product ↔ OrderItem: Many-to-One (Historical)

OrderItem snapshots Product data
Preserves data even if Product deleted
User ↔ Wishlist ↔ Product: Many-to-Many

User can wishlist multiple Products
Product can be in multiple wishlists
Product ↔ ProductImage: One-to-Many

Product has multiple images
Images ordered by display_order
13. Database Schema Summary
Tables (9 total):
users - Authentication & user profiles
providers - Business partner profiles
categories - Hierarchical product categorization
products - Product catalog with inventory
product_images - Product image gallery
addresses - User address book
orders - Order headers with financial data
order_items - Order line items (snapshots)
wishlist - User saved products
Key Features:
Soft Deletes: Products use is_deleted flag
Audit Trails: All entities have created_at/updated_at
Indexing: Foreign keys, unique constraints, search columns
Constraints: Unique constraints prevent duplicates
Cascading: Order → OrderItems cascade delete
14. API Endpoints Summary
Authentication
POST /api/v1/users/register - User registration
POST /api/v1/users/login - User login
Products
GET /api/v1/products - List products
GET /api/v1/products/{id} - Get product
POST /api/v1/products - Create product
GET /api/v1/products/search?term= - Search products
GET /api/v1/products/featured - Featured products
Orders
POST /api/v1/orders - Create order
GET /api/v1/orders/user/{userId} - User orders
PATCH /api/v1/orders/{id}/status - Update status
Wishlist
POST /api/v1/wishlist/{productId} - Add to wishlist
DELETE /api/v1/wishlist/{productId} - Remove from wishlist
GET /api/v1/wishlist/user/{userId} - Get wishlist
Categories
GET /api/v1/categories - List categories
GET /api/v1/categories/root - Root categories
POST /api/v1/categories - Create category
continue



Lyn

15. Business Logic Patterns
Order Creation Flow
1. Validate user and addresses
2. For each order item:
   - Validate product exists and is active
   - Check stock availability
   - Create OrderItem with snapshot data
   - Reduce product stock
3. Calculate financials:
   - Subtotal = sum of item totals
   - Tax = subtotal × 0.08
   - Shipping = $9.99 (free if subtotal > $50)
   - Total = subtotal + tax + shipping - discount
4. Generate order number
5. Save order with items (cascade)

Product Stock Management
- Low stock alert: quantity <= lowStockThreshold
- Out of stock: quantity = 0
- Stock reduced on order creation
- Stock restored on order cancellation
- Provider-specific low stock queries

Wishlist Toggle Pattern
if (exists) {
    remove();
    return null;
} else {
    add();
    return WishlistResponse;
}

Address Default Management
- First address auto-set as default
- Setting new default unsets previous
- Deleting default promotes next address
- Type-specific defaults (SHIPPING/BILLING)

16. Service Layer Responsibilities
UserService
User registration with password hashing
Authentication with BCrypt verification
Account activation/deactivation
Role-based user queries
User search functionality
ProductService
Product CRUD operations
Provider ownership validation
Category association
Stock management
Search and filtering
Featured product management
Low stock alerts
OrderService
Order creation with validation
Stock deduction
Financial calculations
Order status management
Provider-specific order queries
Revenue calculations
WishlistService
Add/remove products
Duplicate prevention
Wishlist queries
Product popularity analytics
CategoryService
Hierarchical category management
Parent-child relationship handling
Slug uniqueness validation
Circular reference prevention
ProviderService
Provider registration (User + Provider)
Verification workflow
Commission rate management
Business profile updates
AddressService
Address CRUD operations
Default address management
Address limit enforcement (max 10)
Type-based filtering
Ownership validation
17. Validation Rules
User Registration
Email: Valid format, unique
Password: Min 8 chars, must contain uppercase, lowercase, digit, special char
Password confirmation must match
Phone: E.164 format
Product Creation
Must belong to verified provider
Category must exist and be active
SKU must be unique (if provided)
Price must be > 0
Stock quantity >= 0
Compare price >= selling price
Order Creation
User must exist and be active
Shipping address must belong to user
Each product must be available and active
Stock must be sufficient for quantity
Payment method required
Category Management
Slug must be lowercase with hyphens
Cannot be own parent
Cannot create circular references
Cannot delete if has child categories
18. Security Considerations
Password Security
- BCrypt hashing (10 rounds)
- Password never returned in responses
- Stored as passwordHash in database

Ownership Validation
// Provider can only modify own products
if (!product.getProvider().getId().equals(providerId)) {
    throw new UnauthorizedException();
}

// User can only access own addresses
if (!address.getUser().getId().equals(userId)) {
    throw new UnauthorizedException();
}

Soft Deletes
// Products marked as deleted, not removed
product.setIsDeleted(true);
product.setIsActive(false);

// Preserves order history
// Query filters exclude deleted products

19. Data Integrity
Cascade Operations
@OneToMany(cascade = CascadeType.ALL, orphanRemoval = true)
private List<OrderItem> orderItems;
// Deleting Order automatically deletes all OrderItems

Unique Constraints
@Table(uniqueConstraints = @UniqueConstraint(columnNames = {"user_id", "product_id"}))
// Database-level duplicate prevention for wishlist

Audit Timestamps
@CreatedDate - Auto-populated on INSERT
@LastModifiedDate - Auto-updated on UPDATE
// Inherited from BaseEntity

Snapshot Pattern
// OrderItem stores product data at purchase time
orderItem.setProductName(product.getName());
orderItem.setUnitPrice(product.getPrice());
// Historical accuracy preserved

20. Query Optimization
Indexes
@Index(name = "idx_email", columnList = "email")
@Index(name = "idx_slug", columnList = "slug")
@Index(name = "idx_sku", columnList = "sku")
@Index(name = "idx_active_featured", columnList = "is_active, is_featured")
// Composite index for common query patterns

Lazy Loading
@ManyToOne(fetch = FetchType.LAZY)
// Relationships loaded on-demand
// Reduces initial query overhead

Pagination
Page<Product> products = productRepository.findAll(pageable);
// Prevents loading entire dataset
// Supports sorting and page size control

21. Transaction Management
Read-Only Transactions
@Transactional(readOnly = true) // Class level
public class ProductService {
    // All queries optimized for read-only
    
    @Transactional // Override for writes
    public ProductResponse createProduct(...) {
        // Write operation
    }
}

Atomic Operations
@Transactional
public OrderResponse createOrder(...) {
    // All operations succeed or all rollback
    // Stock updates
    // Order creation
    // OrderItem creation
}

22. Error Response Format
Standard Error
{
  "timestamp": "2024-01-20T10:30:00",
  "status": 404,
  "error": "Not Found",
  "message": "Product not found with id: '123'",
  "path": "/api/v1/products/123"
}

Validation Error
{
  "timestamp": "2024-01-20T10:30:00",
  "status": 400,
  "error": "Validation Failed",
  "message": "Input validation failed",
  "path": "/api/v1/products",
  "errors": {
    "name": "Product name is required",
    "price": "Price must be greater than 0"
  }
}

23. Pagination Response Format
{
  "data": [...],
  "currentPage": 0,
  "totalPages": 5,
  "totalElements": 48,
  "pageSize": 10,
  "hasNext": true,
  "hasPrevious": false
}

24. Constants
public final class AppConstants {
    public static final String API_VERSION = "v1";
    public static final String API_BASE_PATH = "/api/v1";
    
    public static final int DEFAULT_PAGE_SIZE = 10;
    public static final int MAX_PAGE_SIZE = 100;
    public static final int MAX_ADDRESSES_PER_USER = 10;
    
    public static final BigDecimal TAX_RATE = BigDecimal.valueOf(0.08);
    public static final BigDecimal FREE_SHIPPING_THRESHOLD = BigDecimal.valueOf(50.00);
    public static final BigDecimal STANDARD_SHIPPING_COST = BigDecimal.valueOf(9.99);
    
    public static final String ORDER_NUMBER_PREFIX = "ORD-";
}

25. Role-Based Access
public enum Role {
    USER,        // Browse, purchase, wishlist
    PROVIDER,    // Manage own products, view own orders
    ADMIN,       // Manage catalog, users, operations
    SUPER_ADMIN  // Create admins/providers, full access
}

Planned Authorization Matrix
USER: Create orders, manage wishlist, update profile
PROVIDER: CRUD own products, view own orders, update stock
ADMIN: Manage categories, verify providers, view all orders
SUPER_ADMIN: Create admin/provider accounts, system config
26. Event System
OrderCreatedEvent
@Async
@EventListener
public void handleOrderCreated(OrderCreatedEvent event) {
    // Send email notification
    // Update analytics
    // Notify providers
}

27. MapStruct Configuration
@Mapper(componentModel = "spring", 
        uses = {CategoryMapper.class, ProviderMapper.class},
        unmappedTargetPolicy = ReportingPolicy.IGNORE)

Key Features:
Spring integration via componentModel
Mapper composition via uses
Compile-time code generation
Type-safe conversions
Expression support for computed fields
28. Computed Fields
// In ProductResponse
@Mapping(target = "inStock", expression = "java(product.getStockQuantity() > 0)")
@Mapping(target = "isLowStock", expression = "java(product.getStockQuantity() <= product.getLowStockThreshold())")

29. Repository Query Patterns
Derived Query Methods
Optional<User> findByEmail(String email);
boolean existsByEmail(String email);
Page<Product> findByIsActive(Boolean isActive, Pageable pageable);

JPQL Queries
@Query("SELECT p FROM Product p WHERE p.price BETWEEN :minPrice AND :maxPrice")
Page<Product> findByPriceRange(@Param("minPrice") BigDecimal minPrice, 
                                @Param("maxPrice") BigDecimal maxPrice, 
                                Pageable pageable);

Native Queries
@Query(value = "SELECT * FROM orders ORDER BY created_at DESC LIMIT :limit", 
       nativeQuery = true)
List<Order> findRecentOrders(@Param("limit") int limit);

Modifying Queries
@Modifying
@Query("UPDATE Address a SET a.isDefault = false WHERE a.user.id = :userId")
void unsetDefaultAddresses(@Param("userId") Long userId);

30. Application Entry Point
MohammadLynApplication.java
@SpringBootApplication
public class MohammadLynApplication {
    public static void main(String[] args) {
        SpringApplication.run(MohammadLynApplication.class, args);
    }
}

31. Dependency Summary
Core Dependencies
Spring Boot 3.3.5
Spring Data JPA
Spring Web
Spring Validation
Spring Security (PasswordEncoder only)
Database
MySQL Connector
Flyway (migrations)
HikariCP (connection pooling)
Utilities
Lombok (boilerplate reduction)
MapStruct 1.5.5 (DTO mapping)
Jackson (JSON serialization)
Development
Spring DevTools (hot reload)
H2 (testing)
32. File Structure Summary
Total Files: ~100+
- Entities: 10 (including BaseEntity)
- Enums: 4
- Repositories: 9
- DTOs: 21 (Request + Response)
- Mappers: 9
- Services: 7
- Controllers: 9
- Exception Classes: 8
- Config Classes: 4
- SQL Migrations: 18
33. Development Workflow
Database First: Flyway migrations create schema
Entity Layer: JPA entities map to tables
Repository Layer: Spring Data repositories
DTO Layer: Request/Response objects
Mapper Layer: MapStruct converters
Service Layer: Business logic
Controller Layer: REST endpoints
Exception Handling: Global error management
34. Testing Strategy
Unit Tests
Service layer logic
Mapper conversions
Validation rules
Integration Tests
Repository queries
Controller endpoints
Transaction behavior
Test Configuration
spring.datasource.url=jdbc:h2:mem:testdb
spring.jpa.hibernate.ddl-auto=create-drop
spring.flyway.enabled=false

Project Status: Backend foundation complete with 9 entities, full CRUD operations, business logic implementation, and RESTful API endpoints. Ready for security layer integration (JWT) and production deployment configuration.

continue



Lyn

35. Advanced Query Patterns
Complex Filtering
// ProductRepository - Multiple criteria
@Query("SELECT p FROM Product p WHERE " +
       "(:categoryId IS NULL OR p.category.id = :categoryId) AND " +
       "(:providerId IS NULL OR p.provider.id = :providerId) AND " +
       "(:minPrice IS NULL OR p.price >= :minPrice) AND " +
       "(:maxPrice IS NULL OR p.price <= :maxPrice) AND " +
       "p.isActive = true AND p.isDeleted = false")
Page<Product> findWithFilters(
    @Param("categoryId") Long categoryId,
    @Param("providerId") Long providerId,
    @Param("minPrice") BigDecimal minPrice,
    @Param("maxPrice") BigDecimal maxPrice,
    Pageable pageable
);

Aggregation Queries
// OrderItemRepository - Sales analytics
@Query("SELECT oi.product.id, SUM(oi.quantity), SUM(oi.totalPrice) " +
       "FROM OrderItem oi WHERE oi.order.paymentStatus = 'PAID' " +
       "GROUP BY oi.product.id ORDER BY SUM(oi.quantity) DESC")
List<Object[]> getProductSalesStatistics();

// OrderRepository - Revenue by period
@Query("SELECT DATE(o.createdAt), SUM(o.totalAmount) " +
       "FROM Order o WHERE o.paymentStatus = 'PAID' " +
       "AND o.createdAt BETWEEN :startDate AND :endDate " +
       "GROUP BY DATE(o.createdAt) ORDER BY DATE(o.createdAt)")
List<Object[]> getDailyRevenue(
    @Param("startDate") LocalDateTime startDate,
    @Param("endDate") LocalDateTime endDate
);

Projection Queries
// Interface-based projection for performance
public interface ProductSummary {
    Long getId();
    String getName();
    BigDecimal getPrice();
    Integer getStockQuantity();
}

@Query("SELECT p.id as id, p.name as name, p.price as price, " +
       "p.stockQuantity as stockQuantity FROM Product p")
List<ProductSummary> findAllSummaries();

36. Service Layer Design Patterns
Template Method Pattern
public abstract class BaseService<T, ID> {
    protected abstract JpaRepository<T, ID> getRepository();
    protected abstract String getResourceName();
    
    public T findById(ID id) {
        return getRepository().findById(id)
            .orElseThrow(() -> new ResourceNotFoundException(getResourceName(), "id", id));
    }
    
    public void delete(ID id) {
        T entity = findById(id);
        getRepository().delete(entity);
    }
}

Strategy Pattern
// Shipping cost calculation strategies
public interface ShippingStrategy {
    BigDecimal calculateCost(BigDecimal subtotal);
}

public class StandardShipping implements ShippingStrategy {
    public BigDecimal calculateCost(BigDecimal subtotal) {
        return subtotal.compareTo(BigDecimal.valueOf(50)) >= 0 
            ? BigDecimal.ZERO 
            : BigDecimal.valueOf(9.99);
    }
}

public class ExpressShipping implements ShippingStrategy {
    public BigDecimal calculateCost(BigDecimal subtotal) {
        return BigDecimal.valueOf(19.99);
    }
}

Factory Pattern
public class OrderNumberGenerator {
    public static String generate(OrderType type) {
        String prefix = switch(type) {
            case REGULAR -> "ORD";
            case WHOLESALE -> "WHO";
            case SUBSCRIPTION -> "SUB";
        };
        return prefix + "-" + LocalDateTime.now().getYear() + "-" + 
               String.format("%06d", new Random().nextInt(999999));
    }
}

37. Advanced DTO Patterns
Nested DTOs
public class OrderResponse {
    private Long id;
    private String orderNumber;
    private OrderStatus orderStatus;
    
    // Nested user info
    private CustomerInfo customer;
    
    // Nested address
    private AddressResponse shippingAddress;
    
    // Nested items
    private List<OrderItemResponse> items;
    
    // Financial breakdown
    private FinancialSummary financials;
    
    @Data
    public static class CustomerInfo {
        private Long id;
        private String fullName;
        private String email;
    }
    
    @Data
    public static class FinancialSummary {
        private BigDecimal subtotal;
        private BigDecimal tax;
        private BigDecimal shipping;
        private BigDecimal discount;
        private BigDecimal total;
    }
}

Builder Pattern in DTOs
ProductResponse response = ProductResponse.builder()
    .id(product.getId())
    .name(product.getName())
    .price(product.getPrice())
    .inStock(product.getStockQuantity() > 0)
    .category(categoryMapper.toResponse(product.getCategory()))
    .build();

38. Validation Strategies
Bean Validation Groups
public interface OnCreate {}
public interface OnUpdate {}

public class ProductRequest {
    @NotBlank(groups = OnCreate.class)
    private String sku;  // Required on create, optional on update
    
    @NotNull(groups = {OnCreate.class, OnUpdate.class})
    private BigDecimal price;  // Always required
}

// Controller usage
@PostMapping
public ResponseEntity<ProductResponse> create(
    @Validated(OnCreate.class) @RequestBody ProductRequest request) {
    // ...
}

Custom Validators
@Target({ElementType.FIELD})
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = PriceRangeValidator.class)
public @interface ValidPriceRange {
    String message() default "Compare price must be greater than selling price";
}

public class PriceRangeValidator implements ConstraintValidator<ValidPriceRange, ProductRequest> {
    public boolean isValid(ProductRequest request, ConstraintValidatorContext context) {
        if (request.getCompareAtPrice() == null) return true;
        return request.getCompareAtPrice().compareTo(request.getPrice()) >= 0;
    }
}

Cross-Field Validation
@ValidPriceRange
public class ProductRequest {
    private BigDecimal price;
    private BigDecimal compareAtPrice;
}

39. Specification Pattern for Dynamic Queries
public class ProductSpecifications {
    
    public static Specification<Product> hasCategory(Long categoryId) {
        return (root, query, builder) -> 
            categoryId == null ? null : builder.equal(root.get("category").get("id"), categoryId);
    }
    
    public static Specification<Product> hasProvider(Long providerId) {
        return (root, query, builder) -> 
            providerId == null ? null : builder.equal(root.get("provider").get("id"), providerId);
    }
    
    public static Specification<Product> priceBetween(BigDecimal min, BigDecimal max) {
        return (root, query, builder) -> {
            if (min == null && max == null) return null;
            if (min == null) return builder.lessThanOrEqualTo(root.get("price"), max);
            if (max == null) return builder.greaterThanOrEqualTo(root.get("price"), min);
            return builder.between(root.get("price"), min, max);
        };
    }
    
    public static Specification<Product> isActive() {
        return (root, query, builder) -> builder.isTrue(root.get("isActive"));
    }
    
    public static Specification<Product> notDeleted() {
        return (root, query, builder) -> builder.isFalse(root.get("isDeleted"));
    }
}

// Usage in service
public Page<Product> searchWithFilters(Long categoryId, Long providerId, 
                                        BigDecimal minPrice, BigDecimal maxPrice, 
                                        Pageable pageable) {
    Specification<Product> spec = Specification
        .where(hasCategory(categoryId))
        .and(hasProvider(providerId))
        .and(priceBetween(minPrice, maxPrice))
        .and(isActive())
        .and(notDeleted());
    
    return productRepository.findAll(spec, pageable);
}

40. Caching Strategy
@Configuration
@EnableCaching
public class CacheConfig {
    
    @Bean
    public CacheManager cacheManager() {
        SimpleCacheManager cacheManager = new SimpleCacheManager();
        cacheManager.setCaches(Arrays.asList(
            new ConcurrentMapCache("products"),
            new ConcurrentMapCache("categories"),
            new ConcurrentMapCache("users")
        ));
        return cacheManager;
    }
}

// Service layer
@Cacheable(value = "products", key = "#id")
public ProductResponse getProductById(Long id) {
    // Cached result
}

@CacheEvict(value = "products", key = "#id")
public void deleteProduct(Long id) {
    // Clears cache
}

@CachePut(value = "products", key = "#result.id")
public ProductResponse updateProduct(Long id, ProductRequest request) {
    // Updates cache
}

41. Auditing Enhancement
@EntityListeners(AuditingEntityListener.class)
@MappedSuperclass
public abstract class AuditableEntity extends BaseEntity {
    
    @CreatedBy
    @Column(name = "created_by", updatable = false)
    private String createdBy;
    
    @LastModifiedBy
    @Column(name = "last_modified_by")
    private String lastModifiedBy;
}

@Configuration
@EnableJpaAuditing
public class JpaAuditingConfig {
    
    @Bean
    public AuditorAware<String> auditorProvider() {
        return () -> {
            // Get current user from SecurityContext
            // For now, return system user
            return Optional.of("system");
        };
    }
}

42. File Upload Support (Product Images)
@Service
public class FileStorageService {
    
    private final Path fileStorageLocation;
    
    public FileStorageService() {
        this.fileStorageLocation = Paths.get("uploads").toAbsolutePath().normalize();
        try {
            Files.createDirectories(this.fileStorageLocation);
        } catch (Exception ex) {
            throw new RuntimeException("Could not create upload directory");
        }
    }
    
    public String storeFile(MultipartFile file, String productSlug) {
        String fileName = productSlug + "-" + System.currentTimeMillis() + "-" + 
                         StringUtils.cleanPath(file.getOriginalFilename());
        
        try {
            Path targetLocation = this.fileStorageLocation.resolve(fileName);
            Files.copy(file.getInputStream(), targetLocation, StandardCopyOption.REPLACE_EXISTING);
            return fileName;
        } catch (IOException ex) {
            throw new RuntimeException("Could not store file " + fileName);
        }
    }
    
    public Resource loadFileAsResource(String fileName) {
        try {
            Path filePath = this.fileStorageLocation.resolve(fileName).normalize();
            Resource resource = new UrlResource(filePath.toUri());
            if(resource.exists()) {
                return resource;
            } else {
                throw new ResourceNotFoundException("File", "name", fileName);
            }
        } catch (MalformedURLException ex) {
            throw new ResourceNotFoundException("File", "name", fileName);
        }
    }
}

// Controller
@PostMapping("/{productId}/images")
public ResponseEntity<ProductImageResponse> uploadImage(
        @PathVariable Long productId,
        @RequestParam("file") MultipartFile file,
        @RequestParam(required = false) String altText) {
    
    Product product = productRepository.findById(productId)
        .orElseThrow(() -> new ResourceNotFoundException("Product", "id", productId));
    
    String fileName = fileStorageService.storeFile(file, product.getSlug());
    String fileUrl = "/uploads/" + fileName;
    
    ProductImage image = ProductImage.builder()
        .product(product)
        .imageUrl(fileUrl)
        .altText(altText)
        .displayOrder(0)
        .isPrimary(false)
        .build();
    
    ProductImage savedImage = productImageRepository.save(image);
    return ResponseEntity.ok(productImageMapper.toResponse(savedImage));
}

43. Batch Operations
// Bulk product import
@Transactional
public List<ProductResponse> importProducts(List<ProductRequest> requests, Long providerId) {
    Provider provider = providerRepository.findById(providerId)
        .orElseThrow(() -> new ResourceNotFoundException("Provider", "id", providerId));
    
    List<Product> products = requests.stream()
        .map(request -> {
            Product product = productMapper.toEntity(request);
            product.setProvider(provider);
            return product;
        })
        .collect(Collectors.toList());
    
    List<Product> savedProducts = productRepository.saveAll(products);
    return savedProducts.stream()
        .map(productMapper::toResponse)
        .collect(Collectors.toList());
}

// Bulk stock update
@Transactional
public void updateStockBulk(Map<Long, Integer> stockUpdates, Long providerId) {
    List<Product> products = productRepository.findAllById(stockUpdates.keySet());
    
    products.forEach(product -> {
        if (!product.getProvider().getId().equals(providerId)) {
            throw new UnauthorizedException("Cannot update stock for other providers");
        }
        product.setStockQuantity(stockUpdates.get(product.getId()));
    });
    
    productRepository.saveAll(products);
}

44. Scheduled Tasks
@Configuration
@EnableScheduling
public class SchedulingConfig {
}

@Component
public class ScheduledTasks {
    
    private final ProductRepository productRepository;
    private final EmailService emailService;
    
    // Check low stock daily at 9 AM
    @Scheduled(cron = "0 0 9 * * *")
    public void checkLowStock() {
        List<Product> lowStockProducts = productRepository.findLowStockProducts(null);
        
        Map<Provider, List<Product>> byProvider = lowStockProducts.stream()
            .collect(Collectors.groupingBy(Product::getProvider));
        
        byProvider.forEach((provider, products) -> {
            emailService.sendLowStockAlert(provider.getUser().getEmail(), products);
        });
    }
    
    // Cancel pending orders after 24 hours
    @Scheduled(fixedRate = 3600000) // Every hour
    public void cancelExpiredOrders() {
        LocalDateTime cutoff = LocalDateTime.now().minusHours(24);
        List<Order> expiredOrders = orderRepository
            .findByOrderStatusAndCreatedAtBefore(OrderStatus.PENDING, cutoff);
        
        expiredOrders.forEach(order -> {
            order.setOrderStatus(OrderStatus.CANCELLED);
            order.setCancelledAt(LocalDateTime.now());
            // Restore stock
        });
        
        orderRepository.saveAll(expiredOrders);
    }
}

45. Search Optimization
// Full-text search with MySQL
@Query(value = "SELECT * FROM products WHERE " +
       "MATCH(name, description) AGAINST (:searchTerm IN NATURAL LANGUAGE MODE) " +
       "AND is_active = true AND is_deleted = false",
       nativeQuery = true)
List<Product> fullTextSearch(@Param("searchTerm") String searchTerm);

// Weighted search with scoring
@Query(value = "SELECT *, " +
       "MATCH(name

continue



Lyn

@Query(value = "SELECT *, " +
       "MATCH(name) AGAINST (:searchTerm) * 2 + " +
       "MATCH(description) AGAINST (:searchTerm) AS relevance " +
       "FROM products WHERE " +
       "MATCH(name, description) AGAINST (:searchTerm IN NATURAL LANGUAGE MODE) " +
       "AND is_active = true AND is_deleted = false " +
       "ORDER BY relevance DESC",
       nativeQuery = true)
List<Product> searchWithRelevance(@Param("searchTerm") String searchTerm);

// Search with filters
public class ProductSearchService {
    
    public PageResponse<ProductResponse> advancedSearch(
            String searchTerm,
            Long categoryId,
            BigDecimal minPrice,
            BigDecimal maxPrice,
            Boolean inStock,
            String sortBy,
            Pageable pageable) {
        
        Specification<Product> spec = Specification.where(null);
        
        if (searchTerm != null && !searchTerm.isEmpty()) {
            spec = spec.and((root, query, builder) -> 
                builder.or(
                    builder.like(builder.lower(root.get("name")), "%" + searchTerm.toLowerCase() + "%"),
                    builder.like(builder.lower(root.get("description")), "%" + searchTerm.toLowerCase() + "%")
                ));
        }
        
        if (categoryId != null) {
            spec = spec.and((root, query, builder) -> 
                builder.equal(root.get("category").get("id"), categoryId));
        }
        
        if (minPrice != null || maxPrice != null) {
            spec = spec.and((root, query, builder) -> {
                if (minPrice != null && maxPrice != null) {
                    return builder.between(root.get("price"), minPrice, maxPrice);
                } else if (minPrice != null) {
                    return builder.greaterThanOrEqualTo(root.get("price"), minPrice);
                } else {
                    return builder.lessThanOrEqualTo(root.get("price"), maxPrice);
                }
            });
        }
        
        if (inStock != null && inStock) {
            spec = spec.and((root, query, builder) -> 
                builder.greaterThan(root.get("stockQuantity"), 0));
        }
        
        spec = spec.and((root, query, builder) -> builder.isTrue(root.get("isActive")));
        spec = spec.and((root, query, builder) -> builder.isFalse(root.get("isDeleted")));
        
        Page<Product> products = productRepository.findAll(spec, pageable);
        return PageResponse.of(products.map(productMapper::toResponse));
    }
}

46. Rate Limiting
@Component
public class RateLimitInterceptor implements HandlerInterceptor {
    
    private final Map<String, RateLimitBucket> buckets = new ConcurrentHashMap<>();
    
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        String clientId = getClientIdentifier(request);
        RateLimitBucket bucket = buckets.computeIfAbsent(clientId, k -> new RateLimitBucket(100, 60));
        
        if (!bucket.tryConsume()) {
            response.setStatus(429); // Too Many Requests
            return false;
        }
        
        return true;
    }
    
    private String getClientIdentifier(HttpServletRequest request) {
        // Use IP address or API key
        return request.getRemoteAddr();
    }
}

class RateLimitBucket {
    private final int capacity;
    private final int refillRate;
    private int tokens;
    private LocalDateTime lastRefill;
    
    public RateLimitBucket(int capacity, int refillRate) {
        this.capacity = capacity;
        this.refillRate = refillRate;
        this.tokens = capacity;
        this.lastRefill = LocalDateTime.now();
    }
    
    public synchronized boolean tryConsume() {
        refill();
        if (tokens > 0) {
            tokens--;
            return true;
        }
        return false;
    }
    
    private void refill() {
        LocalDateTime now = LocalDateTime.now();
        long secondsPassed = Duration.between(lastRefill, now).getSeconds();
        int tokensToAdd = (int) (secondsPassed * refillRate / 60);
        tokens = Math.min(capacity, tokens + tokensToAdd);
        lastRefill = now;
    }
}

47. Notification System
public interface NotificationService {
    void sendOrderConfirmation(Order order);
    void sendOrderStatusUpdate(Order order);
    void sendLowStockAlert(Provider provider, List<Product> products);
}

@Service
public class EmailNotificationService implements NotificationService {
    
    private final JavaMailSender mailSender;
    
    @Async
    public void sendOrderConfirmation(Order order) {
        MimeMessage message = mailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(message, true);
        
        try {
            helper.setTo(order.getUser().getEmail());
            helper.setSubject("Order Confirmation - " + order.getOrderNumber());
            helper.setText(buildOrderConfirmationEmail(order), true);
            mailSender.send(message);
        } catch (MessagingException e) {
            log.error("Failed to send order confirmation email", e);
        }
    }
    
    private String buildOrderConfirmationEmail(Order order) {
        return String.format("""
            <h2>Thank you for your order!</h2>
            <p>Order Number: %s</p>
            <p>Total: $%.2f</p>
            <p>Status: %s</p>
            <h3>Items:</h3>
            <ul>%s</ul>
            """,
            order.getOrderNumber(),
            order.getTotalAmount(),
            order.getOrderStatus(),
            order.getOrderItems().stream()
                .map(item -> String.format("<li>%s - Qty: %d - $%.2f</li>", 
                    item.getProductName(), item.getQuantity(), item.getTotalPrice()))
                .collect(Collectors.joining())
        );
    }
}

48. Analytics Service
@Service
public class AnalyticsService {
    
    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final ProductRepository productRepository;
    
    public DashboardStats getDashboardStats() {
        return DashboardStats.builder()
            .totalRevenue(orderRepository.calculateTotalRevenue())
            .todayRevenue(calculateTodayRevenue())
            .totalOrders(orderRepository.count())
            .pendingOrders(orderRepository.countByOrderStatus(OrderStatus.PENDING))
            .totalProducts(productRepository.count())
            .lowStockProducts(productRepository.findLowStockProducts(null).size())
            .topSellingProducts(getTopSellingProducts(10))
            .revenueByMonth(getMonthlyRevenue())
            .build();
    }
    
    public List<ProductSalesStats> getTopSellingProducts(int limit) {
        List<Object[]> results = orderItemRepository.findTopSellingProducts(limit);
        return results.stream()
            .map(row -> new ProductSalesStats(
                (Long) row[0],           // product_id
                (String) row[1],         // product_name
                ((Number) row[2]).longValue(),   // total_quantity
                ((BigDecimal) row[3])    // total_revenue
            ))
            .collect(Collectors.toList());
    }
    
    public Map<String, BigDecimal> getMonthlyRevenue() {
        LocalDateTime startOfYear = LocalDateTime.now().withDayOfYear(1).withHour(0).withMinute(0);
        LocalDateTime now = LocalDateTime.now();
        
        List<Object[]> results = orderRepository.getMonthlyRevenue(startOfYear, now);
        return results.stream()
            .collect(Collectors.toMap(
                row -> ((java.sql.Date) row[0]).toString(),
                row -> (BigDecimal) row[1]
            ));
    }
    
    private BigDecimal calculateTodayRevenue() {
        LocalDateTime startOfDay = LocalDateTime.now().toLocalDate().atStartOfDay();
        LocalDateTime endOfDay = LocalDateTime.now();
        return orderRepository.calculateRevenueByDateRange(startOfDay, endOfDay);
    }
}

@Data
@Builder
class DashboardStats {
    private BigDecimal totalRevenue;
    private BigDecimal todayRevenue;
    private long totalOrders;
    private long pendingOrders;
    private long totalProducts;
    private int lowStockProducts;
    private List<ProductSalesStats> topSellingProducts;
    private Map<String, BigDecimal> revenueByMonth;
}

@Data
@AllArgsConstructor
class ProductSalesStats {
    private Long productId;
    private String productName;
    private Long totalQuantity;
    private BigDecimal totalRevenue;
}

49. Export Service
@Service
public class ExportService {
    
    public ByteArrayInputStream exportOrdersToCsv(List<Order> orders) {
        try (ByteArrayOutputStream out = new ByteArrayOutputStream();
             PrintWriter writer = new PrintWriter(out)) {
            
            // CSV Header
            writer.println("Order Number,Date,Customer,Status,Total,Items");
            
            // CSV Data
            orders.forEach(order -> {
                writer.println(String.format("%s,%s,%s,%s,%.2f,%d",
                    order.getOrderNumber(),
                    order.getCreatedAt(),
                    order.getUser().getEmail(),
                    order.getOrderStatus(),
                    order.getTotalAmount(),
                    order.getOrderItems().size()
                ));
            });
            
            writer.flush();
            return new ByteArrayInputStream(out.toByteArray());
            
        } catch (IOException e) {
            throw new RuntimeException("Failed to export orders", e);
        }
    }
    
    public ByteArrayInputStream exportProductsToCsv(List<Product> products) {
        try (ByteArrayOutputStream out = new ByteArrayOutputStream();
             PrintWriter writer = new PrintWriter(out)) {
            
            writer.println("SKU,Name,Category,Price,Stock,Status");
            
            products.forEach(product -> {
                writer.println(String.format("%s,%s,%s,%.2f,%d,%s",
                    product.getSku(),
                    product.getName(),
                    product.getCategory().getName(),
                    product.getPrice(),
                    product.getStockQuantity(),
                    product.getIsActive() ? "Active" : "Inactive"
                ));
            });
            
            writer.flush();
            return new ByteArrayInputStream(out.toByteArray());
            
        } catch (IOException e) {
            throw new RuntimeException("Failed to export products", e);
        }
    }
}

// Controller
@GetMapping("/orders/export")
public ResponseEntity<Resource> exportOrders(
        @RequestParam(required = false) OrderStatus status,
        @RequestParam(required = false) LocalDateTime startDate,
        @RequestParam(required = false) LocalDateTime endDate) {
    
    List<Order> orders = orderService.getOrdersForExport(status, startDate, endDate);
    ByteArrayInputStream stream = exportService.exportOrdersToCsv(orders);
    
    HttpHeaders headers = new HttpHeaders();
    headers.add("Content-Disposition", "attachment; filename=orders.csv");
    
    return ResponseEntity.ok()
        .headers(headers)
        .contentType(MediaType.parseMediaType("text/csv"))
        .body(new InputStreamResource(stream));
}

50. Inventory Management
@Service
public class InventoryService {
    
    private final ProductRepository productRepository;
    private final OrderItemRepository orderItemRepository;
    
    @Transactional
    public void adjustStock(Long productId, Integer quantity, String reason) {
        Product product = productRepository.findById(productId)
            .orElseThrow(() -> new ResourceNotFoundException("Product", "id", productId));
        
        product.setStockQuantity(product.getStockQuantity() + quantity);
        productRepository.save(product);
        
        // Log adjustment
        logStockAdjustment(product, quantity, reason);
    }
    
    public List<StockMovement> getStockHistory(Long productId) {
        // Get order items for this product
        List<OrderItem> orderItems = orderItemRepository.findByProductId(productId);
        
        return orderItems.stream()
            .map(item -> new StockMovement(
                item.getOrder().getCreatedAt(),
                -item.getQuantity(),
                "ORDER",
                item.getOrder().getOrderNumber()
            ))
            .sorted(Comparator.comparing(StockMovement::getTimestamp).reversed())
            .collect(Collectors.toList());
    }
    
    public InventoryReport generateInventoryReport(Long providerId) {
        List<Product> products = providerId != null 
            ? productRepository.findByProviderId(providerId, Pageable.unpaged()).getContent()
            : productRepository.findAll();
        
        long totalProducts = products.size();
        long inStockProducts = products.stream().filter(p -> p.getStockQuantity() > 0).count();
        long lowStockProducts = products.stream()
            .filter(p -> p.getStockQuantity() <= p.getLowStockThreshold()).count();
        long outOfStockProducts = products.stream().filter(p -> p.getStockQuantity() == 0).count();
        
        BigDecimal totalInventoryValue = products.stream()
            .map(p -> p.getCostPerItem().multiply(BigDecimal.valueOf(p.getStockQuantity())))
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        return InventoryReport.builder()
            .totalProducts(totalProducts)
            .inStockProducts(inStockProducts)
            .lowStockProducts(lowStockProducts)
            .outOfStockProducts(outOfStockProducts)
            .totalInventoryValue(totalInventoryValue)
            .products(products.stream().map(this::toInventoryItem).collect(Collectors.toList()))
            .build();
    }
    
    private InventoryItem toInventoryItem(Product product) {
        return InventoryItem.builder()
            .productId(product.getId())
            .sku(product.getSku())
            .name(product.getName())
            .currentStock(product.getStockQuantity())
            .lowStockThreshold(product.getLowStockThreshold())
            .costPerItem(product.getCostPerItem())
            .sellingPrice(product.getPrice())
            .inventoryValue(product.getCostPerItem().multiply(BigDecimal.valueOf(product.getStockQuantity())))
            .status(determineStockStatus(product))
            .build();
    }
    
    private String determineStockStatus(Product product) {
        if (product.getStockQuantity() == 0) return "OUT_OF_STOCK";
        if (product.getStockQuantity() <= product.getLowStockThreshold()) return "LOW_STOCK";
        return "IN_STOCK";
    }
    
    private void logStockAdjustment(Product product, Integer quantity, String reason) {
        log.info("Stock adjustment - Product: {}, Quantity: {}, Reason: {}", 
            product.getName(), quantity, reason);
    }
}

@Data
@Builder
class InventoryReport {
    private long totalProducts;
    private long inStockProducts;
    private long lowStockProducts;
    private long outOfStockProducts;
    private

continue



Lyn

    private BigDecimal totalInventoryValue;
    private List<InventoryItem> products;
    private LocalDateTime generatedAt = LocalDateTime.now();
}

@Data
@Builder
class InventoryItem {
    private Long productId;
    private String sku;
    private String name;
    private Integer currentStock;
    private Integer lowStockThreshold;
    private BigDecimal costPerItem;
    private BigDecimal sellingPrice;
    private BigDecimal inventoryValue;
    private String status;
}

@Data
@AllArgsConstructor
class StockMovement {
    private LocalDateTime timestamp;
    private Integer quantity;
    private String type; // ORDER, ADJUSTMENT, RETURN
    private String reference;
}

51. Discount & Promotion System
@Entity
@Table(name = "promotions")
public class Promotion extends BaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false)
    private String code;
    
    @Enumerated(EnumType.STRING)
    private DiscountType type; // PERCENTAGE, FIXED_AMOUNT, FREE_SHIPPING
    
    @Column(precision = 10, scale = 2)
    private BigDecimal value;
    
    @Column(name = "min_purchase_amount", precision = 10, scale = 2)
    private BigDecimal minPurchaseAmount;
    
    @Column(name = "max_discount_amount", precision = 10, scale = 2)
    private BigDecimal maxDiscountAmount;
    
    @Column(name = "start_date")
    private LocalDateTime startDate;
    
    @Column(name = "end_date")
    private LocalDateTime endDate;
    
    @Column(name = "usage_limit")
    private Integer usageLimit;
    
    @Column(name = "times_used")
    private Integer timesUsed = 0;
    
    @Column(name = "is_active")
    private Boolean isActive = true;
}

public enum DiscountType {
    PERCENTAGE,      // 10% off
    FIXED_AMOUNT,    // $10 off
    FREE_SHIPPING,   // Free shipping
    BUY_X_GET_Y     // Buy 2 get 1 free
}

@Service
public class PromotionService {
    
    private final PromotionRepository promotionRepository;
    
    public BigDecimal applyPromotion(String code, BigDecimal subtotal) {
        Promotion promotion = promotionRepository.findByCodeAndIsActiveTrue(code)
            .orElseThrow(() -> new ValidationException("Invalid or expired promotion code"));
        
        // Validate promotion
        validatePromotion(promotion, subtotal);
        
        // Calculate discount
        BigDecimal discount = calculateDiscount(promotion, subtotal);
        
        // Update usage count
        promotion.setTimesUsed(promotion.getTimesUsed() + 1);
        promotionRepository.save(promotion);
        
        return discount;
    }
    
    private void validatePromotion(Promotion promotion, BigDecimal subtotal) {
        LocalDateTime now = LocalDateTime.now();
        
        if (promotion.getStartDate() != null && now.isBefore(promotion.getStartDate())) {
            throw new ValidationException("Promotion has not started yet");
        }
        
        if (promotion.getEndDate() != null && now.isAfter(promotion.getEndDate())) {
            throw new ValidationException("Promotion has expired");
        }
        
        if (promotion.getUsageLimit() != null && 
            promotion.getTimesUsed() >= promotion.getUsageLimit()) {
            throw new ValidationException("Promotion usage limit reached");
        }
        
        if (promotion.getMinPurchaseAmount() != null && 
            subtotal.compareTo(promotion.getMinPurchaseAmount()) < 0) {
            throw new ValidationException(
                String.format("Minimum purchase amount of $%.2f required", 
                    promotion.getMinPurchaseAmount())
            );
        }
    }
    
    private BigDecimal calculateDiscount(Promotion promotion, BigDecimal subtotal) {
        BigDecimal discount = BigDecimal.ZERO;
        
        switch (promotion.getType()) {
            case PERCENTAGE:
                discount = subtotal.multiply(promotion.getValue())
                    .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
                break;
            case FIXED_AMOUNT:
                discount = promotion.getValue();
                break;
            case FREE_SHIPPING:
                // Handled separately in shipping calculation
                discount = BigDecimal.ZERO;
                break;
        }
        
        // Apply maximum discount cap
        if (promotion.getMaxDiscountAmount() != null && 
            discount.compareTo(promotion.getMaxDiscountAmount()) > 0) {
            discount = promotion.getMaxDiscountAmount();
        }
        
        // Discount cannot exceed subtotal
        if (discount.compareTo(subtotal) > 0) {
            discount = subtotal;
        }
        
        return discount;
    }
}

52. Review & Rating System
@Entity
@Table(name = "reviews")
public class Review extends BaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id")
    private Order order; // Verified purchase
    
    @Column(nullable = false)
    private Integer rating; // 1-5
    
    @Column(nullable = false)
    private String title;
    
    @Column(columnDefinition = "TEXT")
    private String comment;
    
    @Column(name = "is_verified_purchase")
    private Boolean isVerifiedPurchase = false;
    
    @Column(name = "helpful_count")
    private Integer helpfulCount = 0;
    
    @Column(name = "is_approved")
    private Boolean isApproved = false;
}

@Service
public class ReviewService {
    
    private final ReviewRepository reviewRepository;
    private final ProductRepository productRepository;
    private final OrderRepository orderRepository;
    
    @Transactional
    public ReviewResponse createReview(ReviewRequest request, Long userId) {
        // Check if user purchased the product
        boolean hasPurchased = orderRepository.existsByUserIdAndProductId(userId, request.getProductId());
        
        // Check if user already reviewed this product
        if (reviewRepository.existsByUserIdAndProductId(userId, request.getProductId())) {
            throw new DuplicateResourceException("You have already reviewed this product");
        }
        
        Product product = productRepository.findById(request.getProductId())
            .orElseThrow(() -> new ResourceNotFoundException("Product", "id", request.getProductId()));
        
        Review review = Review.builder()
            .product(product)
            .user(userRepository.findById(userId).orElseThrow())
            .rating(request.getRating())
            .title(request.getTitle())
            .comment(request.getComment())
            .isVerifiedPurchase(hasPurchased)
            .build();
        
        Review savedReview = reviewRepository.save(review);
        
        // Update product average rating
        updateProductRating(request.getProductId());
        
        return reviewMapper.toResponse(savedReview);
    }
    
    public PageResponse<ReviewResponse> getProductReviews(Long productId, Pageable pageable) {
        Page<Review> reviews = reviewRepository.findByProductIdAndIsApprovedTrue(productId, pageable);
        return PageResponse.of(reviews.map(reviewMapper::toResponse));
    }
    
    public ProductRatingStats getProductRatingStats(Long productId) {
        List<Review> reviews = reviewRepository.findByProductIdAndIsApprovedTrue(productId);
        
        if (reviews.isEmpty()) {
            return new ProductRatingStats(0.0, 0, Map.of());
        }
        
        double averageRating = reviews.stream()
            .mapToInt(Review::getRating)
            .average()
            .orElse(0.0);
        
        Map<Integer, Long> ratingDistribution = reviews.stream()
            .collect(Collectors.groupingBy(Review::getRating, Collectors.counting()));
        
        return new ProductRatingStats(averageRating, reviews.size(), ratingDistribution);
    }
    
    @Transactional
    public void markReviewHelpful(Long reviewId, Long userId) {
        Review review = reviewRepository.findById(reviewId)
            .orElseThrow(() -> new ResourceNotFoundException("Review", "id", reviewId));
        
        // Check if user already marked as helpful
        if (!reviewHelpfulRepository.existsByReviewIdAndUserId(reviewId, userId)) {
            review.setHelpfulCount(review.getHelpfulCount() + 1);
            reviewRepository.save(review);
            
            // Record helpful vote
            reviewHelpfulRepository.save(new ReviewHelpful(review, userId));
        }
    }
    
    private void updateProductRating(Long productId) {
        List<Review> reviews = reviewRepository.findByProductIdAndIsApprovedTrue(productId);
        
        if (!reviews.isEmpty()) {
            double avgRating = reviews.stream()
                .mapToInt(Review::getRating)
                .average()
                .orElse(0.0);
            
            Product product = productRepository.findById(productId).orElseThrow();
            // Assuming Product has averageRating field
            // product.setAverageRating(BigDecimal.valueOf(avgRating));
            productRepository.save(product);
        }
    }
}

@Data
@AllArgsConstructor
class ProductRatingStats {
    private Double averageRating;
    private Integer totalReviews;
    private Map<Integer, Long> ratingDistribution; // 1-5 star counts
}

53. Return & Refund System
@Entity
@Table(name = "returns")
public class Return extends BaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id", nullable = false)
    private Order order;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;
    
    @Column(name = "return_number", nullable = false, unique = true)
    private String returnNumber;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "return_reason", nullable = false)
    private ReturnReason reason;
    
    @Column(columnDefinition = "TEXT")
    private String description;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ReturnStatus status = ReturnStatus.PENDING;
    
    @Column(name = "refund_amount", precision = 10, scale = 2)
    private BigDecimal refundAmount;
    
    @Column(name = "approved_at")
    private LocalDateTime approvedAt;
    
    @Column(name = "refunded_at")
    private LocalDateTime refundedAt;
    
    @OneToMany(mappedBy = "return", cascade = CascadeType.ALL)
    private List<ReturnItem> items = new ArrayList<>();
}

@Entity
@Table(name = "return_items")
public class ReturnItem extends BaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "return_id", nullable = false)
    private Return return;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_item_id", nullable = false)
    private OrderItem orderItem;
    
    @Column(nullable = false)
    private Integer quantity;
    
    @Column(name = "refund_amount", precision = 10, scale = 2)
    private BigDecimal refundAmount;
}

public enum ReturnReason {
    DEFECTIVE,
    WRONG_ITEM,
    NOT_AS_DESCRIBED,
    DAMAGED_SHIPPING,
    CHANGED_MIND,
    OTHER
}

public enum ReturnStatus {
    PENDING,
    APPROVED,
    REJECTED,
    IN_TRANSIT,
    RECEIVED,
    REFUNDED,
    CANCELLED
}

@Service
public class ReturnService {
    
    private final ReturnRepository returnRepository;
    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;
    
    @Transactional
    public ReturnResponse initiateReturn(ReturnRequest request, Long userId) {
        Order order = orderRepository.findById(request.getOrderId())
            .orElseThrow(() -> new ResourceNotFoundException("Order", "id", request.getOrderId()));
        
        // Validate user owns the order
        if (!order.getUser().getId().equals(userId)) {
            throw new UnauthorizedException("You can only return your own orders");
        }
        
        // Check return window (e.g., 30 days)
        if (order.getDeliveredAt() == null || 
            order.getDeliveredAt().plusDays(30).isBefore(LocalDateTime.now())) {
            throw new ValidationException("Return window has expired (30 days from delivery)");
        }
        
        // Check if already returned
        if (returnRepository.existsByOrderId(request.getOrderId())) {
            throw new DuplicateResourceException("Return request already exists for this order");
        }
        
        Return return = Return.builder()
            .order(order)
            .user(order.getUser())
            .returnNumber(generateReturnNumber())
            .reason(request.getReason())
            .description(request.getDescription())
            .status(ReturnStatus.PENDING)
            .build();
        
        // Add return items
        BigDecimal totalRefund = BigDecimal.ZERO;
        for (ReturnItemRequest itemRequest : request.getItems()) {
            OrderItem orderItem = order.getOrderItems().stream()
                .filter(oi -> oi.getId().equals(itemRequest.getOrderItemId()))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("OrderItem", "id", itemRequest.getOrderItemId()));
            
            BigDecimal itemRefund = orderItem.getUnitPrice()
                .multiply(BigDecimal.valueOf(itemRequest.getQuantity()));
            
            ReturnItem returnItem = ReturnItem.builder()
                .return(return)
                .orderItem(orderItem)
                .quantity(itemRequest.getQuantity())
                .refundAmount(itemRefund)
                .build();
            
            return.getItems().add(returnItem);
            totalRefund = totalRefund.add(itemRefund);
        }
        
        return.setRefundAmount(totalRefund);
        Return savedReturn = returnRepository.save(return);
        
        return returnMapper.toResponse(savedReturn);
    }
    
    @Transactional
    public ReturnResponse approveReturn(Long returnId) {
        Return return = returnRepository.findById(returnId)
            .orElseThrow(() -> new ResourceNotFoundException("Return", "id", returnId));
        
        if (return.getStatus() != ReturnStatus.PENDING) {
            throw new ValidationException("Only pending returns can be approved");
        }
        
        return.setStatus(ReturnStatus.APPROVED);
        return.setApprovedAt(LocalDateTime.now

continue



Lyn

        return.setApprovedAt(LocalDateTime.now());
        Return savedReturn = returnRepository.save(return);
        
        return returnMapper.toResponse(savedReturn);
    }
    
    @Transactional
    public ReturnResponse processRefund(Long returnId) {
        Return return = returnRepository.findById(returnId)
            .orElseThrow(() -> new ResourceNotFoundException("Return", "id", returnId));
        
        if (return.getStatus() != ReturnStatus.RECEIVED) {
            throw new ValidationException("Can only refund after items are received");
        }
        
        // Process refund through payment gateway
        // ... payment processing logic ...
        
        // Update order status
        Order order = return.getOrder();
        order.setOrderStatus(OrderStatus.REFUNDED);
        order.setPaymentStatus(PaymentStatus.REFUNDED);
        orderRepository.save(order);
        
        // Restore product stock
        for (ReturnItem item : return.getItems()) {
            Product product = item.getOrderItem().getProduct();
            product.setStockQuantity(product.getStockQuantity() + item.getQuantity());
            productRepository.save(product);
        }
        
        // Update return status
        return.setStatus(ReturnStatus.REFUNDED);
        return.setRefundedAt(LocalDateTime.now());
        Return savedReturn = returnRepository.save(return);
        
        return returnMapper.toResponse(savedReturn);
    }
    
    private String generateReturnNumber() {
        return "RET-" + LocalDateTime.now().getYear() + "-" + 
               String.format("%06d", new Random().nextInt(999999));
    }
}

54. Customer Support System
@Entity
@Table(name = "support_tickets")
public class SupportTicket extends BaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;
    
    @Column(name = "ticket_number", nullable = false, unique = true)
    private String ticketNumber;
    
    @Column(nullable = false)
    private String subject;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TicketCategory category;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TicketPriority priority = TicketPriority.MEDIUM;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TicketStatus status = TicketStatus.OPEN;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id")
    private Order relatedOrder;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "assigned_to")
    private User assignedTo;
    
    @Column(name = "resolved_at")
    private LocalDateTime resolvedAt;
    
    @OneToMany(mappedBy = "ticket", cascade = CascadeType.ALL)
    private List<TicketMessage> messages = new ArrayList<>();
}

@Entity
@Table(name = "ticket_messages")
public class TicketMessage extends BaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ticket_id", nullable = false)
    private SupportTicket ticket;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "sender_id", nullable = false)
    private User sender;
    
    @Column(columnDefinition = "TEXT", nullable = false)
    private String message;
    
    @Column(name = "is_internal")
    private Boolean isInternal = false; // Staff notes
}

public enum TicketCategory {
    ORDER_ISSUE,
    PRODUCT_INQUIRY,
    SHIPPING,
    PAYMENT,
    RETURN_REFUND,
    ACCOUNT,
    TECHNICAL,
    OTHER
}

public enum TicketPriority {
    LOW,
    MEDIUM,
    HIGH,
    URGENT
}

public enum TicketStatus {
    OPEN,
    IN_PROGRESS,
    WAITING_CUSTOMER,
    RESOLVED,
    CLOSED
}

@Service
public class SupportTicketService {
    
    private final SupportTicketRepository ticketRepository;
    private final TicketMessageRepository messageRepository;
    
    @Transactional
    public TicketResponse createTicket(TicketRequest request, Long userId) {
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));
        
        SupportTicket ticket = SupportTicket.builder()
            .user(user)
            .ticketNumber(generateTicketNumber())
            .subject(request.getSubject())
            .category(request.getCategory())
            .priority(determinePriority(request))
            .status(TicketStatus.OPEN)
            .build();
        
        // Add initial message
        TicketMessage message = TicketMessage.builder()
            .ticket(ticket)
            .sender(user)
            .message(request.getMessage())
            .build();
        
        ticket.getMessages().add(message);
        
        SupportTicket savedTicket = ticketRepository.save(ticket);
        return ticketMapper.toResponse(savedTicket);
    }
    
    @Transactional
    public TicketResponse addMessage(Long ticketId, String messageText, Long userId) {
        SupportTicket ticket = ticketRepository.findById(ticketId)
            .orElseThrow(() -> new ResourceNotFoundException("Ticket", "id", ticketId));
        
        User sender = userRepository.findById(userId)
            .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));
        
        // Verify user can access this ticket
        if (!ticket.getUser().getId().equals(userId) && 
            !sender.getRole().equals(Role.ADMIN) && 
            !sender.getRole().equals(Role.SUPER_ADMIN)) {
            throw new UnauthorizedException("Cannot access this ticket");
        }
        
        TicketMessage message = TicketMessage.builder()
            .ticket(ticket)
            .sender(sender)
            .message(messageText)
            .build();
        
        ticket.getMessages().add(message);
        
        // Update ticket status
        if (ticket.getStatus() == TicketStatus.WAITING_CUSTOMER && 
            sender.getId().equals(ticket.getUser().getId())) {
            ticket.setStatus(TicketStatus.IN_PROGRESS);
        }
        
        SupportTicket savedTicket = ticketRepository.save(ticket);
        return ticketMapper.toResponse(savedTicket);
    }
    
    @Transactional
    public TicketResponse assignTicket(Long ticketId, Long staffId) {
        SupportTicket ticket = ticketRepository.findById(ticketId)
            .orElseThrow(() -> new ResourceNotFoundException("Ticket", "id", ticketId));
        
        User staff = userRepository.findById(staffId)
            .orElseThrow(() -> new ResourceNotFoundException("User", "id", staffId));
        
        if (!staff.getRole().equals(Role.ADMIN) && !staff.getRole().equals(Role.SUPER_ADMIN)) {
            throw new ValidationException("Only admin users can be assigned tickets");
        }
        
        ticket.setAssignedTo(staff);
        ticket.setStatus(TicketStatus.IN_PROGRESS);
        
        SupportTicket savedTicket = ticketRepository.save(ticket);
        return ticketMapper.toResponse(savedTicket);
    }
    
    @Transactional
    public TicketResponse resolveTicket(Long ticketId, String resolutionNote) {
        SupportTicket ticket = ticketRepository.findById(ticketId)
            .orElseThrow(() -> new ResourceNotFoundException("Ticket", "id", ticketId));
        
        ticket.setStatus(TicketStatus.RESOLVED);
        ticket.setResolvedAt(LocalDateTime.now());
        
        // Add resolution note
        TicketMessage message = TicketMessage.builder()
            .ticket(ticket)
            .sender(ticket.getAssignedTo())
            .message("Resolution: " + resolutionNote)
            .isInternal(false)
            .build();
        
        ticket.getMessages().add(message);
        
        SupportTicket savedTicket = ticketRepository.save(ticket);
        return ticketMapper.toResponse(savedTicket);
    }
    
    public PageResponse<TicketResponse> getUserTickets(Long userId, Pageable pageable) {
        Page<SupportTicket> tickets = ticketRepository.findByUserId(userId, pageable);
        return PageResponse.of(tickets.map(ticketMapper::toResponse));
    }
    
    public PageResponse<TicketResponse> getAllTickets(TicketStatus status, Pageable pageable) {
        Page<SupportTicket> tickets = status != null
            ? ticketRepository.findByStatus(status, pageable)
            : ticketRepository.findAll(pageable);
        return PageResponse.of(tickets.map(ticketMapper::toResponse));
    }
    
    private String generateTicketNumber() {
        return "TKT-" + String.format("%08d", new Random().nextInt(99999999));
    }
    
    private TicketPriority determinePriority(TicketRequest request) {
        // Auto-assign priority based on category
        return switch (request.getCategory()) {
            case PAYMENT, ORDER_ISSUE -> TicketPriority.HIGH;
            case RETURN_REFUND, SHIPPING -> TicketPriority.MEDIUM;
            default -> TicketPriority.LOW;
        };
    }
}

55. Recommendation Engine
@Service
public class RecommendationService {
    
    private final OrderItemRepository orderItemRepository;
    private final WishlistRepository wishlistRepository;
    private final ProductRepository productRepository;
    
    public List<ProductResponse> getPersonalizedRecommendations(Long userId, int limit) {
        // Get user's purchase history
        List<Long> purchasedProductIds = orderItemRepository
            .findByUserId(userId)
            .stream()
            .map(item -> item.getProduct().getId())
            .distinct()
            .collect(Collectors.toList());
        
        // Get user's wishlist
        List<Long> wishlistedProductIds = wishlistRepository
            .findByUserId(userId)
            .stream()
            .map(wishlist -> wishlist.getProduct().getId())
            .collect(Collectors.toList());
        
        // Combine for user interest profile
        Set<Long> userInterestIds = new HashSet<>();
        userInterestIds.addAll(purchasedProductIds);
        userInterestIds.addAll(wishlistedProductIds);
        
        if (userInterestIds.isEmpty()) {
            return getPopularProducts(limit);
        }
        
        // Get categories user is interested in
        List<Long> categoryIds = productRepository.findAllById(userInterestIds)
            .stream()
            .map(p -> p.getCategory().getId())
            .distinct()
            .collect(Collectors.toList());
        
        // Get similar products (same categories, exclude already purchased/wishlisted)
        List<Product> recommendations = productRepository
            .findByCategoryIdInAndIdNotIn(categoryIds, userInterestIds, PageRequest.of(0, limit))
            .getContent();
        
        return recommendations.stream()
            .map(productMapper::toResponse)
            .collect(Collectors.toList());
    }
    
    public List<ProductResponse> getSimilarProducts(Long productId, int limit) {
        Product product = productRepository.findById(productId)
            .orElseThrow(() -> new ResourceNotFoundException("Product", "id", productId));
        
        // Find products in same category with similar price range
        BigDecimal minPrice = product.getPrice().multiply(BigDecimal.valueOf(0.8));
        BigDecimal maxPrice = product.getPrice().multiply(BigDecimal.valueOf(1.2));
        
        List<Product> similar = productRepository
            .findByCategoryAndPriceRangeExcluding(
                product.getCategory().getId(),
                minPrice,
                maxPrice,
                productId,
                PageRequest.of(0, limit)
            ).getContent();
        
        return similar.stream()
            .map(productMapper::toResponse)
            .collect(Collectors.toList());
    }
    
    public List<ProductResponse> getFrequentlyBoughtTogether(Long productId, int limit) {
        // Find products frequently ordered together with this product
        List<Object[]> results = orderItemRepository
            .findFrequentlyBoughtTogether(productId, limit);
        
        List<Long> productIds = results.stream()
            .map(row -> (Long) row[0])
            .collect(Collectors.toList());
        
        List<Product> products = productRepository.findAllById(productIds);
        return products.stream()
            .map(productMapper::toResponse)
            .collect(Collectors.toList());
    }
    
    public List<ProductResponse> getTrendingProducts(int limit) {
        LocalDateTime lastWeek = LocalDateTime.now().minusDays(7);
        
        List<Object[]> results = orderItemRepository
            .findTrendingProducts(lastWeek, limit);
        
        List<Long> productIds = results.stream()
            .map(row -> (Long) row[0])
            .collect(Collectors.toList());
        
        List<Product> products = productRepository.findAllById(productIds);
        return products.stream()
            .map(productMapper::toResponse)
            .collect(Collectors.toList());
    }
    
    private List<ProductResponse> getPopularProducts(int limit) {
        Page<Product> popularProducts = productRepository
            .findFeaturedProducts(PageRequest.of(0, limit));
        
        return popularProducts.stream()
            .map(productMapper::toResponse)
            .collect(Collectors.toList());
    }
}

// Custom repository queries
@Repository
public interface OrderItemRepository extends JpaRepository<OrderItem, Long> {
    
    @Query("SELECT oi FROM OrderItem oi " +
           "WHERE oi.order.user.id = :userId " +
           "AND oi.order.paymentStatus = 'PAID'")
    List<OrderItem> findByUserId(@Param("userId") Long userId);
    
    @Query(value = "SELECT oi2.product_id, COUNT(*) as frequency " +
           "FROM order_items oi1 " +
           "JOIN order_items oi2 ON oi1.order_id = oi2.order_id " +
           "WHERE oi1.product_id = :productId " +
           "AND oi2.product_id != :productId " +
           "GROUP BY oi2.product_id " +
           "ORDER BY frequency DESC " +
           "LIMIT :limit",
           nativeQuery = true)
    List<Object[]> findFrequentlyBoughtTogether(
        @Param("productId") Long productId,
        @Param("limit") int limit
    );
    
    @Query(value = "SELECT oi.product_id, SUM(oi.quantity) as total_sold " +
           "FROM order_items oi " +
           "JOIN orders o ON oi.order_id = o.id " +
           "WHERE o.created_at >= :since " +
           "AND o.payment_status = 'PAID' " +
           "GROUP BY oi.product_id " +
           "ORDER BY total_sold DESC " +
           "

continue



Lyn

           "LIMIT :limit",
           nativeQuery = true)
    List<Object[]> findTrendingProducts(
        @Param("since") LocalDateTime since,
        @Param("limit") int limit
    );
}

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {
    
    @Query("SELECT p FROM Product p WHERE " +
           "p.category.id IN :categoryIds AND " +
           "p.id NOT IN :excludeIds AND " +
           "p.isActive = true AND p.isDeleted = false")
    Page<Product> findByCategoryIdInAndIdNotIn(
        @Param("categoryIds") List<Long> categoryIds,
        @Param("excludeIds") Set<Long> excludeIds,
        Pageable pageable
    );
    
    @Query("SELECT p FROM Product p WHERE " +
           "p.category.id = :categoryId AND " +
           "p.price BETWEEN :minPrice AND :maxPrice AND " +
           "p.id != :excludeId AND " +
           "p.isActive = true AND p.isDeleted = false")
    Page<Product> findByCategoryAndPriceRangeExcluding(
        @Param("categoryId") Long categoryId,
        @Param("minPrice") BigDecimal minPrice,
        @Param("maxPrice") BigDecimal maxPrice,
        @Param("excludeId") Long excludeId,
        Pageable pageable
    );
}

56. Performance Monitoring
@Aspect
@Component
@Slf4j
public class PerformanceMonitoringAspect {
    
    @Around("execution(* com.store.application.service.*.*(..))")
    public Object monitorServicePerformance(ProceedingJoinPoint joinPoint) throws Throwable {
        String methodName = joinPoint.getSignature().toShortString();
        long startTime = System.currentTimeMillis();
        
        try {
            Object result = joinPoint.proceed();
            long executionTime = System.currentTimeMillis() - startTime;
            
            if (executionTime > 1000) { // Log slow operations (>1s)
                log.warn("Slow service method: {} took {}ms", methodName, executionTime);
            } else {
                log.debug("Service method: {} executed in {}ms", methodName, executionTime);
            }
            
            return result;
        } catch (Exception e) {
            long executionTime = System.currentTimeMillis() - startTime;
            log.error("Service method: {} failed after {}ms with error: {}", 
                     methodName, executionTime, e.getMessage());
            throw e;
        }
    }
    
    @Around("execution(* com.store.domain.repository.*.*(..))")
    public Object monitorRepositoryPerformance(ProceedingJoinPoint joinPoint) throws Throwable {
        String methodName = joinPoint.getSignature().toShortString();
        long startTime = System.currentTimeMillis();
        
        try {
            Object result = joinPoint.proceed();
            long executionTime = System.currentTimeMillis() - startTime;
            
            if (executionTime > 500) { // Log slow queries (>500ms)
                log.warn("Slow repository query: {} took {}ms", methodName, executionTime);
            }
            
            return result;
        } catch (Exception e) {
            log.error("Repository query: {} failed: {}", methodName, e.getMessage());
            throw e;
        }
    }
}

@Component
public class MetricsCollector {
    
    private final Map<String, AtomicLong> requestCounts = new ConcurrentHashMap<>();
    private final Map<String, AtomicLong> errorCounts = new ConcurrentHashMap<>();
    private final Map<String, LongSummaryStatistics> responseTimes = new ConcurrentHashMap<>();
    
    public void recordRequest(String endpoint) {
        requestCounts.computeIfAbsent(endpoint, k -> new AtomicLong()).incrementAndGet();
    }
    
    public void recordError(String endpoint) {
        errorCounts.computeIfAbsent(endpoint, k -> new AtomicLong()).incrementAndGet();
    }
    
    public void recordResponseTime(String endpoint, long milliseconds) {
        responseTimes.computeIfAbsent(endpoint, k -> new LongSummaryStatistics())
                    .accept(milliseconds);
    }
    
    public Map<String, Object> getMetrics() {
        Map<String, Object> metrics = new HashMap<>();
        metrics.put("requestCounts", requestCounts);
        metrics.put("errorCounts", errorCounts);
        metrics.put("averageResponseTimes", calculateAverageResponseTimes());
        return metrics;
    }
    
    private Map<String, Double> calculateAverageResponseTimes() {
        return responseTimes.entrySet().stream()
            .collect(Collectors.toMap(
                Map.Entry::getKey,
                e -> e.getValue().getAverage()
            ));
    }
}

57. Data Export & Reporting
@Service
public class ReportService {
    
    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;
    
    public SalesReport generateSalesReport(LocalDateTime startDate, LocalDateTime endDate) {
        List<Order> orders = orderRepository.findByDateRangeAndPaid(startDate, endDate);
        
        BigDecimal totalRevenue = orders.stream()
            .map(Order::getTotalAmount)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        int totalOrders = orders.size();
        double averageOrderValue = totalOrders > 0 
            ? totalRevenue.divide(BigDecimal.valueOf(totalOrders), 2, RoundingMode.HALF_UP).doubleValue()
            : 0.0;
        
        Map<String, BigDecimal> revenueByDay = orders.stream()
            .collect(Collectors.groupingBy(
                order -> order.getCreatedAt().toLocalDate().toString(),
                Collectors.mapping(Order::getTotalAmount, 
                    Collectors.reducing(BigDecimal.ZERO, BigDecimal::add))
            ));
        
        Map<Long, ProductSalesData> topProducts = getTopSellingProducts(orders, 10);
        
        return SalesReport.builder()
            .startDate(startDate)
            .endDate(endDate)
            .totalRevenue(totalRevenue)
            .totalOrders(totalOrders)
            .averageOrderValue(averageOrderValue)
            .revenueByDay(revenueByDay)
            .topProducts(topProducts)
            .build();
    }
    
    public ProviderReport generateProviderReport(Long providerId, LocalDateTime startDate, LocalDateTime endDate) {
        // Get orders containing provider's products
        List<OrderItem> orderItems = orderItemRepository
            .findByProviderIdAndDateRange(providerId, startDate, endDate);
        
        BigDecimal totalRevenue = orderItems.stream()
            .map(OrderItem::getTotalPrice)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        int productsSold = orderItems.stream()
            .mapToInt(OrderItem::getQuantity)
            .sum();
        
        int uniqueOrders = (int) orderItems.stream()
            .map(OrderItem::getOrder)
            .distinct()
            .count();
        
        Provider provider = providerRepository.findById(providerId)
            .orElseThrow(() -> new ResourceNotFoundException("Provider", "id", providerId));
        
        BigDecimal commission = totalRevenue
            .multiply(provider.getCommissionRate())
            .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
        
        BigDecimal netRevenue = totalRevenue.subtract(commission);
        
        return ProviderReport.builder()
            .providerId(providerId)
            .providerName(provider.getBusinessName())
            .startDate(startDate)
            .endDate(endDate)
            .totalRevenue(totalRevenue)
            .commission(commission)
            .netRevenue(netRevenue)
            .productsSold(productsSold)
            .uniqueOrders(uniqueOrders)
            .build();
    }
    
    public CustomerReport generateCustomerReport(Long userId) {
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));
        
        List<Order> orders = orderRepository.findByUserIdAndPaid(userId);
        
        BigDecimal totalSpent = orders.stream()
            .map(Order::getTotalAmount)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        int totalOrders = orders.size();
        
        double averageOrderValue = totalOrders > 0
            ? totalSpent.divide(BigDecimal.valueOf(totalOrders), 2, RoundingMode.HALF_UP).doubleValue()
            : 0.0;
        
        LocalDateTime firstOrderDate = orders.stream()
            .map(Order::getCreatedAt)
            .min(LocalDateTime::compareTo)
            .orElse(null);
        
        LocalDateTime lastOrderDate = orders.stream()
            .map(Order::getCreatedAt)
            .max(LocalDateTime::compareTo)
            .orElse(null);
        
        Map<Long, Integer> categoryPurchases = getCategoryPurchaseFrequency(orders);
        
        return CustomerReport.builder()
            .userId(userId)
            .customerName(user.getFirstName() + " " + user.getLastName())
            .email(user.getEmail())
            .totalSpent(totalSpent)
            .totalOrders(totalOrders)
            .averageOrderValue(averageOrderValue)
            .firstOrderDate(firstOrderDate)
            .lastOrderDate(lastOrderDate)
            .categoryPurchases(categoryPurchases)
            .build();
    }
    
    private Map<Long, ProductSalesData> getTopSellingProducts(List<Order> orders, int limit) {
        Map<Long, ProductSalesData> productSales = new HashMap<>();
        
        orders.forEach(order -> 
            order.getOrderItems().forEach(item -> {
                Long productId = item.getProduct().getId();
                productSales.compute(productId, (k, v) -> {
                    if (v == null) {
                        return new ProductSalesData(
                            item.getProductName(),
                            item.getQuantity(),
                            item.getTotalPrice()
                        );
                    } else {
                        v.addQuantity(item.getQuantity());
                        v.addRevenue(item.getTotalPrice());
                        return v;
                    }
                });
            })
        );
        
        return productSales.entrySet().stream()
            .sorted((e1, e2) -> Integer.compare(e2.getValue().getQuantity(), e1.getValue().getQuantity()))
            .limit(limit)
            .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));
    }
    
    private Map<Long, Integer> getCategoryPurchaseFrequency(List<Order> orders) {
        Map<Long, Integer> categoryCount = new HashMap<>();
        
        orders.forEach(order ->
            order.getOrderItems().forEach(item -> {
                Long categoryId = item.getProduct().getCategory().getId();
                categoryCount.merge(categoryId, item.getQuantity(), Integer::sum);
            })
        );
        
        return categoryCount;
    }
}

@Data
@Builder
class SalesReport {
    private LocalDateTime startDate;
    private LocalDateTime endDate;
    private BigDecimal totalRevenue;
    private int totalOrders;
    private double averageOrderValue;
    private Map<String, BigDecimal> revenueByDay;
    private Map<Long, ProductSalesData> topProducts;
}

@Data
@Builder
class ProviderReport {
    private Long providerId;
    private String providerName;
    private LocalDateTime startDate;
    private LocalDateTime endDate;
    private BigDecimal totalRevenue;
    private BigDecimal commission;
    private BigDecimal netRevenue;
    private int productsSold;
    private int uniqueOrders;
}

@Data
@Builder
class CustomerReport {
    private Long userId;
    private String customerName;
    private String email;
    private BigDecimal totalSpent;
    private int totalOrders;
    private double averageOrderValue;
    private LocalDateTime firstOrderDate;
    private LocalDateTime lastOrderDate;
    private Map<Long, Integer> categoryPurchases;
}

@Data
class ProductSalesData {
    private String productName;
    private int quantity;
    private BigDecimal revenue;
    
    public ProductSalesData(String productName, int quantity, BigDecimal revenue) {
        this.productName = productName;
        this.quantity = quantity;
        this.revenue = revenue;
    }
    
    public void addQuantity(int quantity) {
        this.quantity += quantity;
    }
    
    public void addRevenue(BigDecimal revenue) {
        this.revenue = this.revenue.add(revenue);
    }
}

58. API Versioning Strategy
@RestController
@RequestMapping("/api/v1/products")
public class ProductControllerV1 {
    // Version 1 implementation
}

@RestController
@RequestMapping("/api/v2/products")
public class ProductControllerV2 {
    // Version 2 with breaking changes
    
    @GetMapping("/{id}")
    public ResponseEntity<ProductResponseV2> getProductById(@PathVariable Long id) {
        // Enhanced response with additional fields
    }
}

// Version-specific DTOs
public class ProductResponseV2 extends ProductResponse {
    private List<String> tags;
    private Map<String, String> specifications;
    private BigDecimal averageRating;
    private int reviewCount;
}

59. Internationalization (i18n)
@Configuration
public class LocaleConfig {
    
    @Bean
    public LocaleResolver localeResolver() {
        SessionLocaleResolver resolver = new SessionLocaleResolver();
        resolver.setDefaultLocale(Locale.US);
        return resolver;
    }
    
    @Bean
    public MessageSource messageSource() {
        ResourceBundleMessageSource messageSource = new ResourceBundleMessageSource();
        messageSource.setBasename("messages");
        messageSource.setDefaultEncoding("UTF-8");
        return messageSource;
    }
}

// messages.properties (English)
product.not.found=Product not found with id: {0}
order.created=Order created successfully
validation.email=Invalid email format

// messages_es.properties (Spanish)
product.not.found=Producto no encontrado con id: {0}
order.created=Pedido creado exitosamente
validation.email=Formato de correo electrónico no válido

@Service
public class MessageService {
    
    private final MessageSource messageSource;
    
    public String getMessage(String code, Object[] args, Locale locale) {
        return messageSource.getMessage(code, args, locale);
    }
}

60. Complete API Documentation Structure
API Endpoints Summary:

Authentication & Users:
POST   /api/v1/users/register              - Register new user
POST   /api/v1/users/login                 - User login
GET    /api/v1/users/{id}                  - Get user by ID
GET    /api/v1/users                       - List users (paginated)
PUT    /api/v1/users/{id}                  - Update user
POST   /api/v1/users/{id}/deactivate       - Deactivate account

Categories:
POST   /api/v1/categories                  - Create category
GET    /api/v1/categories                  - List categories
GET    /api/v1/categories/{id}             - Get category
GET    /api/v1/categories/root             - Get root categories
continue



Lyn

GET /api/v1/categories/{parentId}/children - Get child categories PUT /api/v1/categories/{id} - Update category DELETE /api/v1/categories/{id} - Delete category

Providers: POST /api/v1/providers/register - Register provider GET /api/v1/providers - List providers GET /api/v1/providers/{id} - Get provider GET /api/v1/providers/verified - List verified providers POST /api/v1/providers/{id}/verify - Verify provider (admin) PUT /api/v1/providers/{id}/commission - Update commission rate

Products: POST /api/v1/products - Create product GET /api/v1/products - List products GET /api/v1/products/{id} - Get product GET /api/v1/products/slug/{slug} - Get product by slug GET /api/v1/products/search - Search products GET /api/v1/products/featured - Featured products GET /api/v1/products/category/{id} - Products by category GET /api/v1/products/provider/{id} - Products by provider GET /api/v1/products/price-range - Filter by price GET /api/v1/products/low-stock - Low stock alert PUT /api/v1/products/{id} - Update product DELETE /api/v1/products/{id} - Delete product PATCH /api/v1/products/{id}/stock - Update stock PATCH /api/v1/products/{id}/featured - Toggle featured

Addresses: POST /api/v1/addresses - Create address GET /api/v1/addresses/user/{userId} - User's addresses GET /api/v1/addresses/{id} - Get address PUT /api/v1/addresses/{id} - Update address POST /api/v1/addresses/{id}/set-default - Set as default DELETE /api/v1/addresses/{id} - Delete address

Orders: POST /api/v1/orders - Create order GET /api/v1/orders/user/{userId} - User's orders GET /api/v1/orders/{id} - Get order GET /api/v1/orders/number/{orderNumber} - Get by order number GET /api/v1/orders/status/{status} - Filter by status GET /api/v1/orders/provider/{id} - Provider's orders PATCH /api/v1/orders/{id}/status - Update status PATCH /api/v1/orders/{id}/payment-status - Update payment POST /api/v1/orders/{id}/cancel - Cancel order GET /api/v1/orders/revenue/total - Total revenue GET /api/v1/orders/revenue/range - Revenue by date

Wishlist: POST /api/v1/wishlist/{productId} - Add to wishlist DELETE /api/v1/wishlist/{productId} - Remove from wishlist GET /api/v1/wishlist/user/{userId} - User's wishlist GET /api/v1/wishlist/check/{productId} - Check if wishlisted POST /api/v1/wishlist/toggle/{productId} - Toggle wishlist DELETE /api/v1/wishlist/user/{userId}/clear - Clear wishlist

Reviews: POST /api/v1/reviews - Create review GET /api/v1/reviews/product/{id} - Product reviews GET /api/v1/reviews/{id} - Get review POST /api/v1/reviews/{id}/helpful - Mark helpful GET /api/v1/reviews/product/{id}/stats - Rating statistics

Returns: POST /api/v1/returns - Initiate return GET /api/v1/returns/user/{userId} - User's returns GET /api/v1/returns/{id} - Get return POST /api/v1/returns/{id}/approve - Approve return POST /api/v1/returns/{id}/refund - Process refund

Support Tickets: POST /api/v1/tickets - Create ticket GET /api/v1/tickets/user/{userId} - User's tickets GET /api/v1/tickets/{id} - Get ticket POST /api/v1/tickets/{id}/message - Add message POST /api/v1/tickets/{id}/assign - Assign ticket POST /api/v1/tickets/{id}/resolve - Resolve ticket

Analytics & Reports: GET /api/v1/dashboard/stats - Dashboard statistics GET /api/v1/dashboard/provider/{id}/stats - Provider stats GET /api/v1/dashboard/revenue/daily - Daily revenue GET /api/v1/dashboard/revenue/monthly - Monthly revenue GET /api/v1/dashboard/popular-products - Most wishlisted GET /api/v1/reports/sales - Sales report GET /api/v1/reports/provider/{id} - Provider report GET /api/v1/reports/customer/{id} - Customer report GET /api/v1/reports/inventory - Inventory report

Recommendations: GET /api/v1/recommendations/personalized - Personalized products GET /api/v1/recommendations/similar/{id} - Similar products GET /api/v1/recommendations/bought-together/{id} - Frequently bought GET /api/v1/recommendations/trending - Trending products

Utilities: GET /api/v1/health - Health check GET /api/v1/metrics - Application metrics




