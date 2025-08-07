package com.example.stockconsumer.stock;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.index.CompoundIndexes;
import org.springframework.data.mongodb.core.mapping.Document;

@Document("stockItem")
@CompoundIndexes({
        // Partial unique index by (storeId, eanCode) when eanCode exists
        @CompoundIndex(name = "uniq_store_ean",
                def = "{ 'storeId': 1, 'eanCode': 1 }",
                unique = true),
        // Partial unique index by (storeId, nationalCode) when eanCode missing and nationalCode exists
        @CompoundIndex(name = "uniq_store_nat",
                def = "{ 'storeId': 1, 'nationalCode': 1 }",
                unique = true)
})
public class StockItem {
    @Id
    String id; // optional; let Mongo generate
    String nationalCode;
    String eanCode;
    String description;
    double price;
    int quantity;
    String storeId;  // comes from StockEvent.storeId
    String on;       // which filter passed: EAN / NATIONAL / DESCRIPTION

    public StockItem(String nationalCode, String eanCode, String description,
                     double price, int quantity, String storeId, String on) {
        this.nationalCode = nationalCode;
        this.eanCode = eanCode;
        this.description = description;
        this.price = price;
        this.quantity = quantity;
        this.storeId = storeId;
        this.on = on;
    }

    // getters (or use Lombok in real project)
    public String nationalCode() { return nationalCode; }
    public String eanCode() { return eanCode; }
    public String description() { return description; }
    public double price() { return price; }
    public int quantity() { return quantity; }
    public String storeId() { return storeId; }
    public String on() { return on; }
}
