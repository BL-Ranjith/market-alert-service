# Market Alert Service

A Spring Boot microservice responsible for real-time stock price monitoring, alert rule evaluation, and live alert notifications. It integrates with the Market Simulator / Portfolio ecosystem via Apache Kafka and exposes REST and Server-Sent Events (SSE) endpoints for the frontend.

## Project Content

- **Kafka Price Consumer**: Listens to the `stock-price-updates` Kafka topic for live stock price ticks (from Yahoo Finance / Market Simulator).
- **Alert Evaluation Engine**: Compares incoming stock prices against user-configured upper and lower price thresholds.
- **Alert History & Management**: Persists triggered alerts and provides REST APIs for managing alert rules and viewing alert history.
- **Real-Time Streaming (SSE)**: Pushes live alert notifications to connected clients.
- **Security & Service Integration**: Validates JWT tokens / user context with `user-service`.

## Project Structure

```text
market-alert-service/
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── com/
│   │   │       └── alert/
│   │   │           ├── MarketAlertApplication.java      # Main Spring Boot entry point
│   │   │           ├── config/                          # Kafka, Security, CORS, and Web configs
│   │   │           ├── controller/                      # REST & SSE endpoints (/api/v3/alerts/...)
│   │   │           ├── dto/                             # Request/Response & Kafka event DTOs
│   │   │           ├── entity/                          # JPA entities (AlertRule, AlertHistory)
│   │   │           ├── kafka/                           # Kafka consumers for stock price updates
│   │   │           ├── repository/                      # Spring Data JPA repositories
│   │   │           └── service/                         # Alert evaluation & notification logic
│   │   └── resources/
│   │       └── application.properties                   # Server, DB, Kafka, and service configs
│   └── test/
│       └── java/
│           └── com/
│               └── alert/                               # Unit & integration tests
├── pom.xml                                              # Maven dependencies & build config
└── README.md                                            # Project documentation
```

## Getting Started

1. Configure MySQL and Kafka in `src/main/resources/application.properties`.
2. Build and run the service:
   ```bash
   mvn clean spring-boot:run
   ```
