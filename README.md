# Order Stream - Event-Driven Microservices Application

## Overview

Order Stream is a comprehensive event-driven microservices application built with Spring Boot and Apache Kafka. The system manages the complete lifecycle of orders from creation to delivery through an asynchronous, distributed architecture. The application consists of four main services: **orders.api** (REST API gateway), **orders.worker** (background order processing), **orders.audit** (event auditing), and **orders.common** (shared domain models and events). 

The system implements an event-driven architecture where order state changes are communicated via Kafka topics, enabling loose coupling between services and ensuring scalability and resilience. Orders progress through three states: CREATED → SHIPPED → DELIVERED, with each transition triggering corresponding events across the system.

## Technologies Used

### Core Technologies
- **Java 21** - Modern Java LTS version
- **Spring Boot 3.5.7** - Application framework
- **Apache Kafka** - Event streaming platform for asynchronous communication
- **MongoDB** - NoSQL database for storing orders, users, and audit records
- **Maven** - Dependency management and build tool

### Spring Framework Components
- **Spring Web** - REST API development
- **Spring Data MongoDB** - MongoDB integration
- **Spring Kafka** - Kafka integration and event streaming
- **Spring Security** - Authentication and authorization
- **Spring Actuator** - Application monitoring and health checks
- **Spring Validation** - Request validation

### Security & Authentication
- **JWT (JSON Web Tokens)** - Token-based authentication using JJWT library (version 0.11.5)

### Architecture Patterns
- Event-Driven Architecture
- Microservices Architecture
- CQRS (Command Query Responsibility Segregation)
- Event Sourcing for audit trails

## API Documentation

### Base URLs
- **orders.api**: `http://localhost:8081`
- **orders.worker**: Background service (no REST endpoints)
- **orders.audit**: Background service (no REST endpoints)

### Authentication
All endpoints (except registration and login) require JWT authentication. Include the JWT token in the Authorization header:
```
Authorization: Bearer <your-jwt-token>
```

---

### Users API

#### Register User
```http
POST /users/register
Content-Type: application/json

{
  "username": "string",
  "email": "string",
  "password": "string"
}

Response: User object
```

#### Login
```http
POST /users/login
Content-Type: application/json

{
  "email": "string",
  "password": "string"
}

Response: JWT token (string)
```

#### Get All Users
```http
GET /users
Authorization: Bearer <token>

Response: Array of User objects
```

#### Get Current User
```http
GET /users/current-user
Authorization: Bearer <token>

Response: User ID (string)
```

---

### Orders API

#### Create Order
```http
POST /orders
Authorization: Bearer <token>
Content-Type: application/json

{
  "items": [...],
  "total": integer
}

Response: Order object
```
**Note**: Publishes an `OrderCreatedEvent` to Kafka topic `orders.created`

#### Get Order by ID
```http
GET /orders/{orderId}
Authorization: Bearer <token>

Response: Order object
```

#### Get Current User's Orders
```http
GET /orders/user
Authorization: Bearer <token>

Response: Array of Order objects
```

#### Update Order Status
```http
PATCH /orders/{orderId}/status
Authorization: Bearer <token>
Content-Type: application/json

{
  "orderStatus": "CREATED" | "SHIPPED" | "DELIVERED"
}

Response: Message response
```

---

## Kafka Events

The application uses Apache Kafka for asynchronous event-driven communication between microservices. All events are serialized to JSON format.

### Kafka Topics

| Topic Name | Event Type | Producer | Consumers | Description |
|-----------|-----------|----------|-----------|-------------|
| `orders.created` | OrderCreatedEvent | orders.api | orders.worker, orders.audit | Published when a new order is created |
| `orders.shipped` | OrderShippedEvent | orders.worker | orders.audit | Published when an order is shipped after processing |
| `orders.delivered` | OrderDeliveredEvent | orders.worker | orders.audit | Published when an order is marked as delivered |

### Event Schemas

#### OrderCreatedEvent
```json
{
  "orderId": "string",
  "userId": "string",
  "amount": "integer",
  "createdAt": "ISO-8601 timestamp"
}
```
**Published by**: orders.api service when a new order is created  
**Consumed by**: orders.worker (processes order), orders.audit (logs audit record)

#### OrderShippedEvent
```json
{
  "orderId": "string",
  "userId": "string",
  "amount": "integer",
  "shippedAt": "ISO-8601 timestamp"
}
```
**Published by**: orders.worker service after simulated processing (1-5 seconds)  
**Consumed by**: orders.audit (logs audit record)

