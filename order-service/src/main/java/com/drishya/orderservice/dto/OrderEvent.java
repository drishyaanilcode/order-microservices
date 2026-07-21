package com.drishya.orderservice.dto;

import java.math.BigDecimal;

/** Common event envelope published/consumed across order-service, inventory-service, notification-service. */
public record OrderEvent(
        String eventType,   // OrderCreated | InventoryReserved | InventoryFailed | PaymentAuthorized | PaymentFailed | OrderCancelled
        String orderId,
        String sku,
        int quantity,
        BigDecimal amount
) {}
