# Getra Stock Inventory — Android App

A professional barcode-scanning inventory app built for Android, designed for warehouse stock-taking at Getra.

---

## Features

| Feature | Details |
|---|---|
| **Camera Scanning** | Uses ZXing (CameraX) to scan EAN-8, EAN-13, Code-128, Code-39, QR, UPC-A/E, ITF, DataMatrix |
| **Bluetooth Scanner** | Plug-and-play: BT scanners appear as a keyboard; just keep the barcode field focused |
| **Duplicate aggregation** | Scanning the same barcode increases its count by 1 automatically |
| **Article database** | Import CSV or Excel file mapping barcodes → article number + description |
| **Inventory table** | Barcode · Article No. · Description · Quantity — scrollable, editable in-place |
| **Complete flow** | 3 export options: Email, Save locally, Exact Globe CSV |
| **Session history** | All past inventory sessions stored in Room (SQLite) |
| **Settings** | Email recipient, beep/vibrate on scan, Exact Globe path |

---

## Build Instructions

### Requirements
- Android Studio Hedgehog (2023.1+) or newer
- Java 8 or higher
- Android SDK 34 (API 34 target), minimum API 24 (Android 7.0)

### Steps

1. **Open project**
   ```
   File → Open → select the GetraStockInventory folder
   ```

2. **Sync Gradle**
   Android Studio will prompt to sync — click **Sync Now**.

3. **Build APK**
   ```
   Build → Build Bundle(s) / APK(s) → Build APK(s)
   ```
   The APK will be at:
   `app/build/outputs/apk/debug/app-debug.apk`

4. **Install on device**
   - Enable *Developer Options* → *USB Debugging* on the phone
   - Connect via USB and click **Run** in Android Studio, OR
   - Copy the APK to the phone and install manually (enable *Install unknown apps*)

---

## Article Database Format

Import a CSV or Excel file with these columns (header row auto-detected):

| Column | Accepted header names |
|---|---|
| Barcode / EAN | `barcode`, `ean`, `code` |
| Article Number | `articlenum`, `article number`, `art` |
| Description | `description`, `desc`, `name`, `article` |
| Unit | `unit`, `uom` |
| Category | `category`, `group` |

**CSV example:**
```csv
Barcode,ArticleNumber,Description,Unit,Category
8712345678901,ART-001,Bolt M6x20 Zinc,PC,Fasteners
5412345000016,ART-002,Cable Tie 200mm Black,PC,Cables
```

---

## Bluetooth Scanner Setup

Bluetooth barcode scanners that work in **HID keyboard mode** (most Zebra, Honeywell, Datalogic models) work automatically:

1. Pair the scanner with the phone via *Settings → Bluetooth*
2. Open Getra Stock Inventory
3. The manual-entry field is automatically focused — scan away

The app detects the trailing `\n` or `\r` that scanners append and processes each barcode immediately.

---

## Exact Globe Export

The CSV exported for Exact Globe uses this format:
```
ArticleCode,Description,Barcode,Quantity,Unit
ART-001,Bolt M6x20 Zinc,8712345678901,12,PC
```

**Import steps in Exact Globe:**
1. Inventory → **Inventory Count**
2. Create or open a count
3. **Import** → select the CSV file
4. Map columns: ArticleCode → Item Code, Quantity → Count

---

## File Locations

Exported files are saved to:
- `Documents/GetraInventory/` on external storage (if available)
- `Internal storage/GetraInventory/` as fallback

---

## Permissions Used

| Permission | Reason |
|---|---|
| `CAMERA` | Camera barcode scanning |
| `BLUETOOTH` / `BLUETOOTH_CONNECT` | Bluetooth scanner support |
| `WRITE_EXTERNAL_STORAGE` | Save exports to Documents folder |
| `VIBRATE` | Haptic feedback on scan |

---

## Architecture

```
activities/
  SplashActivity          — 1.8 s branded launch screen
  MainActivity            — Scan + live inventory table
  DatabaseImportActivity  — Import article CSV/XLSX
  SettingsActivity        — Email, feedback, paths
  InventoryDetailActivity — Session history list

models/
  InventoryItem           — Room entity: barcode, qty, article info, sessionId
  ArticleRecord           — Room entity: barcode → article number + description
  InventorySession        — Room entity: session metadata

database/
  AppDatabase             — Room singleton
  InventoryItemDao
  ArticleRecordDao
  InventorySessionDao

utils/
  ExportManager           — Excel (.xlsx), CSV, Exact Globe export + email intents
  DatabaseImporter        — CSV + Excel article DB import with column auto-detection
  PreferenceManager       — SharedPreferences wrapper

adapters/
  InventoryAdapter        — RecyclerView adapter for the inventory table
```

---

## Version History

| Version | Date | Notes |
|---|---|---|
| 1.0.0 | 2026-06 | Initial release |
