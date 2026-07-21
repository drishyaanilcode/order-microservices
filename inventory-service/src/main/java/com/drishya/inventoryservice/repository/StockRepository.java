package com.drishya.inventoryservice.repository;

import com.drishya.inventoryservice.model.Stock;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StockRepository extends JpaRepository<Stock, String> {
}
