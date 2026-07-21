package com.drishya.orderservice.model;

import jakarta.persistence.*;

import java.time.Instant;

/**
 * Idempotent consumer pattern: before acting on a consumed Kafka event, each
 * service checks/records the event's unique key here. Kafka only guarantees
 * at-least-once delivery, so without this a redelivered event would double-
 * apply a saga transition (e.g. reserve inventory twice).
 */
@Entity
@Table(name = "processed_events")
public class ProcessedEvent {

    @Id
    private String eventKey; // e.g. "InventoryReserved:<orderId>"

    @Column(nullable = false)
    private Instant processedAt;

    public ProcessedEvent() {}

    public ProcessedEvent(String eventKey) {
        this.eventKey = eventKey;
        this.processedAt = Instant.now();
    }

    public String getEventKey() { return eventKey; }
    public Instant getProcessedAt() { return processedAt; }
}
