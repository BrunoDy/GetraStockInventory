# Getra Stock Inventory ProGuard Rules

# Keep Room entities
-keep class com.getra.stockinventory.models.** { *; }
-keep class com.getra.stockinventory.database.** { *; }

# Apache POI
-keep class org.apache.poi.** { *; }
-dontwarn org.apache.poi.**
-dontwarn org.openxmlformats.**
-dontwarn org.w3c.dom.**

# ZXing
-keep class com.google.zxing.** { *; }
-keep class com.journeyapps.** { *; }

# OpenCSV
-keep class com.opencsv.** { *; }
-dontwarn com.opencsv.**

# Keep activity result launchers
-keepclassmembers class * {
    @androidx.activity.result.contract.ActivityResultContract *;
}
