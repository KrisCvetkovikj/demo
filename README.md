# Demo Load Testing Project

This project demonstrates load testing of a Spring Boot application using Gatling. It includes a sample REST API and a Gatling simulation for performance testing.

## Prerequisites

- Java 17+
- Maven 3.8+
- Docker & Docker Compose

## Getting Started

Follow these steps to run the application and execute the load tests:

### 1. Start Dependencies

Start required services (e.g., database) using Docker Compose:

```bash
docker compose up -d
```

### 2. Run the Spring Boot Application

Start the application using Maven:

```bash
mvn spring-boot:run
```

### 3. Execute Gatling Load Tests

Run the Gatling simulation:

```bash
mvn gatling:test
```

## Project Structure

- `src/main/java` - Spring Boot application source code
- `src/test/java` - Gatling load test simulations

## License

This project is licensed under the MIT License.

