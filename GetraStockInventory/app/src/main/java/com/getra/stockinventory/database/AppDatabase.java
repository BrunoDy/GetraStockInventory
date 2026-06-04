package com.getra.stockinventory.database;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

import com.getra.stockinventory.models.ArticleRecord;
import com.getra.stockinventory.models.InventoryItem;
import com.getra.stockinventory.models.InventorySession;

@Database(
    entities = {InventoryItem.class, ArticleRecord.class, InventorySession.class},
    version = 1,
    exportSchema = false
)
public abstract class AppDatabase extends RoomDatabase {

    private static volatile AppDatabase INSTANCE;

    public abstract InventoryItemDao inventoryItemDao();
    public abstract ArticleRecordDao articleRecordDao();
    public abstract InventorySessionDao inventorySessionDao();

    public static AppDatabase getInstance(Context context) {
        if (INSTANCE == null) {
            synchronized (AppDatabase.class) {
                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(
                            context.getApplicationContext(),
                            AppDatabase.class,
                            "getra_inventory.db"
                    )
                    .fallbackToDestructiveMigration()
                    .build();
                }
            }
        }
        return INSTANCE;
    }
}
