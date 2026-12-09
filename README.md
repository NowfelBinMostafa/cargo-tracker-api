# Cargo Tracker API

A REST API for booking and tracking air cargo shipments, built with **Java 17 and Spring Boot 3**.

Every shipment moves through a defined lifecycle (BOOKED → RECEIVED → LOADED → IN_TRANSIT → ARRIVED → DELIVERED). The API enforces the rules, so a shipment can't skip steps or be marked delivered at the wrong airport. Each status change is stored as a tracking event, so you get a full audit trail.

## Features

- Book shipments between airports (validated 3-letter IATA codes like `YYZ`, `YVR`)
- Tracking numbers with a **mod-7 check digit**, the same idea used on airline air waybills, so typos are caught before a database lookup
- Status changes go through a **state machine**, and invalid moves return a clear error that lists the allowed next steps
- Business rules: origin ≠ destination, and delivery only at the destination airport
- Full tracking history for every shipment
- Search by status, origin and destination, plus a stats endpoint for dashboards
- Consistent JSON errors in RFC 7807 `ProblemDetail` format, with field-level validation messages
- Integration tests with MockMvc and unit tests with JUnit 5, run by GitHub Actions CI

## Tech stack

Java 17 · Spring Boot 3 (Web, Data JPA, Validation) · Hibernate · H2 database · JUnit 5 · MockMvc · Maven · GitHub Actions

## Run it

You need Java 17+ and Maven.

```bash
mvn spring-boot:run
```

The API starts at `http://localhost:8080` with a few sample shipments already loaded. Their tracking numbers are printed in the console.

Run the tests:

```bash
mvn test
```

## API

| Method | Endpoint | What it does |
|---|---|---|
| POST | `/api/shipments` | Book a new shipment |
| GET | `/api/shipments` | List and search (`?status=&origin=&destination=`) |
| GET | `/api/shipments/{trackingNumber}` | Get one shipment |
| PATCH | `/api/shipments/{trackingNumber}/status` | Move it to its next status |
| GET | `/api/shipments/{trackingNumber}/events` | Full tracking history |
| GET | `/api/shipments/stats` | Shipment count per status |

### Example

```bash
# Book a shipment
curl -X POST localhost:8080/api/shipments \
  -H "Content-Type: application/json" \
  -d '{"origin":"YYZ","destination":"YVR","weightKg":750,"shipper":"Maple Electronics"}'

# Update its status (use the trackingNumber from the response)
curl -X PATCH localhost:8080/api/shipments/CJ12345675/status \
  -H "Content-Type: application/json" \
  -d '{"status":"RECEIVED","location":"YYZ","note":"Received at hub"}'
```

Trying an invalid move returns `422`:

```json
{
  "title": "Business rule violated",
  "status": 422,
  "detail": "Cannot move shipment from BOOKED to DELIVERED. Allowed next statuses: [RECEIVED, CANCELLED]"
}
```

## Status lifecycle

```
BOOKED → RECEIVED → LOADED → IN_TRANSIT → ARRIVED → OUT_FOR_DELIVERY → DELIVERED
   ↓         ↓         ↓          ↓           ↓             ↓
CANCELLED  CANCELLED  EXCEPTION ←──────────────────────────────┘
                         ↓
           (back to LOADED / IN_TRANSIT / ARRIVED / OUT_FOR_DELIVERY, or CANCELLED)
```

## Project structure

```
src/main/java/com/nowfel/cargotracker/
├── controller/   REST endpoints
├── service/      Business rules and tracking number generation
├── model/        JPA entities and the status state machine
├── repository/   Spring Data repositories
├── dto/          Request/response records with validation
├── exception/    Custom exceptions and the global error handler
└── config/       Sample data loader
```

## Ideas for next steps

- Swap H2 for PostgreSQL with Docker Compose
- Add Spring Security with API keys or JWT
- Add an OpenAPI/Swagger UI
