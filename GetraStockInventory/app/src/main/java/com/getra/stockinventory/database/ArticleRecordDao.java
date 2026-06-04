package com.getra.stockinventory.database;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import com.getra.stockinventory.models.ArticleRecord;

import java.util.List;

@Dao
public interface ArticleRecordDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertAll(List<ArticleRecord> records);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insert(ArticleRecord record);

    @Query("SELECT * FROM article_database WHERE barcode = :barcode LIMIT 1")
    ArticleRecord findByBarcode(String barcode);

    @Query("SELECT * FROM article_database WHERE articleNumber = :articleNumber LIMIT 1")
    ArticleRecord findByArticleNumber(String articleNumber);

    @Query("SELECT COUNT(*) FROM article_database")
    int getCount();

    @Query("DELETE FROM article_database")
    void deleteAll();

    @Query("SELECT * FROM article_database ORDER BY articleNumber ASC")
    List<ArticleRecord> getAll();
}
