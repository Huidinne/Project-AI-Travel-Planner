# AITravelPlanner Backend

An AI-powered travel planning backend platform built with Spring Boot.

---

## 1. Technology Stack

*   **Java**: Version 21 (LTS)
*   **Framework**: Spring Boot 3.5.x
*   **Build Tool**: Gradle (Wrapper included)
*   **Security**: Spring Security 6 & JSON Web Token (JJWT)
*   **Persistence**: Spring Data JPA & Hibernate
*   **Database**: MySQL 8.0+
*   **Object Mapping**: MapStruct 1.6.x
*   **Documentation**: Springdoc OpenAPI (Swagger UI)
*   **Boilerplate reduction**: Lombok
*   **Testing**: JUnit 5, Mockito, and Spring Security Test

---

## 2. Requirements

*   Java Development Kit (JDK) 21 or higher.
*   MySQL Server 8.0 or higher.
*   Gradle 8.0+ (Optional; the gradle wrapper `./gradlew` is bundled with the project).

---

## 3. Project Structure

The codebase adheres to a standard **Spring Boot Layered Architecture**:

```text
org.example.aitravelplanner_v01
├── config                          # Configuration classes (Security, OpenAPI, CORS)
├── controller                      # Presentation Layer (REST API Controllers)
├── dto                             # Data Transfer Objects
│   ├── request                     # Immutable input request payloads (Java records)
│   └── response                    # Immutable output response payloads (Java records)
├── entity                          # Database persistence entities
├── repository                      # Data Access Layer (Spring Data repositories)
├── service                         # Service interfaces defining business use cases
│   └── impl                        # Service implementations
├── mapper                          # MapStruct object mapping boundaries
├── security                        # Custom Authentication & JWT validation filters
├── exception                       # Global Exception Handler and custom exception classes
└── common                          # Shared utilities
    ├── response                    # Unified API response templates
    ├── constant                    # Constants definitions
    ├── enums                       # Enumerations
    └── util                        # Helper classes
```

---

## 4. Coding Conventions

*   **Dependency Injection**: **Constructor Injection Only**. Never use field-level `@Autowired`. Mark dependencies as `final`.
*   **Data Immutability**: All DTO transfer objects are defined as Java `record` classes.
*   **Documentation**: Public classes and configuration beans require descriptive JavaDoc blocks.
*   **REST Responses**: All controllers return a standardized wrapper payload `ApiResponse<T>`.
*   **Naming Conventions**:
    *   Controllers: `<Entity>Controller`
    *   Services: `<Entity>Service` (interface) and `<Entity>ServiceImpl` (implementation)
    *   Repositories: `<Entity>Repository` (interface extending JpaRepository)
    *   DTOs: `<Action><Entity>Request` / `<Entity>Response`
    *   Database Tables: Named in plural `snake_case` (e.g. `users`, `trips`).

---

## 5. Database Configuration

Create a local MySQL database instance matching configuration mappings:

```sql
CREATE DATABASE aitravelplanner;
```

Update credentials inside `src/main/resources/application.properties` or configure environment variables:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/aitravelplanner?createDatabaseIfNotExist=true
spring.datasource.username=root
spring.datasource.password=12345678
```

---

## 6. Run Project

### Build and Compile
```bash
./gradlew build -x test
```

### Run Application
```bash
./gradlew bootRun
```

### Run Tests
```bash
./gradlew test
```

---

## 7. Swagger Documentation

API endpoints description and interactive schemas are exposed via Swagger UI:

*   **URL**: `http://localhost:8080/swagger-ui/index.html`
*   **Security Auth**: Uses JWT Bearer tokens authorization. Click the **Authorize** lock button in Swagger UI and input your Bearer token value `Bearer <token>` to authenticate requests.
