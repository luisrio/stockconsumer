package com.example.stockconsumer.stock;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.index.CompoundIndexes;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;
import java.util.List;

public record Product(
        String nationalCode,
        String eanCode,
        String description,
        double price,
        int quantity
) {}

