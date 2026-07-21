package com.drishya.notificationservice.dto;

import java.math.BigDecimal;

public record OrderEvent(
        String eventType,
        String orderId,
        String sku,
        int quantity,
        BigDecimal amount
) {}
