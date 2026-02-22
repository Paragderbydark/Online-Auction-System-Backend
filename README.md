# Auction Bidding Microservices

![Auction Bidding Banner](https://user-images.githubusercontent.com/7858333/122356994-3e2b3d80-cfb1-11eb-9c4f-1b2b0d7b8b7a.png)

This project implements a microservices-based auction and bidding system. It is built using Spring Boot and utilizes several cloud-native patterns to create a resilient, scalable, and maintainable application.

## Architecture

The architecture is designed around a set of independent microservices that communicate with each other. A service discovery server (Eureka) allows services to find each other dynamically, and an API gateway provides a unified interface for clients.

### Architectural Diagram
```
+-----------------+      +-------------------+      +---------------------+
|  Client         |----->|   API Gateway     |----->|   Eureka Discovery  |
+-----------------+      +-------------------+      +---------------------+
                           |      |      |      |
                           |      |      |      |
         +-----------------+      |      |      +-----------------+
         |                        |      |                        |
         v                        v      v                        v
+-----------------+      +-----------------+      +-----------------+      +-----------------+
|  User Service   |      | Product Service |      | Bidding Service |      | Payment Service |
+-----------------+      +-----------------+      +-----------------+      +-----------------+
                                     |
                                     v
                             +-----------------+
                             |  Review Service |
                             +-----------------+
```

### Core Components

*   **API Gateway (`api-gateway`):** This service is the single entry point for all client requests. It uses Spring Cloud Gateway to route requests to the appropriate microservices. It is also responsible for cross-cutting concerns such as authentication, rate limiting, and logging.
    *   **Port:** `8089`
    *   **Key Configurations:**
        *   Routes are defined in `application.properties` to forward requests to downstream services based on path predicates.
        *   A custom `AuthenticationFilter` is applied to secure endpoints.
        *   Path rewriting is used to correctly map the gateway paths to the service paths.
        *   JWT-based authentication is configured with a secret and expiration time.

*   **Eureka Service Discovery (`Eureka`):** This is a service registry where all microservices register themselves upon startup. This allows services to discover and communicate with each other without hardcoding hostnames and ports, enabling dynamic scaling and resilience.
    *   **Port:** `8760`
    *   **Key Configurations:**
        *   `register-with-eureka` and `fetch-registry` are set to `false` because this is the server, not a client.
        *   The Eureka dashboard is available at `http://localhost:8760`.

## Services

The following table provides a detailed overview of the microservices in this project. Each service is a Spring Boot application that registers with the Eureka server.

| Service | Description | Responsibilities |
| --- | --- | --- |
| `user-service` | Manages all aspects of user accounts. | - User registration and login<br>- Profile management<br>- Authentication and authorization |
| `product-service` | Handles product catalog and information. | - Creating and managing product listings<br>- Product search and categorization<br>- Viewing product details |
| `bidding-service` | Manages the auction and bidding process. | - Placing bids on products<br>- Real-time bid updates<br>- Determining auction winners |
| `payment-service` | Processes payments for completed auctions. | - Handling payment transactions<br>- Integration with payment gateways<br>- Managing payment history |
| `review-service` | Allows users to provide feedback on products. | - Submitting reviews and ratings<br>- Viewing product reviews<br>- Calculating average ratings |

## How to Run

To run this project, you will need to have the following installed:
*   **Java 21**
*   **Maven 3.x**
*   **MySQL** (or another relational database)

### 1. Database Setup
**Important:** The current configuration in the `application.properties` of each service points to a single shared database named `onepiece`. This is an anti-pattern in a microservices architecture and is intended for initial setup convenience only. For a production-ready environment, it is crucial to follow the **database-per-service** pattern, where each microservice has its own dedicated database. This ensures loose coupling, independent scaling, and data isolation.

**Recommended Database Configuration:**

Before running the services, create a separate database for each service that requires one. Here is a recommended naming convention and the updated properties for each service:

*   **user-service:** `user_db`
*   **product-service:** `product_db`
*   **bidding-service:** `bidding_db`
*   **payment-service:** `payment_db`
*   **review-service:** `review_db`

Update the `application.properties` file for each service accordingly.

**Example for `user-service` (`user_db`):**
```properties
spring.datasource.url=jdbc:mysql://localhost:3306/user_db?createDatabaseIfNotExist=true
spring.datasource.username=your-username
spring.datasource.password=your-password
spring.jpa.hibernate.ddl-auto=update
```

**Example for `product-service` (`product_db`):**
```properties
spring.datasource.url=jdbc:mysql://localhost:3306/product_db?createDatabaseIfNotExist=true
spring.datasource.username=your-username
spring.datasource.password=your-password
spring.jpa.hibernate.ddl-auto=update
```
*(Apply similar changes for `bidding-service`, `payment-service`, and `review-service`)*

### 2. Environment Variables
Some services, like `user-service` and `product-service`, rely on environment variables for sensitive data like JWT secrets. Make sure to set these variables in your environment before running the application.

**Example:**
```bash
export JWT_AUTH_KEY="gsqFgOqhOTREiwdzIY1ck2ABHDhdFddMrgFGV3UOd+o="
```

### 3. Build all projects
Navigate to the root `MicroServices` directory and run the following Maven command to build all the services:

```bash
mvn clean install
```

### 4. Run the services
You need to start each service individually. It is recommended to start them in the following order to ensure proper service registration:

1.  **Eureka Server:**
    ```bash
    cd Eureka
    mvn spring-boot:run
    ```
    Once started, you can view the Eureka dashboard at `http://localhost:8761`.

2.  **API Gateway:**
    ```bash
    cd api-gateway
    mvn spring-boot:run
    ```

3.  **Other Services (in any order):**
    Start each of the following services in a new terminal:
    ```bash
    cd Services/user-service
    mvn spring-boot:run
    ```
    ```bash
    cd Services/product-service
    mvn spring-boot:run
    ```
    ```bash
    cd Services/bidding-service
    mvn spring-boot:run
    ```
    ```bash
    cd Services/payment-service
    mvn spring-boot:run
    ```
    ```bash
    cd Services/review-service
    mvn spring-boot:run
    ```

## API Documentation

Each microservice should expose its API documentation using Swagger/OpenAPI. Once the services are running, you can typically access the API documentation at `http://localhost:<port>/swagger-ui.html`.

The API Gateway consolidates these APIs, and you can explore the available endpoints through the gateway's Swagger UI.

## Technologies Used

*   **Spring Boot:** For creating stand-alone, production-grade Spring based Applications.
*   **Spring Cloud:** For building distributed systems (API Gateway, Service Discovery).
*   **Spring Data JPA:** For data persistence with Hibernate.
*   **Spring Security:** For authentication and authorization.
*   **Maven:** For project build and dependency management.
*   **MySQL:** As the relational database for the services.
*   **Lombok:** To reduce boilerplate code for model classes.
*   **Java 21:** The underlying programming language.

## Developer Guide & Best Practices

This section provides guidance for developers working on this project, highlighting important architectural considerations and potential edge cases.

### Database Management
As mentioned in the setup instructions, **always use a separate database for each microservice**. A shared database introduces tight coupling, making it difficult to update, scale, or maintain services independently. Using `spring.jpa.hibernate.ddl-auto=update` is convenient for development but should be used with caution in production. For production environments, it is recommended to use a database migration tool like Flyway or Liquibase to manage schema changes.

### Security & API Keys
The `user-service` and `product-service` use a JWT secret key for securing endpoints. This key is loaded from an environment variable (`JWT_AUTH_KEY`). **Do not hardcode secrets in your `application.properties` files.** Always use environment variables or a configuration server (like Spring Cloud Config) to manage sensitive information.

### Inter-Service Communication
This project uses Eureka for service discovery, allowing services to communicate with each other without hardcoded URLs. When adding new service-to-service communication:
*   Use a `RestTemplate` or `WebClient` bean managed by Spring.
*   Use the service name (e.g., `http://user-service/api/...`) in the URL, and let Eureka and the load balancer resolve the actual host and port.
*   Consider implementing patterns like Circuit Breakers (e.g., with Resilience4j) for resilient inter-service calls, as seen in the `product-service`.

### Edge Cases & Considerations
*   **Service Failure:** If a critical service like `user-service` is down, other services that depend on it for authentication may fail. Implement proper fallback mechanisms and circuit breakers to handle such scenarios gracefully.
*   **Data Consistency:** In a distributed system, maintaining data consistency across services can be challenging. For operations that span multiple services (e.g., a user placing a bid on a product), consider using patterns like the Saga pattern to ensure data integrity.
*   **Logging:** The project is configured to write logs to local files (e.g., `logs/onepiece.log`). In a production environment, it is essential to aggregate logs from all services into a centralized logging platform (e.g., ELK stack, Splunk, or Grafana Loki) for effective monitoring and debugging.

## Contributing

Contributions are welcome! If you would like to contribute to this project, please follow these steps:

1.  Fork the repository.
2.  Create a new branch (`git checkout -b feature/your-feature`).
3.  Make your changes.
4.  Commit your changes (`git commit -m 'Add some feature'`).
5.  Push to the branch (`git push origin feature/your-feature`).
6.  Open a pull request.

## License

This project is licensed under the MIT License - see the [LICENSE.md](LICENSE.md) file for details.
