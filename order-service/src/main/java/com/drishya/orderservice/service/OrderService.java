package com.drishya.orderservice.service;

import com.drishya.orderservice.dto.CreateOrderRequest;
import com.drishya.orderservice.dto.OrderEvent;
import com.drishya.orderservice.model.Order;
import com.drishya.orderservice.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class OrderService {

    public static final String ORDER_EVENTS_TOPIC = "order-events";

    private final OrderRepository orderRepository;
    private final KafkaTemplate<String, OrderEvent> kafkaTemplate;

    @Transactional
    public Order createOrder(CreateOrderRequest request) {
        Order order = new Order();
        order.setCustomerId(request.customerId());
        order.setSku(request.sku());
        order.setQuantity(request.quantity());
        order.setAmount(request.amount());
        Order saved = orderRepository.save(order);

        // NOTE: for strict outbox guarantees this publish should go through
        // the same outbox-table + poller pattern used in payment-service.
        // Kept as a direct send here to keep this demo service smaller —
        // call this out if asked in an interview.
        OrderEvent event = new OrderEvent("OrderCreated", saved.getId().toString(),
                saved.getSku(), saved.getQuantity(), saved.getAmount());
        kafkaTemplate.send(ORDER_EVENTS_TOPIC, saved.getId().toString(), event);
        log.info("OrderCreated published for order {}", saved.getId());

        return saved;
    }
}
