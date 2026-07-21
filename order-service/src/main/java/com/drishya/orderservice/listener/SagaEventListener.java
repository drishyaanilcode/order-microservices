package com.drishya.orderservice.listener;

import com.drishya.orderservice.dto.OrderEvent;
import com.drishya.orderservice.model.Order;
import com.drishya.orderservice.model.ProcessedEvent;
import com.drishya.orderservice.model.SagaStatus;
import com.drishya.orderservice.repository.OrderRepository;
import com.drishya.orderservice.repository.ProcessedEventRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

/**
 * Choreography-based Saga: order-service has no central orchestrator. It
 * listens for InventoryReserved/Failed and PaymentAuthorized/Failed events
 * from the other services and reacts:
 *  - both succeed -> COMPLETED
 *  - either fails  -> COMPENSATING: publish OrderCancelled so any service
 *    that already completed its step (e.g. inventory already reserved)
 *    can undo it.
 *
 * Every handler is idempotent via the ProcessedEvent table, since Kafka
 * only guarantees at-least-once delivery.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class SagaEventListener {

    private final OrderRepository orderRepository;
    private final ProcessedEventRepository processedEventRepository;
    private final KafkaTemplate<String, OrderEvent> kafkaTemplate;

    @KafkaListener(topics = "inventory-events", groupId = "order-service")
    @Transactional
    public void onInventoryEvent(OrderEvent event) {
        String key = event.eventType() + ":" + event.orderId();
        if (alreadyProcessed(key)) return;

        Order order = orderRepository.findById(UUID.fromString(event.orderId())).orElse(null);
        if (order == null) {
            log.warn("Received {} for unknown order {}", event.eventType(), event.orderId());
            return;
        }

        if ("InventoryReserved".equals(event.eventType())) {
            order.setInventoryReserved(true);
            advanceOrCompleteSaga(order);
        } else if ("InventoryFailed".equals(event.eventType())) {
            compensate(order, "Inventory reservation failed");
        }
        orderRepository.save(order);
        markProcessed(key);
    }

    @KafkaListener(topics = "payment-events", groupId = "order-service")
    @Transactional
    public void onPaymentEvent(OrderEvent event) {
        String key = event.eventType() + ":" + event.orderId();
        if (alreadyProcessed(key)) return;

        Order order = orderRepository.findById(UUID.fromString(event.orderId())).orElse(null);
        if (order == null) {
            log.warn("Received {} for unknown order {}", event.eventType(), event.orderId());
            return;
        }

        if ("PaymentAuthorized".equals(event.eventType())) {
            order.setPaymentAuthorized(true);
            advanceOrCompleteSaga(order);
        } else if ("PaymentFailed".equals(event.eventType())) {
            compensate(order, "Payment authorization failed");
        }
        orderRepository.save(order);
        markProcessed(key);
    }

    private void advanceOrCompleteSaga(Order order) {
        if (order.isInventoryReserved() && order.isPaymentAuthorized()) {
            order.setSagaStatus(SagaStatus.COMPLETED);
            log.info("Saga COMPLETED for order {}", order.getId());
        } else if (order.isInventoryReserved()) {
            order.setSagaStatus(SagaStatus.INVENTORY_RESERVED);
        } else if (order.isPaymentAuthorized()) {
            order.setSagaStatus(SagaStatus.PAYMENT_AUTHORIZED);
        }
    }

    private void compensate(Order order, String reason) {
        order.setSagaStatus(SagaStatus.COMPENSATING);
        log.warn("Saga COMPENSATING for order {}: {}", order.getId(), reason);

        OrderEvent cancelEvent = new OrderEvent("OrderCancelled", order.getId().toString(),
                order.getSku(), order.getQuantity(), order.getAmount());
        // Downstream services (inventory-service) listen for this to release
        // any stock they already reserved for this order.
        kafkaTemplate.send("order-events", order.getId().toString(), cancelEvent);
        order.setSagaStatus(SagaStatus.CANCELLED);
    }

    private boolean alreadyProcessed(String key) {
        return processedEventRepository.existsById(key);
    }

    private void markProcessed(String key) {
        processedEventRepository.save(new ProcessedEvent(key));
    }
}
