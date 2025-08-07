package com.example.stockconsumer;

import com.example.stockconsumer.configuration.StreamFunctions;
import com.example.stockconsumer.service.BulkStockWriter;
import com.example.stockconsumer.service.ProductFilterService;
import com.example.stockconsumer.stock.Product;
import com.example.stockconsumer.stock.StockEvent;
import com.example.stockconsumer.stock.StockItem;
import com.mongodb.bulk.BulkWriteResult;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.Instant;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.*;

class StreamFunctionsTest {

    @Test
    void consumer_batches_and_calls_bulk_writer() {
        // Arrange
        ProductFilterService filters = Mockito.spy(new ProductFilterService());
        BulkStockWriter writer = mock(BulkStockWriter.class);
        when(writer.bulkUpsert(anyList())).thenReturn(Mono.just(BulkWriteResult.unacknowledged()));

        StreamFunctions cfg = new StreamFunctions();
        var consumer = cfg.stockEventConsumer(filters, writer);

        var p1 = new Product("NAT1", "123-AAA", "Blue Widget", 10.0, 5);
        var p2 = new Product("NAT2", null,       "Green Widget", 11.0, 6);
        var p3 = new Product("NAT3", "123-BBB", "Red Widget",  12.0, 7);

        var e1 = new StockEvent("STORE-A", Instant.now(), List.of(p1, p2));
        var e2 = new StockEvent("STORE-A", Instant.now(), List.of(p3));

        // Act: feed two events to the consumer
        consumer.accept(Flux.just(e1, e2));

        // Allow async bufferTimeout to flush
        try { Thread.sleep(600); } catch (InterruptedException ignored) {}

        // Assert: bulk writer called at least once with a batch containing 3 items
        ArgumentCaptor<List<StockItem>> captor = ArgumentCaptor.forClass(List.class);
        verify(writer, atLeastOnce()).bulkUpsert(captor.capture());

        int total = captor.getAllValues().stream().mapToInt(List::size).sum();
        assertThat(total).isEqualTo(3);
    }
}
