<a name="top"></a>
# 🛍️ Enterprise E-Commerce Backend

<div align="center">

![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.4.0-6DB33F?style=for-the-badge&logo=spring-boot)
![Java](https://img.shields.io/badge/Java-21-ED8B00?style=for-the-badge&logo=openjdk)
![JWT](https://img.shields.io/badge/JWT-Stateless%20Auth-000000?style=for-the-badge&logo=jsonwebtokens)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-16-316192?style=for-the-badge&logo=postgresql&logoColor=white)
![License](https://img.shields.io/badge/License-MIT-blue?style=for-the-badge)

A production-ready, enterprise-grade RESTful API for e-commerce operations.  
Built with modern Java technologies, Spring Security, and JWT stateless authentication.

[Features](#-features) • [Architecture](#%EF%B8%8F-architecture) • [Quick Start](#-quick-start) • [API Reference](#-api-reference) • [Documentation](#-documentation)

> **Frontend Repository**: [GuruMohith24/ecommerce-frontend](https://github.com/GuruMohith24/ecommerce-frontend) (React 19, Vite, Responsive Dark-Mode Storefront)

</div>

---

## ✨ Features

<table>
<tr>
<td width="50%">

### 📦 Product Management
- Paginated product listings
- Search by name (case-insensitive)
- Filter by price range
- Full CRUD operations

</td>
<td width="50%">

### 👤 User Management
- Secure user registration
- BCrypt password hashing
- Email validation
- Profile management

</td>
</tr>
<tr>
<td width="50%">

### 🛒 Order Processing
- Atomic transaction handling (`@Transactional`)
- Automatic total calculation
- Order history by user
- Price snapshot at purchase time

</td>
<td width="50%">

### 🛡️ Security & Authentication
- Stateless JWT (JSON Web Token) authentication
- Spring Security 6 integration with custom filter chain
- Role-based authorization & protected endpoints
- Global exception handling & Bean Validation

</td>
</tr>
</table>

---

## 🏗️ Architecture

This project follows a **Layered Architecture** pattern, ensuring separation of concerns, testability, and maintainability.

```
┌─────────────────────────────────────────────────────────────────┐
│                         CLIENT                                   │
│                  (Postman / Browser / Mobile App)                │
└─────────────────────────────┬───────────────────────────────────┘
                              │ HTTP/JSON
                              ▼
┌─────────────────────────────────────────────────────────────────┐
│                     CONTROLLER LAYER                             │
│  ┌──────────────┐ ┌──────────────┐ ┌──────────────┐ ┌─────────┐│
│  │AuthController│ │ProductCtrl   │ │OrderCtrl     │ │UserCtrl ││
│  └──────────────┘ └──────────────┘ └──────────────┘ └─────────┘│
│    • JWT Auth Filter (JwtAuthenticationFilter) • DTO Validation │
└─────────────────────────────┬───────────────────────────────────┘
                              │
                              ▼
┌─────────────────────────────────────────────────────────────────┐
│                      SERVICE LAYER                               │
│  ┌─────────────────┐ ┌─────────────────┐ ┌─────────────────┐    │
│  │ ProductService  │ │  OrderService   │ │   UserService   │    │
│  └─────────────────┘ └─────────────────┘ └─────────────────┘    │
│      • Business logic  • Transaction management  • Orchestration│
└─────────────────────────────┬───────────────────────────────────┘
                              │
                              ▼
┌─────────────────────────────────────────────────────────────────┐
│                    REPOSITORY LAYER                              │
│  ┌─────────────────┐ ┌─────────────────┐ ┌─────────────────┐    │
│  │ProductRepository│ │ OrderRepository │ │ UserRepository  │    │
│  └─────────────────┘ └─────────────────┘ └─────────────────┘    │
│              • Spring Data JPA  • Custom queries                 │
└─────────────────────────────┬───────────────────────────────────┘
                              │
                              ▼
┌─────────────────────────────────────────────────────────────────┐
│                    DATABASE (PostgreSQL)                         │
│     ┌──────┐    ┌──────────┐    ┌────────┐    ┌─────────────┐   │
│     │users │    │ products │    │ orders │    │ order_items │   │
│     └──────┘    └──────────┘    └────────┘    └─────────────┘   │
└─────────────────────────────────────────────────────────────────┘
```

### Entity Relationship Diagram

```
┌───────────────┐           ┌───────────────┐
│     User      │           │    Product    │
├───────────────┤           ├───────────────┤
│ id (PK)       │           │ id (PK)       │
│ name          │           │ name          │
│ email         │           │ description   │
│ password      │           │ price         │
│ created_at    │           │ image_url     │
└───────┬───────┘           └───────┬───────┘
        │                           │
        │ 1                         │ 1
        │                           │
        ▼ N                         ▼ N
┌───────────────┐           ┌───────────────┐
│     Order     │ 1 ────▶ N │   OrderItem   │
├───────────────┤           ├───────────────┤
│ id (PK)       │           │ id (PK)       │
│ user_id (FK)  │           │ order_id (FK) │
│ order_date    │           │ product_id(FK)│
│ total_amount  │           │ quantity      │
│ status        │           │ price         │
└───────────────┘           └───────────────┘
```

---

## 🛠️ Technology Stack

| Layer | Technology | Purpose |
|-------|------------|---------|
| **Runtime** | Java 21 (LTS) | Modern language features, virtual threads ready |
| **Framework** | Spring Boot 3.4.0 | Application framework with auto-configuration |
| **Database** | PostgreSQL | Enterprise-grade relational database |
| **ORM** | Spring Data JPA | Simplified data access with Hibernate |
| **Security** | Spring Security 6 | Stateless filter chain, CORS, & BCrypt hashing |
| **Authentication** | JJWT 0.12.6 | HS256 JWT generation, parsing & validation |
| **Validation** | Jakarta Bean Validation | Input validation with annotations |
| **Monitoring** | Spring Boot Actuator | Health check & application metrics |
| **Documentation** | SpringDoc OpenAPI | Auto-generated Swagger UI |
| **Testing** | JUnit 5 + Mockito | Unit and integration testing |
| **CI/CD** | GitHub Actions | Automated Maven build & PostgreSQL 15 testing |
| **Build** | Maven | Dependency management and build automation |

---

## 🚀 Quick Start

### Prerequisites

- Java 21+
- PostgreSQL 14+
- Maven 3.6+ (or use included Maven wrapper)

### Installation

```bash
# 1. Clone the repository
git clone https://github.com/GuruMohith24/e-commerce-backend.git
cd e-commerce-backend

# 2. Create PostgreSQL database
psql -U postgres -c "CREATE DATABASE ecommerce_db;"

# 3. Configure database & JWT settings (if needed)
# Edit src/main/resources/application.properties (datasource URL, credentials, jwt.secret, jwt.expiration)

# 4. Run the application
./mvnw spring-boot:run
```

### Verify Installation

```bash
# Health check
curl http://localhost:8080/actuator/health

# Open Swagger UI
open http://localhost:8080/swagger-ui.html
```

---

## 📖 API Reference

### 🔐 Authentication

| Method | Endpoint | Description | Access |
|--------|----------|-------------|--------|
| `POST` | `/api/auth/register` | Register a new user account | Public |
| `POST` | `/api/auth/login` | Authenticate & obtain JWT Bearer Token | Public |

> **Note**: For all protected endpoints (e.g. `/api/orders`), include the header:  
> `Authorization: Bearer <your_jwt_token>`

### Products

| Method | Endpoint | Description | Access |
|--------|----------|-------------|--------|
| `GET` | `/api/products` | Get all products (paginated) | Public |
| `GET` | `/api/products/{id}` | Get product by ID | Public |
| `POST` | `/api/products` | Create new product | Public |
| `PUT` | `/api/products/{id}` | Update product | Public |
| `DELETE` | `/api/products/{id}` | Delete product | Public |
| `GET` | `/api/products/search?keyword=` | Search products by name | Public |
| `GET` | `/api/products/filter?minPrice=&maxPrice=` | Filter by price range | Public |

### Users

| Method | Endpoint | Description | Access |
|--------|----------|-------------|--------|
| `GET` | `/api/users` | Get all users | Protected (JWT) |
| `GET` | `/api/users/{id}` | Get user by ID | Protected (JWT) |
| `POST` | `/api/users` | Create new user | Protected (JWT) |
| `PUT` | `/api/users/{id}` | Update user | Protected (JWT) |
| `DELETE` | `/api/users/{id}` | Delete user | Protected (JWT) |

### Orders

| Method | Endpoint | Description | Access |
|--------|----------|-------------|--------|
| `GET` | `/api/orders` | Get all orders | Protected (JWT) |
| `GET` | `/api/orders/user/{userId}` | Get orders by user ID | Protected (JWT) |
| `POST` | `/api/orders` | Create new order | Protected (JWT) |

### Example Requests

```bash
# 1. Register a new user
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "name": "John Doe",
    "email": "john@example.com",
    "password": "password123"
  }'

# 2. Login to obtain a JWT Bearer token
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "email": "john@example.com",
    "password": "password123"
  }'

# 3. Create a new order using the JWT token
curl -X POST http://localhost:8080/api/orders \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer <your_jwt_token>" \
  -d '{
    "userId": 1,
    "items": [
      { "productId": 1, "quantity": 2 }
    ]
  }'
```

---

## 📚 Documentation

| Resource | URL |
|----------|-----|
| **Swagger UI** | [http://localhost:8080/swagger-ui.html](http://localhost:8080/swagger-ui.html) |
| **OpenAPI Spec** | [http://localhost:8080/v3/api-docs](http://localhost:8080/v3/api-docs) |
| **Actuator Health** | [http://localhost:8080/actuator/health](http://localhost:8080/actuator/health) |

---

## 📁 Project Structure

```
src/main/java/com/example/e_commerce/
├── ECommerceApplication.java           # Application entry point
├── config/
│   └── SecurityConfig.java             # Stateless JWT security & CORS config
├── controller/
│   ├── AuthController.java             # Login & registration endpoints
│   ├── ProductController.java          # Product REST endpoints
│   ├── OrderController.java            # Order REST endpoints
│   └── UserController.java             # User REST endpoints
├── security/
│   ├── CustomUserDetails.java          # UserDetails wrapper for User entity
│   ├── CustomUserDetailsService.java   # Loads user by email from database
│   └── JwtAuthenticationFilter.java    # Validates Bearer JWT on each request
├── util/
│   └── JwtUtil.java                    # JWT token generation & verification
├── service/
│   ├── ProductService.java             # Product business logic
│   ├── OrderService.java               # Order business logic
│   └── UserService.java                # User business logic & BCrypt encoding
├── repository/
│   ├── ProductRepository.java          # Product data access
│   ├── OrderRepository.java            # Order data access
│   └── UserRepository.java             # User data access (incl. findByEmail)
├── model/
│   ├── Product.java                    # Product entity
│   ├── User.java                       # User entity
│   ├── Order.java                      # Order entity
│   └── OrderItem.java                  # OrderItem entity
├── dto/
│   ├── AuthRequest.java                # Login request DTO
│   ├── AuthResponse.java               # Login response DTO (token, email, message)
│   ├── ProductRequest.java             # Product input DTO
│   ├── ProductResponse.java            # Product output DTO
│   ├── OrderRequest.java               # Order input DTO
│   ├── OrderResponse.java              # Order output DTO
│   ├── UserRequest.java                # User input DTO
│   └── UserResponse.java               # User output DTO
└── exception/
    ├── ResourceNotFoundException.java  # Custom 404 exception
    └── GlobalExceptionHandler.java     # Centralized error & validation handling
```

---

## 🧪 Testing & CI/CD

Unit tests cover the service layer (`ProductServiceTest`, `OrderServiceTest`, `UserServiceTest`) and application context (`ECommerceApplicationTests`). A GitHub Actions workflow (`.github/workflows/maven.yml`) runs `mvn -B package` with JDK 21 and a PostgreSQL 15 service on every push and pull request to `main`.

```bash
# Run all tests
./mvnw test

# Run with coverage report
./mvnw test jacoco:report
```

---

## 📄 License

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.

---

<div align="center">

**[⬆ Back to Top](#top)**

</div>
