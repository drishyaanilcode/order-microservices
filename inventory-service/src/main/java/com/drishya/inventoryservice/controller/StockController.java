package com.drishya.inventoryservice.controller;

import com.drishya.inventoryservice.model.Stock;
import com.drishya.inventoryservice.repository.StockRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/stock")
@RequiredArgsConstructor
public class StockController {

    private final StockRepository stockRepository;

    @PutMapping("/{sku}")
    public ResponseEntity<Stock> setStock(@PathVariable String sku, @RequestParam int quantity) {
        Stock stock = stockRepository.findById(sku).orElseGet(Stock::new);
        stock.setSku(sku);
        stock.setAvailableQuantity(quantity);
        return ResponseEntity.ok(stockRepository.save(stock));
    }

    @GetMapping("/{sku}")
    public ResponseEntity<Stock> getStock(@PathVariable String sku) {
        return stockRepository.findById(sku)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }
}
