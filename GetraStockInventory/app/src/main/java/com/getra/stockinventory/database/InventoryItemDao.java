package com.getra.stockinventory.database;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import com.getra.stockinventory.models.InventoryItem;

import java.util.List;

@Dao
public interface InventoryItemDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insert(InventoryItem item);

    @Update
    void update(InventoryItem item);

    @Delete
    void delete(InventoryItem item);

    @Query("SELECT * FROM inventory_items WHERE sessionId = :sessionId ORDER BY lastScanned DESC")
    LiveData<List<InventoryItem>> getItemsBySession(long sessionId);

    @Query("SELECT * FROM inventory_items WHERE sessionId = :sessionId ORDER BY lastScanned DESC")
    List<InventoryItem> getItemsBySessionSync(long sessionId);

    @Query("SELECT * FROM inventory_items WHERE barcode = :barcode AND sessionId = :sessionId LIMIT 1")
    InventoryItem getItemByBarcodeAndSession(String barcode, long sessionId);

    @Query("UPDATE inventory_items SET quantity = quantity + 1, lastScanned = :timestamp WHERE barcode = :barcode AND sessionId = :sessionId")
    void incrementQuantity(String barcode, long sessionId, long timestamp);

    @Query("UPDATE inventory_items SET quantity = :quantity WHERE barcode = :barcode AND sessionId = :sessionId")
    void updateQuantity(String barcode, long sessionId, int quantity);

    @Query("DELETE FROM inventory_items WHERE sessionId = :sessionId")
    void deleteAllForSession(long sessionId);

    @Query("SELECT COUNT(*) FROM inventory_items WHERE sessionId = :sessionId")
    int getItemCountForSession(long sessionId);

    @Query("SELECT SUM(quantity) FROM inventory_items WHERE sessionId = :sessionId")
    int getTotalQuantityForSession(long sessionId);
}
