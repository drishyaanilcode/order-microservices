package com.drishya.inventoryservice.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "stock")
@Getter
@Setter
@NoArgsConstructor
public class Stock {

    @Id
    private String sku;

    @Column(nullable = false)
    private int availableQuantity;

    @Version
    private long version; // optimistic locking - prevents lost updates under concurrent reservations
}
