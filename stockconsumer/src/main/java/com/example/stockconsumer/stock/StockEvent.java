package com.example.stockconsumer.stock;

import java.time.Instant;
import java.util.List;

public record StockEvent(
        String storeId,
        Instant fetchTime,
        List<Product> items
) {}