#### OrderDeliveredEvent
```json
{
  "orderId": "string",
  "userId": "string",
  "amount": "integer",
  "deliveredAt": "ISO-8601 timestamp"
}
```
**Published by**: orders.worker scheduler (automatically after 5 minutes in SHIPPED state)  
**Consumed by**: orders.audit (logs audit record)

### Kafka Consumer Groups
- `orders-worker-group` - Processes order creation events
- `audit-group` - Logs all order lifecycle events for audit trail

---

## Project Structure

```
order-stream/
├── pom.xml                          # Parent POM aggregator
├── README.md                        # This file
│
├── orders.common/                   # Shared library module
│   ├── pom.xml
│   └── src/main/java/com/yakir/orderstream/orders/common/
│       ├── Order.java              # Order domain model
│       ├── OrderStatus.java        # Order status enum
│       ├── Topics.java             # Kafka topic constants
│       └── events/
│           ├── OrderCreatedEvent.java
│           ├── OrderShippedEvent.java
│           └── OrderDeliveredEvent.java
│
├── orders.api/                      # REST API service
│   ├── pom.xml
│   └── src/main/java/com/yakir/orderstream/orders/api/
│       ├── Application.java        # Spring Boot main class
│       ├── controllers/
│       │   ├── OrdersController.java    # Order REST endpoints
│       │   └── UsersController.java     # User/Auth endpoints
│       ├── services/
│       │   ├── OrdersServiceImpl.java   # Order business logic
│       │   └── UsersService.java        # User/Auth logic
│       ├── repositories/
│       │   ├── OrdersRepository.java    # MongoDB orders repo
│       │   └── UsersRepository.java     # MongoDB users repo
│       ├── models/                      # DTOs and request/response models
│       ├── security/                    # JWT filters and config
│       └── resources/
│           └── application.properties   # Configuration
│
├── orders.worker/                   # Background processing service
│   ├── pom.xml
│   └── src/main/java/com/yakir/orderstream/orders/worker/
│       ├── Application.java        # Spring Boot main class
│       ├── OrdersListener.java     # Kafka consumer for order.created
│       ├── OrdersRepository.java   # MongoDB orders repo
│       └── SchedulerService.java   # Scheduled job for order delivery
│           # Runs every 1 minute, checks orders shipped >5 min ago
│           # Updates status to DELIVERED and publishes event
│
└── orders.audit/                    # Audit logging service
    ├── pom.xml
    └── src/main/java/com/yakir/orderstream/orders/audit/
        ├── Application.java        # Spring Boot main class
        ├── OrdersListener.java     # Kafka consumers for all events
        ├── AuditRecordsRepository.java  # MongoDB audit repo
        ├── AuditRecord.java        # Audit record model
        └── Action.java             # Audit action enum
```

### Service Responsibilities

#### orders.common
A shared library module containing domain models, event classes, and constants used across all services. This ensures consistency and reduces code duplication.

#### orders.api
- Exposes REST API for order and user management
- Handles JWT authentication and authorization
- Publishes `OrderCreatedEvent` to Kafka when orders are created
- Manages user registration and login

#### orders.worker
- **Consumer**: Listens to `orders.created` topic
  - Simulates order processing (1-5 seconds random delay)
  - Updates order status to SHIPPED
  - Publishes `OrderShippedEvent` to Kafka
  
- **Scheduler**: Runs every 1 minute (`@Scheduled(fixedRate = 60000)`)
  - Queries orders with status SHIPPED
  - Filters orders shipped more than 5 minutes ago
  - Updates status to DELIVERED
  - Publishes `OrderDeliveredEvent` to Kafka

#### orders.audit
- Consumes all order lifecycle events (created, shipped, delivered)
- Creates audit records in MongoDB for compliance and tracking
- Provides complete audit trail of all order state changes

---

## How to Run the Application

### Prerequisites
- **Java 21** or higher
- **Maven 3.6+**
- **Docker** (for running MongoDB and Kafka)

### 1. Start MongoDB

Run MongoDB using Docker:
```bash
docker run -d \
  --name mongodb \
  -p 27017:27017 \
  -e MONGO_INITDB_DATABASE=orderstream \
  mongo:latest
```

Verify MongoDB is running:
```bash
docker ps | grep mongodb
```

