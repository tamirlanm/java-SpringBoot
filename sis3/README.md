# SIS 3 — Bank Account Service

A Spring Boot application demonstrating documented REST APIs, resilient outbound communication, aspect-oriented logging, bounded caching, and event-driven communication using Apache Kafka.

## Technologies

- Java 21
- Spring Boot
- Spring Data JPA
- PostgreSQL
- Flyway
- Apache Kafka
- Spring AOP
- Caffeine Cache
- Resilience4j
- OpenAPI / Swagger
- Docker Compose
- Maven

## Features

- Bank account creation and retrieval.
- OpenAPI documentation for all application endpoints, including error responses.
- Request validation and centralized exception handling.
- Outbound REST client with connection and read timeouts.
- Retry, circuit breaker and fallback mechanisms.
- Aspect-oriented execution time logging.
- Bounded Caffeine cache with a maximum size of 100 entries and a five-minute expiration.
- Kafka domain event producer and consumer.
- Idempotent event processing using PostgreSQL.
- Dead-letter topic for failed messages.

## Architecture

The application uses a layered architecture consisting of controllers, services, repositories, DTOs, external clients, and Kafka event components.

When a bank account is created, the application saves it in PostgreSQL and publishes an AccountCreated event after the database transaction commits. The Kafka consumer processes the event and stores an audit record.

## Prerequisites

- Java 21 or higher
- Docker and Docker Compose
- Maven or Maven Wrapper

## Running the application

Start PostgreSQL and Kafka:

```bash
docker compose up -d
```

Check the running containers:

```bash
docker compose ps
```

Build the application on Windows:

```powershell
.\mvnw.cmd clean compile
```

Run the application:

```powershell
.\mvnw.cmd spring-boot:run
```

## API documentation

Swagger UI:

http://localhost:8080/swagger-ui.html

OpenAPI JSON:

http://localhost:8080/v3/api-docs

## API Endpoints

| Method | Endpoint | Description |
|---|---|---|
| POST | /api/accounts | Create a bank account |
| GET | /api/accounts | Retrieve all accounts |
| GET | /api/accounts/{id} | Retrieve a bank account |
| GET | /api/external/users/{id} | Retrieve an external user |

## Kafka configuration

- Bootstrap server: localhost:9092
- Main topic: account-created
- Dead-letter topic: account-created-dlt
- Consumer group: account-audit-group
- Partitions: 3
- Replication factor: 1

The Kafka message key is the bank account ID, which represents the aggregate identifier.

## Domain event example

```json
{
  "eventId": "b469ca95-c045-4ad6-9c3c-5a866fd90f47",
  "accountId": 1
}
```

## Idempotent consumer

Each processed event is stored in the processed_events database table. The event ID is the primary key.

PostgreSQL prevents duplicate event records using ON CONFLICT DO NOTHING. Therefore, receiving the same event multiple times does not create duplicate audit records.

## Poison message demonstration

Run the following PowerShell command to publish an invalid message:

```powershell
"1:invalid-json" | docker exec -i sis3-kafka /opt/kafka/bin/kafka-console-producer.sh --bootstrap-server localhost:9092 --topic account-created --property parse.key=true --property key.separator=:
```

The consumer attempts to process the message. If processing fails after two additional retries, the message is published to the dead-letter topic.

Inspect the dead-letter topic:

```bash
docker exec sis3-kafka /opt/kafka/bin/kafka-console-consumer.sh --bootstrap-server localhost:9092 --topic account-created-dlt --from-beginning --property print.key=true --timeout-ms 10000
```

## Resilience demonstration

Change the external API base URL to http://127.0.0.1:9999 and restart the application.

Call GET /api/external/users/1 repeatedly to observe retry attempts, fallback responses and circuit breaker state transitions.

Restore the original external API URL after testing.

## Limitations

This project is an educational demonstration. PostgreSQL and Kafka are not connected through a transactional outbox. Therefore, event delivery is not guaranteed if Kafka publishing fails after a successful database commit.

## Stopping the application

```bash
docker compose down
```