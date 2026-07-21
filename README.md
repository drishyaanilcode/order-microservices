# Order Management Microservices
Event-driven order processing with Saga pattern for distributed transactions.

## Services
- **Order Service** (`:8081`) — Command side, emits `OrderCreated` events; hosts the choreography saga listener that reacts to downstream events and compensates on failure
- **Inventory Service** (`:8082`) — Reserves stock on `OrderCreated`, emits `InventoryReserved`/`InventoryFailed`; releases stock on `OrderCancelled`
- **Notification Service** (`:8083`) — Consumes all saga events, sends (stubbed) customer notifications

> Note: `payment-service` participates in this same saga (consumes `order-events`, emits `PaymentAuthorized`/`PaymentFailed`) — see the separate [payment-service](../payment-service) repo rather than duplicating it here.

## Stack
Java 17, Spring Boot 3.2, Kafka, PostgreSQL, Docker, Maven multi-module

## Patterns Demonstrated
- **Choreography-based Saga** — no central orchestrator; each service reacts to events and decides its own next step (`order-service`'s `SagaEventListener` tracks overall saga state and triggers compensation)
- **Idempotent consumers** — every listener checks a `processed_events` table before acting, since Kafka is at-least-once
- **Compensation** — if inventory or payment fails, `order-service` publishes `OrderCancelled`; `inventory-service` releases any stock it already reserved
- **Optimistic locking** on `Stock.version` to prevent lost updates under concurrent reservations

## Run Locally
```bash
docker-compose up -d --build
```
- Create an order: `POST http://localhost:8081/api/v1/orders`
- Seed stock first: `PUT http://localhost:8082/api/v1/stock/{sku}?quantity=100`

## Build & Test
```bash
mvn clean verify   # builds and tests all 3 modules
```

## Saga Flow
```
OrderCreated (order-service)
   ├─> InventoryReserved | InventoryFailed (inventory-service)
   └─> PaymentAuthorized | PaymentFailed  (payment-service)

Both succeed  -> saga COMPLETED
Either fails  -> OrderCancelled published -> compensating services undo their step
```
