# Project Overview

`ssc` is a Java-based REST API project built with Spring Boot 3.5.11 and Java 17. The project uses Spring Data JPA for data persistence with a PostgreSQL database and Spring Security for authentication and authorization.

## Main Technologies
- **Framework:** [Spring Boot 3.5.11](https://spring.io/projects/spring-boot)
- **Language:** [Java 17](https://www.oracle.com/java/technologies/javase/jdk17-archive-downloads.html)
- **Persistence:** [Spring Data JPA](https://spring.io/projects/spring-data-jpa)
- **Database:** [PostgreSQL 16](https://www.postgresql.org/)
- **Security:** [Spring Security](https://spring.io/projects/spring-security)
- **JWT:** [jjwt-api 0.12.6](https://github.com/jwtk/jjwt)
- **Utilities:** [Lombok](https://projectlombok.org/)
- **Infrastructure:** [Docker Compose](https://docs.docker.com/compose/)

## Architecture
- **Controllers:** Handle HTTP requests (located in `ro.raresc4.ssc.controller`).
- **Services:** Implement business logic (located in `ro.raresc4.ssc.service`).
- **Models:** JPA entities for database mapping (located in `ro.raresc4.ssc.model`).
- **DTOs:** Data Transfer Objects for API responses and requests (located in `ro.raresc4.ssc.dto`).
- **Mappers:** Manual Spring `@Component` mappers for converting between Entities and DTOs (located in `ro.raresc4.ssc.mapper`).
- **Exceptions:** Custom exceptions and a global `@RestControllerAdvice` for error handling (located in `ro.raresc4.ssc.exception` and `ro.raresc4.ssc.controller.advice`).

## Building and Running

### Prerequisites
- Java 17+
- Docker & Docker Compose

### Commands
- **Build the project:**
  ```bash
  ./mvnw clean install
  ```
- **Run the application:**
  ```bash
  ./mvnw spring-boot:run
  ```
- **Run tests:**
  ```bash
  ./mvnw test
  ```
- **Start the database (PostgreSQL):**
  ```bash
  docker compose up -d
  ```

## Development Conventions
- **Lombok:** Use Lombok annotations for boilerplate reduction (e.g., `@Builder`, `@Getter`, `@Setter`, `@NoArgsConstructor`, `@AllArgsConstructor`).
- **Mapping:** Prefer manual Spring `@Component` mappers over libraries like MapStruct for simplicity and control.
- **Exceptions:** Use custom runtime exceptions (e.g., `NotFoundException`, `ConflictException`) and handle them in `ControllerAdvice`.
- **Naming:** Follow standard Java and Spring Boot naming conventions (camelCase for variables, PascalCase for classes).
- **Database:** Hibernate's `ddl-auto: update` is currently used for schema management.
