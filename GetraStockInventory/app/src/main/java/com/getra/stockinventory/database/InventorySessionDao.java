package com.getra.stockinventory.database;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import com.getra.stockinventory.models.InventorySession;

import java.util.List;

@Dao
public interface InventorySessionDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insert(InventorySession session);

    @Update
    void update(InventorySession session);

    @Delete
    void delete(InventorySession session);

    @Query("SELECT * FROM inventory_sessions ORDER BY createdAt DESC")
    LiveData<List<InventorySession>> getAllSessions();

    @Query("SELECT * FROM inventory_sessions ORDER BY createdAt DESC")
    List<InventorySession> getAllSessionsSync();

    @Query("SELECT * FROM inventory_sessions WHERE id = :id LIMIT 1")
    InventorySession getById(long id);

    @Query("SELECT * FROM inventory_sessions WHERE isCompleted = 0 ORDER BY createdAt DESC LIMIT 1")
    InventorySession getActiveSession();

    @Query("UPDATE inventory_sessions SET isCompleted = 1, completedAt = :timestamp WHERE id = :id")
    void markCompleted(long id, long timestamp);
}
