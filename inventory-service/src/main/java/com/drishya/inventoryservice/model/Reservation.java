package com.drishya.inventoryservice.model;

import jakarta.persistence.*;

import java.time.Instant;

/** One row per (orderId), so OrderCancelled compensation knows exactly how much to release. */
@Entity
@Table(name = "reservations")
public class Reservation {

    @Id
    private String orderId;

    @Column(nullable = false)
    private String sku;

    @Column(nullable = false)
    private int quantity;

    @Column(nullable = false)
    private Instant reservedAt;

    public Reservation() {}

    public Reservation(String orderId, String sku, int quantity) {
        this.orderId = orderId;
        this.sku = sku;
        this.quantity = quantity;
        this.reservedAt = Instant.now();
    }

    public String getOrderId() { return orderId; }
    public String getSku() { return sku; }
    public int getQuantity() { return quantity; }
}
