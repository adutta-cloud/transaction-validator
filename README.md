# Transaction Validator

A small, event-driven service built with Eclipse Vert.x that simulates and validates money transfer transactions in real time.

It showcases Vert.x verticles, the event bus, modern Java 17 features, and Guava-powered validation logic.

---

## 1. Overview

This project models a simple payment gateway-style flow:

1. A **producer verticle** creates a sample transaction.
2. The transaction is sent over the **Vert.x Event Bus**.
3. A **validator verticle** receives it, maps it to a `Transaction` record, and enforces a set of business rules.

It’s a compact, focused example of:
- Reactive, message-driven architecture with Vert.x
- Validation logic using Guava `Preconditions`
- Structured logging with SLF4J + Logback
- Java 17 records for clean domain modeling

---

## 2. Features

- **Event-Driven Design**
  - Uses the Vert.x Event Bus (`transaction.initiate`) for async communication between verticles.

- **Multi-Instance Deployment**
  - `TransactionInitiationVerticle` can be deployed with multiple instances to simulate concurrent producers.

- **Real-Time Validation Rules**
  - Supported currencies: `USD`, `EUR`, `GBP`, `INR`
  - Per-currency maximum amount limits
  - Enforces positive amounts only

- **Modern Java**
  - Java 17, records, and immutable data structures.

- **Clean Logging**
  - SLF4J API with Logback backend for readable and filterable logs.

---

## 3. Architecture

The application is centered around three core classes:

### 3.1 `TransactionInitiationVerticle`
- Creates a sample transaction as a `JsonObject`.
- Logs and publishes it to the event bus at address: `transaction.initiate`.
- Can be deployed with multiple instances for load distribution.

### 3.2 `ValidationVerticle`
- Subscribes to the `transaction.initiate` address.
- Converts the incoming `JsonObject` to a `Transaction` record.
- Delegates validation to `TransactionValidadtor`.
- Logs:
  - Incoming transaction at `DEBUG` level.
  - Successful validation at `INFO` level.
  - Failures (e.g., unsupported currency, amount too large) at `ERROR` level.

### 3.3 `TransactionValidadtor`
- Encapsulates the business rules for validation.
- Uses a map of currency codes to max allowed amounts:
  - `USD`: 10,000.0
  - `EUR`: 9,000.0
  - `GBP`: 8,000.0
  - `INR`: 50,000.0
- Validates that:
  - The currency is supported.
  - The amount is positive.
  - The amount does not exceed the per-currency limit.
- Uses Guava `Preconditions.checkArgument` for clear, concise rule checks.

---

## 4. Technology Stack

- **Language:** Java 17
- **Framework:** Vert.x 5.0.7
- **Core Libraries:**
  - Guava 33.0.0-jre
  - Jackson 2.15.3 (JSON mapping)
- **Database / Drivers:**
  - PostgreSQL JDBC Driver 42.7.1 (ready for future persistence)
  - Vert.x PostgreSQL reactive client
- **Logging:**
  - SLF4J 2.0.9
  - Logback 1.4.14
- **Testing:**
  - JUnit Jupiter 5.9.1
- **Build Tool:** Maven

---

## 5. Project Layout

```text
transaction-validator/
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── com/griddynamics/consumer/
│   │   │       ├── Main.java                           # Application entry point
│   │   │       ├── TransactionInitiationVerticle.java  # Transaction producer verticle
│   │   │       ├── ValidationVerticle.java             # Transaction consumer & validator verticle
│   │   │       ├── TransactionValidadtor.java          # Validation rules and checks
│   │   │       └── models/
│   │   │           └── Transaction.java                # Transaction data model (record)
│   │   └── resources/
│   └── test/
│       └── java/
├── pom.xml
└── README.md
```

---

## 6. Prerequisites

Make sure you have:

- **Java 17+** installed and on your `PATH`
- **Maven 3.6+**
- **macOS** is explicitly supported via the Netty `netty-resolver-dns-native-macos` dependency
  - On other platforms you may need to adjust or remove that dependency.

Verify versions:

```bash
java -version
mvn -version
```

---

## 7. Build & Install

Clone and build the project:

```bash
git clone <repository-url>
cd transaction-validator

# Full build with tests
mvn clean package
```

Maven will produce a fat JAR in `target/` (via the Shade plugin).

- Expected artifact (from `pom.xml` config):
  - `target/transaction-validator-1.0-SNAPSHOT-fat.jar`

If you want to skip tests:

```bash
mvn clean package -DskipTests
```

---

## 8. Running the Application

### 8.1 Run via Maven (recommended for development)

```bash
mvn exec:exec
```

The `exec-maven-plugin` uses the configured launcher and main verticle from `pom.xml`.

### 8.2 Run the Fat JAR

After building:

```bash
java -jar target/transaction-validator-1.0-SNAPSHOT-fat.jar
```

### 8.3 Run a Specific Main Class

If you want to directly run the `Main` class from the `com.griddynamics.consumer` package:

```bash
mvn clean compile exec:java \
  -Dexec.mainClass="com.griddynamics.consumer.Main"
```

---

## 9. What Happens at Runtime?

On startup, the application typically will:

1. Deploy one or more instances of `TransactionInitiationVerticle`.
2. Deploy a `ValidationVerticle`.
3. Create a sample transaction and send it to `transaction.initiate`.
4. Receive the message, map it to a `Transaction` record, and run validation.
5. Log success or validation failures accordingly.

### Sample Transaction Payload

```json
{
  "id": "123e4567-e89b-12d3-a456-426614174000",
  "senderId": "11111111-1111-1111-1111-111111111111",
  "receiverId": "22222222-2222-2222-2222-222222222222",
  "amount": 5000.0,
  "currency": "USD",
  "timestamp": "2024-06-01T12:00:00"
}
```

---

## 10. Domain Model

### `Transaction` record

```java
public record Transaction(
    UUID id,
    UUID senderId,
    UUID receiverId,
    Double amount,
    Currency currency,
    String timestamp
) {}
```

Fields:
- `id` (UUID): Unique transaction identifier
- `senderId` (UUID): Sender’s unique identifier
- `receiverId` (UUID): Receiver’s unique identifier
- `amount` (Double): Transaction amount
- `currency` (Currency): ISO 4217 currency code
- `timestamp` (String): Transaction timestamp (e.g., ISO-8601)

---

## 11. Validation Rules

The validator currently enforces:

1. **Supported Currencies Only**
   - One of: `USD`, `EUR`, `GBP`, `INR`
2. **Positive Amounts**
   - `amount > 0`
3. **Per-Currency Maximum Limits**
   - `amount <= limit[currency]`
4. **Well-Formed Payload**
   - Valid `UUID` values for IDs
   - `currency` must map to a real `Currency` instance

On violation, `IllegalArgumentException` is thrown (via Guava `checkArgument`) and logged as an error.

---

## 12. Logging

The application uses SLF4J + Logback with conventional log levels:

- `INFO`
  - Lifecycle events (verticle start, successful validations)
- `DEBUG`
  - Detailed transaction payloads and validation flow
- `ERROR`
  - Validation failures and unexpected exceptions

Log configuration can be tweaked through Logback configuration files (if present under `resources/`).

---

## 13. Development Workflow

Run tests:

```bash
mvn test
```

Typical inner-loop commands:

```bash
# Compile only
mvn compile

# Run unit tests
mvn test

# Build fat JAR
mvn clean package
```

---

## 14. Configuration & Extensibility

Currently, most settings (like currency limits) are hardcoded. For a more production-ready setup, you might:

- Externalize currency limits and thresholds to:
  - `application.conf`, `yaml`, or JSON config files
  - Environment variables or system properties
- Add configuration for:
  - Number of producer/consumer verticle instances
  - Database connection strings for persistence
- Introduce dynamic routing logic based on sender/receiver or currency.

---

## 15. Dependency Highlights

- **Vert.x Core & Event Bus** – Non-blocking toolkit and async messaging between verticles.
- **Vert.x Web** – Ready to expose HTTP APIs (not fully used yet, but available).
- **Vert.x PostgreSQL Client** – Reactive DB client (great for future persistence of transactions).
- **Guava** – Rich utilities, especially collections and `Preconditions` for assertive validation.
- **Jackson** – Mapping between JSON and Java objects/records.

---

## 16. Roadmap / Future Ideas

Some natural next steps for this project:

- [ ] Expose REST API endpoints to submit transactions instead of only internal simulation.
- [ ] Persist transactions in PostgreSQL using the Vert.x reactive client.
- [ ] Add richer unit, property-based, and integration tests.
- [ ] Implement transaction history and simple reporting endpoints.
- [ ] Add authentication/authorization for transaction submission.
- [ ] Add per-sender rate limiting and throttling.
- [ ] Expose metrics (Micrometer / Prometheus) for monitoring.
- [ ] Introduce circuit breakers and retries for external dependencies.
- [ ] Integrate Kafka (or another message broker) for scalable ingestion.

---

## 17. Contributing

Contributions, ideas, and experiments are very welcome.

1. Fork the repository
2. Create a feature branch:
   ```bash
   git checkout -b feature/amazing-feature
   ```
3. Make your changes and commit:
   ```bash
   git commit -m "Add amazing feature"
   ```
4. Push the branch:
   ```bash
   git push origin feature/amazing-feature
   ```
5. Open a Pull Request and describe your change.

---

## 18. License / Usage

This project appears to be part of Grid Dynamics development work. If you plan to use it outside that context, ensure you have the appropriate permissions or licensing in place.

---

## 19. Support & Questions

If you encounter issues or have questions:

- Open an issue in the repository with logs and steps to reproduce, or
- Propose a fix with a pull request.

---

Built with Eclipse Vert.x, Java 17, and a focus on simple, clean transaction validation logic.
