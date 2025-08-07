package com.example.stockconsumer;

import com.example.stockconsumer.service.BulkStockWriter;
import com.example.stockconsumer.stock.StockItem;
import com.mongodb.bulk.BulkWriteResult;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.mongodb.core.ReactiveMongoTemplate;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.MongoDBContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.util.List;

@SpringBootTest
@Testcontainers
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class BulkStockWriterIT {

    @Container
    static MongoDBContainer mongo = new MongoDBContainer("mongo:6.0");

    @DynamicPropertySource
    static void mongoProps(DynamicPropertyRegistry r) {
        r.add("spring.data.mongodb.uri", () -> mongo.getConnectionString());
    }

    @Autowired ReactiveMongoTemplate template;
    BulkStockWriter writer;

    @BeforeAll
    void setUp() {
        writer = new BulkStockWriter(template);
    }

    @AfterAll
    void tearDown() { }

    @Test
    void bulkUpsert_inserts_then_updates_counts() {
        var s1 = new StockItem("NAT1", "EAN1", "desc", 10.0, 5, "S1", "EAN");
        var s2 = new StockItem("NAT2", null,   "desc", 11.0, 6, "S1", "NATIONAL");
        var s3 = new StockItem("NAT3", "EAN3", "desc", 12.0, 7, "S2", "EAN");

        Mono<BulkWriteResult> first = writer.bulkUpsert(List.of(s1, s2, s3));

        StepVerifier.create(first)
                .assertNext(res -> {
                    // first time: inserts (as upserts)
                    // matched/modified likely 0; upserts == 3
                    org.assertj.core.api.Assertions.assertThat(res.getUpserts().size()).isEqualTo(3);
                })
                .verifyComplete();

        // change some fields and upsert again (should match & modify)
        var s1b = new StockItem("NAT1", "EAN1", "desc2", 15.0, 8, "S1", "EAN");
        var s2b = new StockItem("NAT2", null,   "desc2", 16.0, 9, "S1", "NATIONAL");
        var s3b = new StockItem("NAT3", "EAN3", "desc2", 17.0, 1, "S2", "EAN");

        Mono<BulkWriteResult> second = writer.bulkUpsert(List.of(s1b, s2b, s3b));

        StepVerifier.create(second)
                .assertNext(res -> {
                    org.assertj.core.api.Assertions.assertThat(res.getMatchedCount()).isEqualTo(3);
                    org.assertj.core.api.Assertions.assertThat(res.getModifiedCount()).isEqualTo(3);
                    org.assertj.core.api.Assertions.assertThat(res.getUpserts().size()).isEqualTo(0);
                })
                .verifyComplete();
    }
}
