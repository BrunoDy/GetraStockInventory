package com.getra.stockinventory.models;

import androidx.room.Entity;
import androidx.room.PrimaryKey;
import androidx.annotation.NonNull;

@Entity(tableName = "article_database")
public class ArticleRecord {

    @PrimaryKey
    @NonNull
    private String barcode;

    private String articleNumber;
    private String articleDescription;
    private String unit;
    private String category;

    public ArticleRecord(@NonNull String barcode, String articleNumber, String articleDescription,
                         String unit, String category) {
        this.barcode = barcode;
        this.articleNumber = articleNumber;
        this.articleDescription = articleDescription;
        this.unit = unit;
        this.category = category;
    }

    @NonNull
    public String getBarcode() { return barcode; }
    public void setBarcode(@NonNull String barcode) { this.barcode = barcode; }

    public String getArticleNumber() { return articleNumber; }
    public void setArticleNumber(String articleNumber) { this.articleNumber = articleNumber; }

    public String getArticleDescription() { return articleDescription; }
    public void setArticleDescription(String articleDescription) { this.articleDescription = articleDescription; }

    public String getUnit() { return unit; }
    public void setUnit(String unit) { this.unit = unit; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
}
