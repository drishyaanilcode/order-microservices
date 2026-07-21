package com.drishya.orderservice.model;

public enum SagaStatus {
    STARTED,           // OrderCreated emitted, waiting on inventory + payment
    INVENTORY_RESERVED,
    PAYMENT_AUTHORIZED,
    COMPLETED,          // both steps succeeded
    COMPENSATING,        // a step failed, undoing prior successful steps
    CANCELLED
}
