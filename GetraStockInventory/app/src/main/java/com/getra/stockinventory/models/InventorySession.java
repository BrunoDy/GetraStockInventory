package com.getra.stockinventory.models;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "inventory_sessions")
public class InventorySession {

    @PrimaryKey(autoGenerate = true)
    private long id;

    private String name;
    private long createdAt;
    private long completedAt;
    private boolean isCompleted;
    private String notes;

    public InventorySession(String name) {
        this.name = name;
        this.createdAt = System.currentTimeMillis();
        this.completedAt = 0;
        this.isCompleted = false;
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public long getCreatedAt() { return createdAt; }
    public void setCreatedAt(long createdAt) { this.createdAt = createdAt; }

    public long getCompletedAt() { return completedAt; }
    public void setCompletedAt(long completedAt) { this.completedAt = completedAt; }

    public boolean isCompleted() { return isCompleted; }
    public void setCompleted(boolean completed) { isCompleted = completed; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
}
