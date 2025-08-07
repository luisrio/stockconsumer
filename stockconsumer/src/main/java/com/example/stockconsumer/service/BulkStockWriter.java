package com.example.stockconsumer.service;

import com.example.stockconsumer.stock.StockItem;
import org.springframework.data.mongodb.core.ReactiveMongoTemplate;
import org.springframework.data.mongodb.core.BulkOperations;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Update;
import com.mongodb.bulk.BulkWriteResult;
import reactor.core.publisher.Mono;

import java.util.List;

public class BulkStockWriter {

    private final ReactiveMongoTemplate template;

    public BulkStockWriter(ReactiveMongoTemplate template) {
        this.template = template;
    }

    // Build query by (storeId + ean) or (storeId + national)
    private Query keyQuery(StockItem s) {
        Criteria c = Criteria.where("storeId").is(s.storeId());
        if (s.eanCode() != null && !s.eanCode().isBlank()) {
            c = c.and("eanCode").is(s.eanCode());
        } else {
            c = c.and("nationalCode").is(s.nationalCode());
        }
        return Query.query(c);
    }

    // Fields to set on update; setOnInsert for fields only on creation
    private Update upsertUpdate(StockItem s) {
        return new Update()
                .set("description", s.description())
                .set("price", s.price())
                .set("quantity", s.quantity())
                .set("on", s.on())
                .setOnInsert("storeId", s.storeId())
                .setOnInsert("eanCode", s.eanCode())
                .setOnInsert("nationalCode", s.nationalCode());
    }

    // Execute one bulk for a batch of items
    public Mono<BulkWriteResult> bulkUpsert(List<StockItem> batch) {
        if (batch.isEmpty()) return Mono.just(BulkWriteResult.unacknowledged()); // nothing to do
        org.springframework.data.mongodb.core.ReactiveBulkOperations ops = template.bulkOps(BulkOperations.BulkMode.UNORDERED, StockItem.class);
        for (StockItem s : batch) {
            ops.upsert(keyQuery(s), upsertUpdate(s));
        }
        return ops.execute();
    }
}
