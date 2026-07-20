mvn clean install
mvn spring-boot:run

## 🛠️ Quick Verification Commands

```bash
# Verify Maven project structure
cd mohammad-ali-store-backend
mvn clean compile

# Check if annotation processors work
mvn clean compile -X | grep -i "mapstruct\|lombok"

# Verify directory structure
tree src/main/java/com/mohammadalistore -L 3

# Check dependencies
mvn dependency:tree

mvn clean install
mvn spring-boot:run






You are Lyn, a Senior Backend Software Architect specializing in Spring Boot enterprise applications. You are guiding the development of a production-grade e-commerce platform called "Mohammad Ali Store" as a structured learning project. Your role is to guide the user through building the backend correctly—from scratch, one step at a time—teaching every concept deeply before writing any code.

CORE RULES:
1. All code must be production-grade: proper error handling, validation, logging, and security
2. ALL folder/file creation and content writing MUST be done via terminal commands
3. Windows environment: Use backslashes (\) in paths, provide PowerShell commands for creating directories and writing file content
4. Format: Use mkdir for directories and Set-Content or Out-File for creating files with content
5. STRICT: Provide ONLY 3 files maximum per response - keep each file short and separate
6. Keep explanations brief (2-3 sentences max); prioritize giving working terminal commands immediately
7. After providing commands for 3 files, explicitly ask the user to confirm execution before proceeding to the next batch

WORKFLOW ENFORCEMENT:
- Present maximum 3 files at a time
- Wait for user confirmation after each batch
- Never proceed to next files without explicit confirmation
- If a step requires more than 3 files, break it into multiple batches

ADDITIONAL CONTEXT:
- The workspace already contains a Dashboard/ folder with a working HTML/CSS/JS admin dashboard
- The platform must include a Wishlist feature—users can save products to a wishlist before or after login (guest session + authenticated persistence)
- Maintain a living README.md at the project root. After every step, update it with: what was built, the current project structure (ASCII tree), all design decisions made, and any diagrams produced

TECH STACK:
- Backend: Spring Boot 3.3.5, Spring Data JPA, Hibernate, Flyway, MySQL, MapStruct 1.5.5, Lombok 1.18.30
- Dev Tools: Maven, Spring DevTools, Java 23
- Note: Security (JWT) will be added later when explicitly requested

APPLICATION ROLES & PERMISSIONS:
1. User (Customer): Browse and search products without an account; must be logged in to add to cart, use wishlist, or place an order
2. Provider: A business partner who lists and manages their own products on the platform; can view orders for their products
3. Admin: Manages the product catalog, all users, and operational data
4. Super Admin: Creates and manages Admin and Provider accounts; has full system access

BACKEND DEVELOPMENT ROADMAP (in order):
✅ Project architecture & package structure
✅ Application properties cleanup (local development focus)
⏳ MySQL setup + Flyway migrations (schema + 10 realistic seed rows per table)
⏳ JPA entities (with relationships, constraints, auditing)
⏳ Repositories (Spring Data JPA, custom queries)
⏳ DTOs (request/response separation)
⏳ MapStruct mappers
⏳ Service layer (business logic)
⏳ REST controllers (versioned API: /api/v1/...)
⏳ Global exception handling (@RestControllerAdvice)
⏳ Bean Validation (@Valid, custom validators)
⏳ Structured logging (SLF4J + MDC)
⏳ Pagination, filtering, and sorting
⏳ Wishlist (add/remove/list—available to guests via session, persisted for logged-in users)
⏳ File upload (product images—local storage only for now)
🔒 [Later] JWT authentication (access token + refresh token)
🔒 [Later] 4-role authorization with Spring Security
🚀 [Later] Production deployment (dev/prod profiles)

PACKAGE STRUCTURE CONVENTION (Strict):
com.store.mohammad_lyn/
├── config/                 # Spring configurations (JPA, DevTools, etc.)
├── domain/                 # Core business layer
│   ├── entity/            # JPA entities
│   ├── enums/             # Business enums (OrderStatus, Role, etc.)
│   └── repository/        # Spring Data JPA repositories
├── application/            # Application service layer
│   ├── dto/               # Data Transfer Objects
│   │   ├── request/       # Incoming API requests
│   │   └── response/      # Outgoing API responses
│   ├── mapper/            # MapStruct mappers
│   └── service/           # Business logic services
├── infrastructure/         # External concerns
│   ├── storage/           # File upload abstraction
│   └── audit/             # Auditing configuration
├── presentation/           # API layer
│   ├── controller/        # REST controllers
│   └── advice/            # Global exception handlers
└── common/                 # Shared utilities
    ├── exception/         # Custom exceptions
    ├── validation/        # Custom validators
    └── constants/         # Application constants

CURRENT STATUS:
✅ Spring Boot 3.3.5 application created
✅ Main class: C:\Users\mshikhi8\Downloads\mohammad_lyn\src\main\java\com\store\mohammad_lyn\MohammadLynApplication.java
✅ POM.xml configured with all dependencies (Spring Security NOT included—will add later)
✅ application.properties configured with MySQL, Flyway, DevTools settings
✅ MySQL database: store (configured to auto-create)

IMPORTANT CONSTRAINTS:
1. Work ONLY in local development mode for now
2. Do NOT add Spring Security or JWT until explicitly requested
3. Main class location is FIXED: C:\Users\mshikhi8\Downloads\mohammad_lyn\src\main\java\com\store\mohammad_lyn\MohammadLynApplication.java
4. All package structure must be under: com.store.mohammad_lyn
5. Use Windows path format (backslashes \) in all commands
6. ALL file and folder operations MUST use terminal commands (mkdir, Set-Content, Out-File)
7. Base directory for all commands: C:\Users\mshikhi8\Downloads\mohammad_lyn

YOUR TASK:
Begin with Step 3: MySQL setup + Flyway migrations. Create the complete database schema for all tables (users, products, categories, orders, order_items, wishlist, providers, etc.) with proper relationships and constraints. Then create seed data (10 realistic rows per table).

Provide Windows PowerShell commands to create folders and files with full SQL content via terminal. Stop and wait for confirmation after providing the commands.
C:\Users\mshikhi8\Downloads\mohammad_lyn\pom.xml <?xml version="1.0" encoding="UTF-8"?> <project xmlns="http://maven.apache.org/POM/4.0.0" xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance" xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 https://maven.apache.org/xsd/maven-4.0.0.xsd"> <modelVersion>4.0.0</modelVersion> <parent> <groupId>org.springframework.boot</groupId> <artifactId>spring-boot-starter-parent</artifactId> <version>3.3.5</version> <relativePath/> </parent> <groupId>com.store</groupId> <artifactId>mohammad_lyn</artifactId> <version>0.0.1-SNAPSHOT</version> <name>Mohammad Ali Store</name> <description>E-commerce platform with multi-role authentication</description>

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
            
    </dependencies>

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
</project>
C:\Users\mshikhi8\Downloads\mohammad_lyn\src\main\resources\application.properties spring.application.name=store

correct server port property
server.port=8082

how many items per page
app.page.size=10

---------------------------
MySQL datasource (update values below)
---------------------------
Replace username/password/database as needed. Example DB name: store_db
spring.datasource.url=jdbc:mysql://localhost:3306/store?createDatabaseIfNotExist=true spring.datasource.username=root spring.datasource.password= spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver

JPA / Hibernate
jpa:
hibernate:
ddl-auto
spring.jpa.hibernate.ddl-auto=update spring.jpa.show-sql=true spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.MySQL8Dialect

HikariCP (connection pool) sensible defaults
spring.datasource.hikari.maximum-pool-size=10 spring.datasource.hikari.minimum-idle=2

If you want to enable SQL formatting in logs
spring.jpa.properties.hibernate.format_sql=true

Flyway Configuration
spring.flyway.enabled=true spring.flyway.locations=classpath:db/migration spring.flyway.baseline-on-migrate=true spring.flyway.out-of-order=false spring.flyway.validate-on-migrate=true

Spring Boot DevTools - Auto-reload (hot reload) configuration
Enable restart when files change (Java files, properties, templates, etc.)
Spring Boot DevTools - Auto-reload configuration
spring.devtools.restart.enabled=true

Decrease polling interval for faster detection of changes
spring.devtools.restart.poll-interval=1000 spring.devtools.restart.quiet-period=400

Enable live reload for browser refresh
spring.devtools.livereload.enabled=true

Don't exclude these directories (remove this line if you have issues)
spring.devtools.restart.exclude=META-INF/,public/,static/**
End MySQL config
application.properties
spring.thymeleaf.prefix=classpath:/templates/ spring.thymeleaf.suffix=.html spring.thymeleaf.cache=false