### 2. Start Apache Kafka

Run Kafka with Zookeeper using Docker Compose. Create a `docker-compose.yml` file:

```yaml
version: '3.8'
services:
  zookeeper:
    image: confluentinc/cp-zookeeper:latest
    environment:
      ZOOKEEPER_CLIENT_PORT: 2181
      ZOOKEEPER_TICK_TIME: 2000
    ports:
      - "2181:2181"

  kafka:
    image: confluentinc/cp-kafka:latest
    depends_on:
      - zookeeper
    ports:
      - "9092:9092"
    environment:
      KAFKA_BROKER_ID: 1
      KAFKA_ZOOKEEPER_CONNECT: zookeeper:2181
      KAFKA_ADVERTISED_LISTENERS: PLAINTEXT://localhost:9092
      KAFKA_OFFSETS_TOPIC_REPLICATION_FACTOR: 1
      KAFKA_AUTO_CREATE_TOPICS_ENABLE: "true"
```

Start Kafka:
```bash
docker-compose up -d
```

Verify Kafka is running:
```bash
docker-compose ps
```

### 3. Build the Project

Navigate to the project root directory and build all modules:
```bash
cd /Users/yakir/projects/java/spring/order-stream
mvn clean install
```

### 4. Run the Services

Open separate terminal windows for each service:

#### Terminal 1 - orders.api
```bash
cd orders.api
mvn spring-boot:run
```
The API will start on `http://localhost:8081`

#### Terminal 2 - orders.worker
```bash
cd orders.worker
mvn spring-boot:run
```
The worker will start and begin listening to Kafka topics

#### Terminal 3 - orders.audit
```bash
cd orders.audit
mvn spring-boot:run
```
The audit service will start and begin logging events

### 5. Verify the Application

Check health of services:
```bash
# orders.api
curl http://localhost:8081/actuator/health

# orders.worker (if configured with different port)
curl http://localhost:<worker-port>/actuator/health

# orders.audit (if configured with different port)
curl http://localhost:<audit-port>/actuator/health
```

### 6. Test the Application

1. **Register a user**:
```bash
curl -X POST http://localhost:8081/users/register \
  -H "Content-Type: application/json" \
  -d '{
    "username": "testuser",
    "email": "test@example.com",
    "password": "password123"
  }'
```

2. **Login to get JWT token**:
```bash
curl -X POST http://localhost:8081/users/login \
  -H "Content-Type: application/json" \
  -d '{
    "email": "test@example.com",
    "password": "password123"
  }'
```

3. **Create an order** (use the JWT token from login):
```bash
curl -X POST http://localhost:8081/orders \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer <your-jwt-token>" \
  -d '{
    "items": ["item1", "item2"],
    "total": 1500
  }'
```

4. **Observe the workflow**:
   - Check logs in orders.worker - should process the order within 1-5 seconds
   - Check logs in orders.audit - should log ORDER_CREATED and ORDER_SHIPPED events
   - Wait 6+ minutes and check again - scheduler should mark order as DELIVERED
   - orders.audit should log ORDER_DELIVERED event

### Configuration

Each service has its own `application.properties` file that can be customized:

#### orders.api/src/main/resources/application.properties
```properties
server.port=8081
spring.data.mongodb.uri=mongodb://localhost:27017/orderstream
spring.kafka.bootstrap-servers=localhost:9092
jwt.secret=your-secret-key-should-be-at-least-256-bits-long
jwt.expiration=86400000
```

#### orders.worker/src/main/resources/application.properties
```properties
spring.data.mongodb.uri=mongodb://localhost:27017/orderstream
spring.kafka.bootstrap-servers=localhost:9092
spring.kafka.consumer.group-id=orders-worker-group
```

#### orders.audit/src/main/resources/application.properties
```properties
spring.data.mongodb.uri=mongodb://localhost:27017/orderstream
spring.kafka.bootstrap-servers=localhost:9092
spring.kafka.consumer.group-id=audit-group
```

---

## Development Notes

- The scheduler in `orders.worker` checks for shipped orders every 1 minute (configurable via `WAIT_TIME` constant)
- Orders automatically transition to DELIVERED status after 5 minutes in SHIPPED state
- All Kafka events use JSON serialization
- JWT tokens expire after 24 hours (configurable)
- MongoDB collections are automatically created by Spring Data

---

## License

This project is available for educational and personal use.

