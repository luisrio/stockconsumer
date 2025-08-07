package com.example.stockconsumer.configuration;

import com.example.stockconsumer.service.BulkStockWriter;
import com.example.stockconsumer.service.ProductFilterService;
import com.example.stockconsumer.stock.StockEvent;
import com.example.stockconsumer.stock.StockItem;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import reactor.core.publisher.Flux;
import com.mongodb.bulk.BulkWriteResult;

import java.time.Duration;
import java.util.function.Consumer;

@Configuration
public class StreamFunctions {

    @Bean
    BulkStockWriter bulkStockWriter(org.springframework.data.mongodb.core.ReactiveMongoTemplate template) {
        return new BulkStockWriter(template);
    }

    /**
     * SCS will call accept() with a subscribed Flux<StockEvent>.
     * We subscribe internally to trigger the processing.
     */
    @Bean
    public Consumer<Flux<StockEvent>> stockEventConsumer(ProductFilterService filters,
                                                         BulkStockWriter bulkWriter) {
        return events -> events
                .groupBy(StockEvent::storeId)
                .flatMap(groupedByStore -> groupedByStore
                        .flatMap(evt -> Flux.fromIterable(evt.items())
                                .flatMap(p -> filters.validateSequential(p)
                                        .map(label -> new StockItem(
                                                p.nationalCode(), p.eanCode(), p.description(),
                                                p.price(), p.quantity(), groupedByStore.key(), label))
                                )
                        )
                        .bufferTimeout(300, Duration.ofMillis(300))
                        .flatMap(bulkWriter::bulkUpsert, 4) // limit parallel bulks
                )
                .doOnNext(res -> System.out.printf("bulk matched=%d modified=%d upserts=%d%n",
                        res.getMatchedCount(), res.getModifiedCount(), res.getUpserts().size()))
                .doOnError(e -> System.err.println("stream error: "+e.getMessage()))
                .subscribe();
    }
}
