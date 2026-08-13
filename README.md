# E-Commerce Microservices Application

A complete Java-based microservices architecture for an e-commerce platform built with Spring Boot, Spring Cloud, and modern cloud-native technologies.

## 📋 Table of Contents

- [Project Overview](#project-overview)
- [Architecture](#architecture)
- [Tech Stack](#tech-stack)
- [Prerequisites](#prerequisites)
- [Project Structure](#project-structure)
- [Detailed Setup Instructions](#detailed-setup-instructions)
- [Running Individual Services](#running-individual-services)
- [API Gateway Routes](#api-gateway-routes)
- [Database Configuration](#database-configuration)
- [Message Queue Setup](#message-queue-setup)
- [Service Discovery](#service-discovery)
- [Testing the Application](#testing-the-application)
- [Troubleshooting](#troubleshooting)
- [Contributing](#contributing)

---

## 📌 Project Overview

This is a production-ready microservices architecture for an e-commerce platform that demonstrates:

- **Service Independence**: Each service manages its own database and business logic
- **Service Discovery**: Using Netflix Eureka for dynamic service registration
- **API Gateway**: Centralized entry point for all client requests
- **Inter-Service Communication**: RabbitMQ for asynchronous messaging and Kafka for event streaming
- **Database Isolation**: PostgreSQL databases per microservice
- **Security**: JWT-based authentication and authorization
- **Scalability**: Horizontally scalable microservices

---

## 🏗️ Architecture

```
┌─────────────────────────────────────────────────────┐
│                   Client Applications                │
└────────────────────┬────────────────────────────────┘
                     │
                     ▼
        ┌────────────────────────────┐
        │    API Gateway (8085)      │
        │   Spring Cloud Gateway     │
        └────────┬───────────────────┘
                 │
    ┌────────────┼────────────┬─────────────┬──────────────┐
    │            │            │             │              │
    ▼            ▼            ▼             ▼              ▼
┌────────────┐ ┌───────────┐ ┌────────────┐ ┌───────────┐ ┌──────────────┐
│  Eureka    │ │ Product   │ │   Order    │ │   User    │ │ Inventory    │
│  Server    │ │ Service   │ │  Service   │ │ Service   │ │ Service      │
│  (8761)    │ │  (8081)   │ │  (8082)    │ │ (8083)    │ │ (8084)       │
└────────────┘ └─────┬─────┘ └─────┬──────┘ └─────┬─────┘ └──────┬───────┘
                     │             │              │              │
          ┌──────────┴─────────┬───┴──────────┬───┴──────────┬───┴──────┐
          │                    │              │              │          │
          ▼                    ▼              ▼              ▼          ▼
      ┌────────┐          ┌────────┐    ┌────────┐     ┌────────┐ ┌────────┐
      │ PostgreSQL Product │ PostgreSQL Order │ PostgreSQL User │ PostgreSQL Inventory │
      └────────┘          └────────┘    └────────┘     └────────┘ └────────┘
          
          ┌──────────────────────────────────────────┐
          │        Message Brokers                  │
          │  • RabbitMQ (Order ↔ Inventory)         │
          │  • Kafka (Order Events Audit Stream)    │
          └──────────────────────────────────────────┘
```

---

## 🛠️ Tech Stack

### Core Framework
- **Java 21** - Latest LTS Java version
- **Spring Boot 3.2.4** - Microservice framework
- **Spring Cloud 2023.0.1** - Distributed systems toolkit

### Cloud & Service Discovery
- **Netflix Eureka** - Service registry and discovery
- **Spring Cloud Gateway** - API Gateway with routing and filtering
- **Spring Cloud LoadBalancer** - Client-side load balancing

### Data Access
- **Spring Data JPA** - ORM abstraction over Hibernate
- **PostgreSQL 42.7.3** - Relational database

### Messaging
- **RabbitMQ** - Synchronous message queue (Order ↔ Inventory)
- **Apache Kafka** - Event streaming (Order audit logs)
- **Spring Boot AMQP** - RabbitMQ integration

### Security
- **Spring Security** - Authentication & Authorization framework
- **JJWT 0.12.5** - JWT token management

### Code Generation & Mapping
- **Lombok 1.18.34** - Boilerplate reduction (getters, setters, constructors)
- **MapStruct 1.5.5** - Type-safe bean mapping

### Monitoring
- **Spring Boot Actuator** - Health checks and metrics
- **Spring Validation (JSR-380)** - Bean validation

---

## ✅ Prerequisites

Before you begin, ensure you have the following installed on your local machine:

### 1. **Java Development Kit (JDK) 21**
   ```bash
   # Check Java version
   java -version
   
   # Expected output: 
   # openjdk version "21.x.x" or later
   ```
   - Download from [Oracle JDK 21](https://www.oracle.com/java/technologies/downloads/#java21) or use OpenJDK
   - Set `JAVA_HOME` environment variable

### 2. **Maven 3.8.1+**
   ```bash
   # Check Maven version
   mvn -version
   
   # Expected output:
   # Apache Maven 3.8.1 or higher
   ```
   - Download from [Maven Downloads](https://maven.apache.org/download.cgi)
   - Add Maven `bin` directory to your PATH

### 3. **PostgreSQL 13+**
   ```bash
   # Check PostgreSQL version
   psql --version
   
   # Expected output:
   # psql (PostgreSQL) 13.x or higher
   ```
   - Download from [PostgreSQL Downloads](https://www.postgresql.org/download/)
   - Recommended: PostgreSQL 15+
   - Installation includes pgAdmin (optional GUI tool)

### 4. **RabbitMQ 3.12+**
   ```bash
   # After installation, verify it's running
   # On Windows: Check Services
   # On Linux/Mac: rabbitmqctl status
   ```
   - Download from [RabbitMQ Downloads](https://www.rabbitmq.com/download.html)
   - Default credentials: `guest / guest`
   - Management UI: http://localhost:15672

### 5. **Apache Kafka 3.6+** (Optional, for event streaming)
   ```bash
   # Check Kafka version
   kafka-topics.sh --version
   ```
   - Download from [Apache Kafka Downloads](https://kafka.apache.org/downloads)
   - Used for order event audit streaming

### 6. **Git**
   ```bash
   git --version
   ```
   - Download from [Git Downloads](https://git-scm.com/downloads)

### 7. **IDE (Recommended)**
   - **IntelliJ IDEA** (Community or Ultimate)
   - **Eclipse IDE** with Spring Tools
   - **VS Code** with Extension Pack for Java

### 8. **Postman or cURL** (For API Testing)
   - Postman: [Download](https://www.postman.com/downloads/)
   - cURL: Usually pre-installed on Linux/Mac, available on Windows 10+

---

## 📁 Project Structure

```
ecommerce-microservices/
├── pom.xml                          # Parent POM with centralized dependencies
├── README.md                        # This file
│
├── common/                          # Shared library across all services
│   ├── pom.xml
│   ├── src/main/java/com/ecommerce/common/
│   │   ├── dto/                    # Shared DTOs (ApiResponse, exceptions)
│   │   ├── exception/              # Common exception classes
│   │   └── handler/                # Global exception handler
│   └── src/main/resources/
│
├── eureka/                          # Service Discovery Server
│   ├── pom.xml
│   ├── src/main/java/com/ecommerce/eureka/
│   │   └── EurekaApplication.java  # @EnableEurekaServer
│   └── src/main/resources/
│       └── application.yml          # Port: 8761
│
├── apigateway/                      # API Gateway (Entry Point)
│   ├── pom.xml
│   ├── src/main/java/com/ecommerce/apigateway/
│   │   ├── ApiGatewayApplication.java
│   │   ├── config/                 # Gateway configuration
│   │   └── filter/                 # Custom filters
│   └── src/main/resources/
│       └── application.yml          # Port: 8085, Routes
│
├── product-service/                 # Product Management Microservice
│   ├── pom.xml
│   ├── src/main/java/com/ecommerce/product/
│   │   ├── ProductServiceApplication.java
│   │   ├── controller/             # REST endpoints
│   │   ├── service/                # Business logic
│   │   ├── repository/             # Data access (JPA)
│   │   ├── entity/                 # JPA entities
│   │   ├── dto/                    # Data Transfer Objects
│   │   ├── mapper/                 # MapStruct mappers
│   │   └── exception/              # Custom exceptions
│   └── src/main/resources/
│       ├── application.yml          # Port: 8081
│       └── db/migration/            # Flyway migrations (if applicable)
│
├── order-service/                   # Order Processing Microservice
│   ├── pom.xml
│   ├── src/main/java/com/ecommerce/order/
│   │   ├── OrderServiceApplication.java
│   │   ├── controller/             # REST endpoints
│   │   ├── service/                # Business logic
│   │   ├── repository/             # Data access (JPA)
│   │   ├── entity/                 # JPA entities
│   │   ├── dto/                    # Data Transfer Objects
│   │   ├── mapper/                 # MapStruct mappers
│   │   ├── messaging/              # RabbitMQ & Kafka integration
│   │   └── exception/              # Custom exceptions
│   └── src/main/resources/
│       ├── application.yml          # Port: 8082
│       └── rabbitmq/               # RabbitMQ configuration
│
├── user-service/                    # User & Authentication Microservice
│   ├── pom.xml
│   ├── src/main/java/com/ecommerce/user/
│   │   ├── UserServiceApplication.java
│   │   ├── controller/             # REST endpoints (/auth, /users)
│   │   ├── service/                # Authentication & user logic
│   │   ├── repository/             # Data access (JPA)
│   │   ├── entity/                 # JPA entities
│   │   ├── dto/                    # Data Transfer Objects
│   │   ├── security/               # JWT & Spring Security config
│   │   ├── mapper/                 # MapStruct mappers
│   │   └── exception/              # Custom exceptions
│   └── src/main/resources/
│       └── application.yml          # Port: 8083
│
└── inventory-service/               # Inventory Management Microservice
    ├── pom.xml
    ├── src/main/java/com/ecommerce/inventory/
    │   ├── InventoryServiceApplication.java
    │   ├── controller/             # REST endpoints
    │   ├── service/                # Business logic
    │   ├── repository/             # Data access (JPA)
    │   ├── entity/                 # JPA entities
    │   ├── dto/                    # Data Transfer Objects
    │   ├── messaging/              # RabbitMQ listener
    │   ├── mapper/                 # MapStruct mappers
    │   └── exception/              # Custom exceptions
    └── src/main/resources/
        ├── application.yml          # Port: 8084
        └── rabbitmq/               # RabbitMQ consumer configuration
```

---

## 🚀 Detailed Setup Instructions

### Step 1: Clone the Repository

```bash
# Clone the repository
git clone https://github.com/Sangharsh07/ecommerce-microservices.git

# Navigate to the project directory
cd ecommerce-microservices

# Verify the project structure
ls -la
```

### Step 2: Install and Configure PostgreSQL

#### On Windows:
1. Download PostgreSQL installer from [postgresql.org](https://www.postgresql.org/download/windows/)
2. Run the installer and follow the setup wizard
3. Remember the password for the `postgres` superuser
4. Default port is `5432`

#### On macOS (Using Homebrew):
```bash
brew install postgresql@15
brew services start postgresql@15
```

#### On Linux (Ubuntu/Debian):
```bash
sudo apt update
sudo apt install postgresql postgresql-contrib
sudo systemctl start postgresql
```

#### Create Databases for Each Service:

```bash
# Connect to PostgreSQL
psql -U postgres

# Inside psql, create databases for each microservice
CREATE DATABASE product_db;
CREATE DATABASE order_db;
CREATE DATABASE user_db;
CREATE DATABASE inventory_db;

# Verify databases were created
\l

# Exit psql
\q
```

**Or using a single command:**
```bash
# Create all databases at once
for db in product_db order_db user_db inventory_db; do
  psql -U postgres -c "CREATE DATABASE $db;"
done
```

### Step 3: Install and Configure RabbitMQ

#### On Windows:
1. Download RabbitMQ from [rabbitmq.com](https://www.rabbitmq.com/install-windows.html)
2. Install Erlang first (prerequisite)
3. Install RabbitMQ
4. Start RabbitMQ service

#### On macOS (Using Homebrew):
```bash
brew install rabbitmq
brew services start rabbitmq
```

#### On Linux (Ubuntu/Debian):
```bash
sudo apt update
sudo apt install rabbitmq-server
sudo systemctl start rabbitmq-server
```

#### Verify RabbitMQ is Running:

```bash
# Access RabbitMQ Management Console
# URL: http://localhost:15672
# Username: guest
# Password: guest
```

### Step 4: Configure Java and Maven

```bash
# Set JAVA_HOME (replace with your actual Java installation path)

# On Windows:
set JAVA_HOME=C:\Program Files\Java\jdk-21

# On macOS/Linux:
export JAVA_HOME=/Library/Java/JavaVirtualMachines/openjdk-21.jdk/Contents/Home
# Or for system-wide: add to ~/.bash_profile or ~/.zshrc

# Verify Java and Maven configuration
java -version
javac -version
mvn -version
```

### Step 5: Update Service Configuration

Each service has an `application.yml` file that needs to be configured with your PostgreSQL and RabbitMQ details.

#### Product Service Configuration
**File:** `product-service/src/main/resources/application.yml`

```yaml
server:
  port: 8081

spring:
  application:
    name: product-service
  jpa:
    hibernate:
      ddl-auto: update
    database: POSTGRESQL
    show-sql: false
    properties:
      hibernate:
        dialect: org.hibernate.dialect.PostgreSQLDialect
  datasource:
    url: jdbc:postgresql://localhost:5432/product_db
    username: postgres
    password: your_postgres_password
    driver-class-name: org.postgresql.Driver
  
eureka:
  client:
    service-url:
      defaultZone: http://localhost:8761/eureka/
  instance:
    prefer-ip-address: true
    lease-renewal-interval-in-seconds: 10
    lease-expiration-duration-in-seconds: 30

management:
  endpoints:
    web:
      exposure:
        include: health,metrics,info
```

#### Order Service Configuration
**File:** `order-service/src/main/resources/application.yml`

```yaml
server:
  port: 8082

spring:
  application:
    name: order-service
  jpa:
    hibernate:
      ddl-auto: update
    database: POSTGRESQL
    show-sql: false
    properties:
      hibernate:
        dialect: org.hibernate.dialect.PostgreSQLDialect
  datasource:
    url: jdbc:postgresql://localhost:5432/order_db
    username: postgres
    password: your_postgres_password
    driver-class-name: org.postgresql.Driver
  
  # RabbitMQ Configuration
  rabbitmq:
    host: localhost
    port: 5672
    username: guest
    password: guest
  
  # Kafka Configuration
  kafka:
    bootstrap-servers: localhost:9092
    producer:
      key-serializer: org.apache.kafka.common.serialization.StringSerializer
      value-serializer: org.springframework.kafka.support.serializer.JsonSerializer
    topic:
      name: order-events
  
eureka:
  client:
    service-url:
      defaultZone: http://localhost:8761/eureka/
  instance:
    prefer-ip-address: true
    lease-renewal-interval-in-seconds: 10
    lease-expiration-duration-in-seconds: 30

management:
  endpoints:
    web:
      exposure:
        include: health,metrics,info
```

#### User Service Configuration
**File:** `user-service/src/main/resources/application.yml`

```yaml
server:
  port: 8083

spring:
  application:
    name: user-service
  jpa:
    hibernate:
      ddl-auto: update
    database: POSTGRESQL
    show-sql: false
    properties:
      hibernate:
        dialect: org.hibernate.dialect.PostgreSQLDialect
  datasource:
    url: jdbc:postgresql://localhost:5432/user_db
    username: postgres
    password: your_postgres_password
    driver-class-name: org.postgresql.Driver

eureka:
  client:
    service-url:
      defaultZone: http://localhost:8761/eureka/
  instance:
    prefer-ip-address: true
    lease-renewal-interval-in-seconds: 10
    lease-expiration-duration-in-seconds: 30

# JWT Configuration
jwt:
  secret: your_super_secret_jwt_key_min_256_chars_xxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxx
  expiration: 86400000  # 24 hours in milliseconds

management:
  endpoints:
    web:
      exposure:
        include: health,metrics,info
```

#### Inventory Service Configuration
**File:** `inventory-service/src/main/resources/application.yml`

```yaml
server:
  port: 8084

spring:
  application:
    name: inventory-service
  jpa:
    hibernate:
      ddl-auto: update
    database: POSTGRESQL
    show-sql: false
    properties:
      hibernate:
        dialect: org.hibernate.dialect.PostgreSQLDialect
  datasource:
    url: jdbc:postgresql://localhost:5432/inventory_db
    username: postgres
    password: your_postgres_password
    driver-class-name: org.postgresql.Driver
  
  # RabbitMQ Configuration
  rabbitmq:
    host: localhost
    port: 5672
    username: guest
    password: guest

eureka:
  client:
    service-url:
      defaultZone: http://localhost:8761/eureka/
  instance:
    prefer-ip-address: true
    lease-renewal-interval-in-seconds: 10
    lease-expiration-duration-in-seconds: 30

management:
  endpoints:
    web:
      exposure:
        include: health,metrics,info
```

### Step 6: Build the Project

```bash
# Navigate to the project root
cd ecommerce-microservices

# Clean and build all modules
mvn clean install -DskipTests

# Expected output:
# [INFO] BUILD SUCCESS
# [INFO] Total time: ~2-3 minutes (depending on your internet speed)
```

If you encounter build issues:
```bash
# Force update dependencies
mvn clean install -U -DskipTests

# Rebuild specific module (e.g., common)
mvn clean install -pl common -DskipTests
```

---

## 🏃 Running Individual Services

### Terminal Setup

**Recommended:** Use 6 terminal windows/tabs, one for each service + one for monitoring.

### 1. Start Eureka Service Discovery (Port 8761)

**Terminal 1:**
```bash
cd ecommerce-microservices/eureka
mvn spring-boot:run

# Expected output:
# 2024-XX-XX 10:30:15 - Started EurekaApplication
# Eureka Server running at: http://localhost:8761/eureka
```

**Verify:** Open browser → http://localhost:8761

---

### 2. Start API Gateway (Port 8085)

**Terminal 2:**
```bash
cd ecommerce-microservices/apigateway
mvn spring-boot:run

# Expected output:
# 2024-XX-XX 10:31:15 - Started ApiGatewayApplication
# API Gateway running at: http://localhost:8085
```

---

### 3. Start Product Service (Port 8081)

**Terminal 3:**
```bash
cd ecommerce-microservices/product-service
mvn spring-boot:run

# Expected output:
# 2024-XX-XX 10:32:15 - Started ProductServiceApplication
# Product Service registered with Eureka
```

---

### 4. Start User Service (Port 8083)

**Terminal 4:**
```bash
cd ecommerce-microservices/user-service
mvn spring-boot:run

# Expected output:
# 2024-XX-XX 10:33:15 - Started UserServiceApplication
# User Service registered with Eureka
```

---

### 5. Start Order Service (Port 8082)

**Terminal 5:**
```bash
cd ecommerce-microservices/order-service
mvn spring-boot:run

# Expected output:
# 2024-XX-XX 10:34:15 - Started OrderServiceApplication
# Order Service registered with Eureka
```

---

### 6. Start Inventory Service (Port 8084)

**Terminal 6:**
```bash
cd ecommerce-microservices/inventory-service
mvn spring-boot:run

# Expected output:
# 2024-XX-XX 10:35:15 - Started InventoryServiceApplication
# Inventory Service registered with Eureka
```

---

### Verify All Services are Running

```bash
# Check Eureka Dashboard
curl -s http://localhost:8761/eureka/apps | grep -o '<app>.*</app>'

# Or visit in browser:
# http://localhost:8761
```

Expected registered instances:
- product-service
- order-service
- user-service
- inventory-service
- apigateway (optional)

---

## 🔀 API Gateway Routes

The API Gateway routes all requests to appropriate microservices:

| Route | Microservice | Port | Path Pattern |
|-------|--------------|------|--------------|
| Product Service | product-service | 8081 | `/api/products/**` |
| Order Service | order-service | 8082 | `/api/orders/**` |
| User/Auth Service | user-service | 8083 | `/api/users/**`, `/api/auth/**` |
| Inventory Service | inventory-service | 8084 | `/api/inventory/**` |

### Gateway Configuration
**File:** `apigateway/src/main/resources/application.yml`

```yaml
spring:
  cloud:
    gateway:
      routes:
        - id: product-service
          uri: lb://product-service
          predicates:
            - Path=/api/products/**
          filters:
            - StripPrefix=1
        
        - id: order-service
          uri: lb://order-service
          predicates:
            - Path=/api/orders/**
          filters:
            - StripPrefix=1
        
        - id: user-service
          uri: lb://user-service
          predicates:
            - Path=/api/users/**, /api/auth/**
          filters:
            - StripPrefix=1
        
        - id: inventory-service
          uri: lb://inventory-service
          predicates:
            - Path=/api/inventory/**
          filters:
            - StripPrefix=1
```

---

## 🗄️ Database Configuration

### PostgreSQL Connection Details

Each service connects to its own PostgreSQL database:

```
Host: localhost
Port: 5432
Username: postgres
Password: [your configured password]

Databases:
- product_db → Product Service
- order_db → Order Service
- user_db → User Service
- inventory_db → Inventory Service
```

### Connecting with pgAdmin (Optional GUI)

1. Open pgAdmin (usually at http://localhost:5050)
2. Add Server:
   - Name: Local PostgreSQL
   - Host: localhost
   - Port: 5432
   - Username: postgres
   - Password: [your password]
3. Browse databases under "Databases" section

### Schema Creation

Hibernate automatically creates tables via `ddl-auto: update` setting. First run will create all tables.

For manual schema initialization, use SQL:
```sql
-- Product Service Schema
CREATE TABLE IF NOT EXISTS products (
    id BIGINT PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    description TEXT,
    price DECIMAL(10, 2),
    stock_quantity INT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Similar tables for Orders, Users, Inventory
```

---

## 📨 Message Queue Setup

### RabbitMQ Configuration

#### Default Credentials
```
Username: guest
Password: guest
Host: localhost
Port: 5672 (AMQP)
Management UI Port: 15672
```

#### RabbitMQ Management Console
```
URL: http://localhost:15672
Username: guest
Password: guest
```

#### Message Flow

**Order Service → Inventory Service (RabbitMQ)**

When an order is placed:
1. Order Service publishes a "ReservationCommand" to RabbitMQ
2. Inventory Service listens and processes the command
3. Confirms or rejects reservation

```java
// Example in Order Service
@RabbitListener(queues = "inventory.reservation")
public void consumeReservationResponse(ReservationResponse response) {
    // Process reservation response
}

// In Inventory Service
@RabbitListener(queues = "order.reserve")
public void handleReservationRequest(ReservationCommand command) {
    // Reserve inventory
}
```

#### Enable RabbitMQ Queues

Queues are auto-created by services on startup. To manually verify:

```bash
# Using RabbitMQ CLI
rabbitmqctl list_queues

# Via Management UI
# Navigate to: http://localhost:15672
# Tab: "Queues and Streams"
```

---

### Kafka Configuration (Optional)

Used for order event audit logging.

#### Start Kafka (if configured)

```bash
# Download Kafka from https://kafka.apache.org/downloads

# Start Zookeeper
bin/zookeeper-server-start.sh config/zookeeper.properties

# In another terminal, start Kafka
bin/kafka-server-start.sh config/server.properties

# Create topic (optional, auto-created by Spring)
bin/kafka-topics.sh --create --topic order-events \
  --bootstrap-server localhost:9092 --partitions 3 --replication-factor 1
```

---

## 🔐 Service Discovery

### Eureka Server

**URL:** http://localhost:8761

#### Dashboard Information
- **Instances currently registered with Eureka** - Shows all running services
- **General Info** - Eureka server status
- **Instance Info** - Details of each registered instance

#### Service Registration Details

Each service registers with Eureka automatically via:
```yaml
eureka:
  client:
    service-url:
      defaultZone: http://localhost:8761/eureka/
  instance:
    prefer-ip-address: true
    lease-renewal-interval-in-seconds: 10
    lease-expiration-duration-in-seconds: 30
```

#### Service-to-Service Communication

Services communicate using service names:

```java
// Using RestTemplate with Eureka
@Bean
public RestTemplate restTemplate() {
    return new RestTemplate();
}

// Inject and use
private RestTemplate restTemplate;

// Call another service by name
restTemplate.getForObject("http://product-service/products", List.class);
```

---

## ✅ Testing the Application

### 1. Test Service Registration

```bash
# Check if all services are registered in Eureka
curl http://localhost:8761/eureka/apps

# Should show all 4 services as UP
```

### 2. Test API Gateway Routing

#### Using cURL

```bash
# Test Product Service through Gateway
curl http://localhost:8085/api/products/

# Test User Service - Registration
curl -X POST http://localhost:8085/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "username": "testuser",
    "password": "password123",
    "email": "test@example.com"
  }'

# Test User Service - Login
curl -X POST http://localhost:8085/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "testuser",
    "password": "password123"
  }'
```

#### Using Postman

1. **Create a new collection:** "E-Commerce APIs"
2. **Add requests:**

**Request 1: Register User**
```
Method: POST
URL: http://localhost:8085/api/auth/register
Body (JSON):
{
  "username": "john_doe",
  "password": "SecurePass123!",
  "email": "john@example.com",
  "firstName": "John",
  "lastName": "Doe"
}
```

**Request 2: Login**
```
Method: POST
URL: http://localhost:8085/api/auth/login
Body (JSON):
{
  "username": "john_doe",
  "password": "SecurePass123!"
}

Response: Returns JWT token
```

**Request 3: Get Products**
```
Method: GET
URL: http://localhost:8085/api/products/
Headers:
  Authorization: Bearer [token_from_login]
```

**Request 4: Create Product**
```
Method: POST
URL: http://localhost:8085/api/products/
Headers:
  Authorization: Bearer [token_from_login]
  Content-Type: application/json
Body (JSON):
{
  "name": "Laptop",
  "description": "High performance laptop",
  "price": 999.99,
  "stockQuantity": 50
}
```

**Request 5: Create Order**
```
Method: POST
URL: http://localhost:8085/api/orders/
Headers:
  Authorization: Bearer [token_from_login]
  Content-Type: application/json
Body (JSON):
{
  "userId": 1,
  "productId": 1,
  "quantity": 2,
  "totalPrice": 1999.98
}
```

**Request 6: Get Order Status**
```
Method: GET
URL: http://localhost:8085/api/orders/{orderId}
Headers:
  Authorization: Bearer [token_from_login]
```

### 3. Health Check Endpoints

```bash
# Check Eureka health
curl http://localhost:8761/eureka/apps/eureka

# Check API Gateway health
curl http://localhost:8085/actuator/health

# Check Product Service health
curl http://localhost:8081/actuator/health

# Check User Service health
curl http://localhost:8083/actuator/health

# Check Order Service health
curl http://localhost:8082/actuator/health

# Check Inventory Service health
curl http://localhost:8084/actuator/health

# Expected response:
# {"status":"UP","components":{"diskSpace":{...},"db":{...}}}
```

### 4. View Metrics

```bash
# Get application metrics
curl http://localhost:8081/actuator/metrics

# Get specific metric (e.g., JVM memory)
curl http://localhost:8081/actuator/metrics/jvm.memory.used
```

---

## 🐛 Troubleshooting

### Issue 1: Services Not Registering with Eureka

**Symptom:** Services not appearing on Eureka dashboard

**Solution:**
```bash
# Check service logs for Eureka connection errors
# Make sure Eureka server is running on port 8761
curl http://localhost:8761/eureka/apps

# Verify application.yml has correct Eureka URL
# Check: eureka.client.service-url.defaultZone: http://localhost:8761/eureka/

# Restart the service after configuration change
# Ctrl+C to stop, then restart with: mvn spring-boot:run
```

### Issue 2: Database Connection Refused

**Symptom:** 
```
Connection refused: localhost:5432
org.postgresql.util.PSQLException: Connection refused
```

**Solution:**
```bash
# Check if PostgreSQL is running
# On Windows: Services → PostgreSQL should be running
# On Mac: brew services list | grep postgres
# On Linux: sudo systemctl status postgresql

# Start PostgreSQL if not running
# Mac: brew services start postgresql@15
# Linux: sudo systemctl start postgresql

# Verify databases exist
psql -U postgres -l | grep _db

# If databases don't exist, create them:
psql -U postgres -c "CREATE DATABASE product_db;"
psql -U postgres -c "CREATE DATABASE order_db;"
psql -U postgres -c "CREATE DATABASE user_db;"
psql -U postgres -c "CREATE DATABASE inventory_db;"

# Update application.yml with correct PostgreSQL password
# default username: postgres, default password: [your_password]
```

### Issue 3: RabbitMQ Connection Failed

**Symptom:**
```
Exception: Connection refused: localhost:5672
```

**Solution:**
```bash
# Check if RabbitMQ is running
# Windows: Services → RabbitMQ Service
# Mac: brew services list | grep rabbitmq
# Linux: sudo systemctl status rabbitmq-server

# Start RabbitMQ if not running
# Mac: brew services start rabbitmq
# Linux: sudo systemctl start rabbitmq-server

# Verify RabbitMQ management console
# URL: http://localhost:15672 (username: guest, password: guest)

# Check RabbitMQ logs for issues
# Mac: /usr/local/var/log/rabbitmq/rabbit@localhost.log
# Linux: /var/log/rabbitmq/rabbit@hostname.log
```

### Issue 4: Port Already in Use

**Symptom:**
```
Address already in use: bind failed
ERROR - Address already in use at port 8081
```

**Solution:**
```bash
# Find process using the port
# Windows: netstat -ano | findstr :8081
# Mac/Linux: lsof -i :8081

# Kill the process
# Mac/Linux: kill -9 <PID>
# Windows: taskkill /PID <PID> /F

# Or change the port in application.yml:
server:
  port: 8091  # Changed from 8081
```

### Issue 5: Build Failure - "Cannot resolve symbol"

**Symptom:**
```
[ERROR] ERROR in com/ecommerce/product/entity/Product.java
[ERROR] Cannot resolve symbol 'lombok'
```

**Solution:**
```bash
# Clean and rebuild
mvn clean install -U -DskipTests

# Ensure annotation processors are configured in IDE
# IntelliJ: Settings → Build → Compiler → Annotation Processors
# Enable: "Enable annotation processing"

# Eclipse: Project → Properties → Java Compiler → Annotation Processing
# Enable annotation processing
```

### Issue 6: JWT Token Validation Fails

**Symptom:**
```
error: Invalid JWT signature
```

**Solution:**
```yaml
# Ensure JWT secret is configured in application.yml:
jwt:
  secret: your_super_secret_jwt_key_must_be_at_least_256_characters_long_xxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxx
  expiration: 86400000

# Secret must be:
# - At least 256 characters long
# - Base64 encoded (Spring handles this automatically)
# - Same across all service instances
```

### Issue 7: Slow Build or OutOfMemory Error

**Symptom:**
```
OutOfMemoryError: Java heap space
```

**Solution:**
```bash
# Increase Maven memory
# Windows:
set MAVEN_OPTS=-Xmx1024m -Xms512m

# Mac/Linux:
export MAVEN_OPTS=-Xmx1024m -Xms512m

# Then rebuild:
mvn clean install -DskipTests
```

### Issue 8: Gateway Routes Not Working

**Symptom:**
```
404 Not Found when accessing http://localhost:8085/api/products/
```

**Solution:**
```bash
# Verify gateway is running on port 8085
# Verify services are registered in Eureka
curl http://localhost:8761/eureka/apps

# Check gateway configuration
# File: apigateway/src/main/resources/application.yml
# Ensure routes match service names exactly

# Check logs for routing errors:
# Look for "RouteLocator" or "GatewayFilter" messages
```

---

## 🤝 Contributing

1. **Fork the repository**
   ```bash
   git clone https://github.com/Sangharsh07/ecommerce-microservices.git
   ```

2. **Create a feature branch**
   ```bash
   git checkout -b feature/your-feature-name
   ```

3. **Commit changes**
   ```bash
   git commit -m "Add your detailed commit message"
   ```

4. **Push to branch**
   ```bash
   git push origin feature/your-feature-name
   ```

5. **Create Pull Request**
   - Add detailed description
   - Reference any related issues

---

## 📚 Additional Resources

### Official Documentation
- [Spring Boot Documentation](https://spring.io/projects/spring-boot)
- [Spring Cloud Documentation](https://spring.io/projects/spring-cloud)
- [Netflix Eureka](https://github.com/Netflix/eureka/wiki)
- [Spring Cloud Gateway](https://spring.io/projects/spring-cloud-gateway)
- [PostgreSQL Documentation](https://www.postgresql.org/docs/)
- [RabbitMQ Tutorials](https://www.rabbitmq.com/getstarted.html)

### Recommended Tutorials
- Microservices Architecture Patterns
- Spring Cloud Netflix Eureka
- Distributed Tracing with Spring Cloud Sleuth
- Circuit Breaker Pattern with Spring Cloud Resilience4j

### Tools & IDEs
- IntelliJ IDEA - [Download](https://www.jetbrains.com/idea/download/)
- Eclipse IDE - [Download](https://www.eclipse.org/downloads/)
- Postman API Client - [Download](https://www.postman.com/downloads/)

---

## 📝 License

This project is licensed under the MIT License - see the LICENSE file for details.

---

## 👨‍💻 Author

**Sangharsh07** - [GitHub Profile](https://github.com/Sangharsh07)

---

## ⭐ Support

If you find this project helpful, please consider giving it a star on GitHub!

For issues, questions, or suggestions, please open an issue on the repository.

---

**Last Updated:** August 2024  
**Version:** 1.0.0  
**Status:** Active Development
