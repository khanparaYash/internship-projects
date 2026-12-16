# Project 8 – Event-Driven Microservices with Apache Kafka

An event-driven microservices application built using Spring Boot and Apache Kafka. This project demonstrates asynchronous communication between microservices using Kafka producers, consumers, topics, consumer groups, retry mechanisms, and Dead Letter Topics (DLT).

## 1. Project Overview

This project implements event-driven communication between an Order Service and a Notification Service.

When a customer creates an order:

1. The Order Service saves the order in its database.
2. It generates an `OrderCreatedEvent`.
3. The Kafka producer publishes the event to the `order-event` topic.
4. The Kafka broker stores the event.
5. The Notification Service consumes the event using a Kafka consumer.
6. The Notification Service processes the event and handles notification delivery.
7. If processing fails, Kafka retry topics are used to retry the event.
8. If all retry attempts fail, the event is forwarded to the Dead Letter Topic (DLT).

The services communicate asynchronously through Kafka rather than making direct REST calls to each other for notification processing.

## 2. Architecture

### Event Flow

```mermaid
flowchart TD
    A["Client / Postman"] --> B["Order Service"]
    B --> C["Save Order in Database"]
    C --> D["Create OrderCreatedEvent"]
    D --> E["Kafka Producer"]
    E --> F["order-event Topic"]
    F --> G["Kafka Broker"]
    G --> H["Notification Service"]
    H --> I["Process Notification"]
    I --> J["Notification Delivery"]

    H -->|Processing Failure| K["order-event-retry"]
    K -->|Retry Processing| H
    K -->|Retries Exhausted| L["order-event-dlt"]
    L --> M["@DltHandler"]
    M --> N["Persist Failed Notification"]
```
**For a more detailed explanation of the Kafka architecture, event flow, producer-consumer communication, retry mechanism, and Dead Letter Topic (DLT), please refer to [kafka_workflow.pdf](kafka_workflow.pdf).**
### Services

| Service | Responsibility |
|---|---|
| Order Service | Creates orders and publishes order events. |
| Kafka Broker | Stores and distributes events between producers and consumers. |
| Notification Service | Consumes order events and processes notifications. |

## 3. Technologies Used

- Java
- Spring Boot 4.2.0
- Apache Kafka 4.4.0
- Apache Maven
- JSON Serialization / Deserialization
- Kafka Producer and Consumer
- Retryable Topics and Dead Letter Topics
- MySQL (where configured for service persistence)
- Postman

## 4. Kafka Configuration

| Configuration | Value |
|---|---|
| Kafka Version | 4.4.0 |   
| Bootstrap Server | localhost:9092  |
| Main Topic | order-event |
| Retry Topic | order-event-retry |
| Dead Letter Topic | order-event-dlt |
| Consumer Group | notification-group |
| Consumer Concurrency | 2 |
| Retry Attempts | 3 |
| Retry Backoff | 5000 ms |
| Message Key | orderId |
| Message Format | JSON |                              |

The retry and DLT topics are managed by Spring Kafka through `@RetryableTopic`.

## 5. Prerequisites

Install the following before running the project:

- Java 17 or later
- Apache Kafka 4.4.0\
- Maven
- Git
- Postman

Verify Java:

```powershell
java -version
```

Verify Maven:

```powershell
mvn -version
```

## 6. Install and Run Apache Kafka on Windows

### Step 1: Download Kafka

Download Apache Kafka 4.4.0 from:

https://kafka.apache.org/downloads

Extract the downloaded archive.

For this setup, Kafka is extracted to:

```text
C:\kafka
```

### Step 2: Open PowerShell

Navigate to the Kafka directory:

```powershell
cd C:\kafka
```

### Step 3: Generate a Kafka Cluster ID

Run this command to generate a cluster ID:

```powershell
$clusterId = .\bin\windows\kafka-storage.bat random-uuid
```

### Step 4: Format Kafka Storage

Format the Kafka storage using the generated cluster ID:

```powershell
.\bin\windows\kafka-storage.bat format --standalone -t $clusterId -c .\config\server.properties
```

**Important:** Storage formatting is a one-time initialization step for a fresh Kafka data directory. Do not repeat it against an existing cluster because it can result in data loss.

### Step 5: Start the Kafka Broker

Run:

```powershell
.\bin\windows\kafka-server-start.bat .\config\server.properties
```

Keep this terminal open while using Kafka.

The broker should now be available at:

```text
localhost:9092
```

### Step 6: Verify Kafka Broker

Open another PowerShell terminal:

```powershell
cd C:\kafka
```

Run:

```powershell
.\bin\windows\kafka-broker-api-versions.bat --bootstrap-server localhost:9092
```

If the broker responds with supported API versions, Kafka is running successfully.

## 7. Create and Manage Kafka Topics

Open a new PowerShell terminal.

Navigate to Kafka:

```powershell
cd C:\kafka
```

### Create the Main Topic

```powershell
.\bin\windows\kafka-topics.bat --create --if-not-exists --topic order-event --bootstrap-server localhost:9092 --partitions 4 --replication-factor 1
```

### List All Topics

```powershell
.\bin\windows\kafka-topics.bat --list --bootstrap-server localhost:9092
```

### Describe the Main Topic

```powershell
.\bin\windows\kafka-topics.bat --describe --topic order-event --bootstrap-server localhost:9092
```

**Note:** Spring Kafka automatically creates the retry and DLT topics when the retryable listener configuration initializes, provided the broker permits topic creation. Their exact partition and replication configuration depends on the application and broker configuration.

