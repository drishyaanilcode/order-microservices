package com.drishya.inventoryservice.listener;

import com.drishya.inventoryservice.dto.OrderEvent;
import com.drishya.inventoryservice.model.Reservation;
import com.drishya.inventoryservice.model.Stock;
import com.drishya.inventoryservice.repository.ReservationRepository;
import com.drishya.inventoryservice.repository.StockRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Reacts to OrderCreated by trying to reserve stock. Publishes
 * InventoryReserved on success or InventoryFailed on insufficient stock —
 * order-service's SagaEventListener consumes these to advance/compensate.
 *
 * Also listens for OrderCancelled (the compensating action from
 * order-service when a LATER saga step, e.g. payment, fails) and releases
 * any stock this service already reserved for that order.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class InventorySagaListener {

    public static final String INVENTORY_EVENTS_TOPIC = "inventory-events";

    private final StockRepository stockRepository;
    private final ReservationRepository reservationRepository;
    private final KafkaTemplate<String, OrderEvent> kafkaTemplate;

    @KafkaListener(topics = "order-events", groupId = "inventory-service")
    @Transactional
    public void onOrderEvent(OrderEvent event) {
        switch (event.eventType()) {
            case "OrderCreated" -> reserveStock(event);
            case "OrderCancelled" -> releaseStock(event);
            default -> { /* ignore events this service doesn't act on */ }
        }
    }

    private void reserveStock(OrderEvent event) {
        if (reservationRepository.existsById(event.orderId())) {
            log.info("Order {} already has a reservation, skipping (idempotent)", event.orderId());
            return;
        }

        Stock stock = stockRepository.findById(event.sku()).orElse(null);
        boolean success = stock != null && stock.getAvailableQuantity() >= event.quantity();

        if (success) {
            stock.setAvailableQuantity(stock.getAvailableQuantity() - event.quantity());
            stockRepository.save(stock);
            reservationRepository.save(new Reservation(event.orderId(), event.sku(), event.quantity()));
            publish("InventoryReserved", event);
            log.info("Reserved {} x {} for order {}", event.quantity(), event.sku(), event.orderId());
        } else {
            publish("InventoryFailed", event);
            log.warn("Insufficient stock for order {} (sku={}, requested={})",
                    event.orderId(), event.sku(), event.quantity());
        }
    }

    private void releaseStock(OrderEvent event) {
        reservationRepository.findById(event.orderId()).ifPresent(reservation -> {
            stockRepository.findById(reservation.getSku()).ifPresent(stock -> {
                stock.setAvailableQuantity(stock.getAvailableQuantity() + reservation.getQuantity());
                stockRepository.save(stock);
            });
            reservationRepository.deleteById(event.orderId());
            log.info("Released reservation for cancelled order {}", event.orderId());
        });
    }

    private void publish(String eventType, OrderEvent source) {
        OrderEvent out = new OrderEvent(eventType, source.orderId(), source.sku(), source.quantity(), source.amount());
        kafkaTemplate.send(INVENTORY_EVENTS_TOPIC, source.orderId(), out);
    }
}
