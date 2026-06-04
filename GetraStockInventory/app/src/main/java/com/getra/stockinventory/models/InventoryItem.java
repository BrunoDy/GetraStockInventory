package com.getra.stockinventory.models;

import androidx.room.Entity;
import androidx.room.PrimaryKey;
import androidx.annotation.NonNull;

@Entity(tableName = "inventory_items")
public class InventoryItem {

    @PrimaryKey
    @NonNull
    private String barcode;

    private int quantity;
    private String articleNumber;
    private String articleDescription;
    private long sessionId;
    private long lastScanned;

    public InventoryItem(@NonNull String barcode, int quantity, String articleNumber,
                         String articleDescription, long sessionId) {
        this.barcode = barcode;
        this.quantity = quantity;
        this.articleNumber = articleNumber;
        this.articleDescription = articleDescription;
        this.sessionId = sessionId;
        this.lastScanned = System.currentTimeMillis();
    }

    @NonNull
    public String getBarcode() { return barcode; }
    public void setBarcode(@NonNull String barcode) { this.barcode = barcode; }

    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }

    public String getArticleNumber() { return articleNumber; }
    public void setArticleNumber(String articleNumber) { this.articleNumber = articleNumber; }

    public String getArticleDescription() { return articleDescription; }
    public void setArticleDescription(String articleDescription) { this.articleDescription = articleDescription; }

    public long getSessionId() { return sessionId; }
    public void setSessionId(long sessionId) { this.sessionId = sessionId; }

    public long getLastScanned() { return lastScanned; }
    public void setLastScanned(long lastScanned) { this.lastScanned = lastScanned; }
}