## 8. Run the Microservices

Make sure the Kafka broker is running before starting the Spring Boot services.

### Step 1: Start Order Service

Navigate to the Order Service project directory:

```powershell
cd path\to\OrderService
```

Run:

```powershell
mvn spring-boot:run
```

Alternatively, if the project includes Maven Wrapper:

```powershell
.\mvnw.cmd spring-boot:run
```

The Order Service acts as the Kafka producer.

### Step 2: Start Notification Service

Open another terminal and navigate to the Notification Service directory:

```powershell
cd path\to\NotificationService
```

Run:

```powershell
mvn spring-boot:run
```

Alternatively:

```powershell
.\mvnw.cmd spring-boot:run
```

The Notification Service acts as the Kafka consumer.

**Important:** Use the actual service directory names and configured application ports from the project.

## 9. Test Event Publishing and Consumption

### Step 1: Open Postman

Send a POST request to the Order Service's order creation API.

```http
POST http://localhost:<ORDER_SERVICE_PORT>/<ORDER_CREATE_ENDPOINT>
```

Set the request header:

```http
Content-Type: application/json
```

Use the order request JSON defined by the Order Service's `OrderRequestDto`.

### Step 2: Verify Order Creation

After sending the request:

- The Order Service should create and save the order.
- An `OrderCreatedEvent` should be generated.
- The Kafka producer should publish the event to `order-event`.

### Step 3: Verify Notification Service

Check the Notification Service console logs.

You should see the consumed event and notification processing information.

### Step 4: Verify Events Using Kafka Console Consumer

Open another PowerShell terminal:

```powershell
cd C:\kafka
```

Run:

```powershell
.\bin\windows\kafka-console-consumer.bat --bootstrap-server localhost:9092 --topic order-event --from-beginning --property print.key=true
```

This displays the messages stored in the main topic, including their keys.

The key is the corresponding `orderId`.

## 10. Monitor Consumer Groups and Offsets

Kafka provides CLI commands to monitor consumer groups, their members, partitions, and offsets.

### List Consumer Groups

```powershell
.\bin\windows\kafka-consumer-groups.bat --bootstrap-server localhost:9092 --list
```

### Describe Notification Consumer Group

```powershell
.\bin\windows\kafka-consumer-groups.bat --bootstrap-server localhost:9092 --describe --group notification-group
```

This command displays:

- Topic name
- Partition number
- Current committed offset
- Log end offset
- Consumer lag
- Consumer ID

### Check Consumer Group Members

```powershell
.\bin\windows\kafka-consumer-groups.bat --bootstrap-server localhost:9092 --describe --group notification-group --members --verbose
```

This helps identify which consumers are assigned to which partitions.

## 11. Retry Mechanism

The Notification Service implements retry handling using Spring Kafka's `@RetryableTopic`.

If notification processing fails, the event is forwarded to the retry topic instead of being immediately discarded.

### Retry Configuration

```java
@RetryableTopic(
    attempts = "3",
    backOff = @BackOff(delay = 5000)
)
```

### Retry Workflow

1. The consumer receives an event from `order-event`.
2. Notification processing is attempted.
3. If processing fails, the event is sent to a retry topic.
4. The event is retried according to the configured backoff.
5. After the configured attempts are exhausted, the event is forwarded to the DLT.

The retry topic allows failed events to be processed again without blocking the main topic's normal processing.

## 12. Dead Letter Topic (DLT)

A Dead Letter Topic stores events that could not be successfully processed even after the configured retry attempts.

In this project, the DLT is:

```text
order-event-dlt
```

The Notification Service uses `@DltHandler` to handle permanently failed events.

The handler calls:

```java
saveFailedNotification();
```

This allows failed notification information to be persisted for further investigation or recovery.

### View DLT Messages

```powershell
.\bin\windows\kafka-console-consumer.bat --bootstrap-server localhost:9092 --topic order-event-dlt --from-beginning --property print.key=true
```

### View Retry Topic Messages

```powershell
.\bin\windows\kafka-console-consumer.bat --bootstrap-server localhost:9092 --topic order-event-retry --from-beginning --property print.key=true
```

These commands help inspect messages in retry and DLT topics.

## 13. Important Kafka Commands

| Operation | Command |
|---|---|
| List topics | `kafka-topics.bat --list --bootstrap-server localhost:9092` |
| Describe topic | `kafka-topics.bat --describe --topic order-event --bootstrap-server localhost:9092` |
| List consumer groups | `kafka-consumer-groups.bat --bootstrap-server localhost:9092 --list` |
| Describe consumer group | `kafka-consumer-groups.bat --bootstrap-server localhost:9092 --describe --group notification-group` |
| Read main topic | `kafka-console-consumer.bat --bootstrap-server localhost:9092 --topic order-event --from-beginning` |
| Read retry topic | `kafka-console-consumer.bat --bootstrap-server localhost:9092 --topic order-event-retry --from-beginning` |
| Read DLT | `kafka-console-consumer.bat --bootstrap-server localhost:9092 --topic order-event-dlt --from-beginning` |

Run these commands from the Kafka installation directory using the `.\bin\windows\` prefix in PowerShell.


---

**Project:** Project 8 – Event-Driven Microservices with Apache Kafka

**Kafka Broker:** `localhost:9092`

**Main Event Topic:** `order-event`

**Consumer Group:** `notification-group`

**Architecture:** Event-Driven Microservices