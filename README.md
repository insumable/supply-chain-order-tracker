# Supply Chain Order Tracking System

A backend system that tracks orders through states: PLACED → PACKED → SHIPPED → DELIVERED (and CANCELLED). Every state change is published as a Kafka event and persisted in PostgreSQL. A lightweight Thymeleaf dashboard shows order status with auto-refresh.

## Tech Stack

- Java 17
- Spring Boot 3.x
- Apache Kafka (for event streaming)
- PostgreSQL (for persistence)
- Spring Data JPA + Hibernate
- Thymeleaf (minimal dashboard)
- Maven
- Lombok
- MapStruct (for DTO mapping)

## Project Structure

Follows standard layered architecture:
```
com.supplychain
  ├── controller      (REST + Thymeleaf controllers)
  ├── service         (business logic)
  ├── repository      (JPA repositories)
  ├── entity          (JPA entities)
  ├── dto             (request/response DTOs)
  ├── kafka           (producer + consumer)
  ├── exception       (custom exceptions + global handler)
  └── config          (Kafka config)
```

## Getting Started

### Prerequisites

- Docker and Docker Compose
- Java 17
- Maven 3.8+

### Running Locally with Docker

1. Clone the repository
2. Copy the example environment file:
   ```bash
   cp .env.example .env
   ```
   Edit the `.env` file if needed (default values are set for local development).

3. Start the services using Docker Compose:
   ```bash
   docker-compose up
   ```
   This will start:
   - PostgreSQL database on port 5432
   - Zookeeper on port 2181
   - Kafka on port 9092

4. Build and run the application:
   ```bash
   mvn spring-boot:run
   ```

5. Access the application:
   - REST API: http://localhost:8080/api/orders
   - Thymeleaf Dashboard: http://localhost:8080/

## API Endpoints

### Orders

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/orders` | Create new order (triggers PLACED event) |
| GET | `/api/orders` | List all orders (with pagination: page, size params) |
| GET | `/api/orders/{id}` | Get order by ID |
| PATCH | `/api/orders/{id}/status` | Update status (body: { "status": "PACKED", "reason": "optional" }) |
| DELETE | `/api/orders/{id}/cancel` | Cancel order (only if not DELIVERED) |

### Status History

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/orders/{id}/history` | Get full status event history for an order |

## Kafka Topics

- `order.placed` — fired when order is created
- `order.status.updated` — fired on every status transition
- `order.cancelled` — fired when order is cancelled

Each Kafka message is JSON.

## Architecture Diagram (ASCII)

```
+----------------+     +----------------+     +----------------+
|                |     |                |     |                |
|  Order Service |---->|  Kafka         |<----|  Kafka Consumer|
|                |     |  (Topics:      |     |                |
|                |     |   order.placed,|     |                |
|                |     |   order.status.|     |                |
|                |     |   updated,     |     |                |
|                |     |   order.cancelled)|    |
+----------------+     +----------------+     +----------------+
        ^                           ^
        |                           |
        |                           v
+----------------+     +----------------+     +----------------+
|                |     |                |     |                |
|  PostgreSQL    |<----|  OrderStatusEvent Table |<----|  Kafka Consumer |
|  (Orders,      |     |                |     |  (Persists events)|
|   OrderItems)  |     +----------------+     +----------------+
+----------------+             
```

## Configuration

The application uses environment variables for configuration:

| Variable | Description | Default |
|----------|-------------|---------|
| `DB_URL` | PostgreSQL JDBC URL | `jdbc:postgresql://localhost:5432/supply_chain` |
| `DB_USERNAME` | PostgreSQL username | `postgres` |
| `DB_PASSWORD` | PostgreSQL password | `postgres` |
| `KAFKA_BOOTSTRAP_SERVERS` | Kafka bootstrap servers | `localhost:9092` |

See `.env.example` for details.

## Building the Project

```bash
mvn clean package
```

## Running Tests

*Note: This project does not include tests as per the requirements.*

## License

This project is licensed under the MIT License.