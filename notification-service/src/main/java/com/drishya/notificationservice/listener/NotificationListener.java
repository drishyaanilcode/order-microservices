package com.drishya.notificationservice.listener;

import com.drishya.notificationservice.dto.OrderEvent;
import com.drishya.notificationservice.model.ProcessedNotificationEvent;
import com.drishya.notificationservice.repository.ProcessedNotificationEventRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Fan-out consumer for customer-facing notifications (email/SMS in a real
 * system — logged here as a stub). Listens across all three saga topics so
 * customers get updates at every stage: order placed, cancelled, etc.
 * Idempotent via ProcessedNotificationEvent, same pattern as the other services.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class NotificationListener {

    private final ProcessedNotificationEventRepository processedEventRepository;

    @KafkaListener(topics = {"order-events", "inventory-events", "payment-events"}, groupId = "notification-service")
    @Transactional
    public void onEvent(OrderEvent event) {
        String key = "notify:" + event.eventType() + ":" + event.orderId();
        if (processedEventRepository.existsById(key)) {
            return; // already notified for this event
        }

        // Stub: in production this calls an email/SMS provider (SES, Twilio, etc.)
        log.info("[NOTIFY] order={} event={} -> sending customer notification", event.orderId(), event.eventType());

        processedEventRepository.save(new ProcessedNotificationEvent(key));
    }
}
