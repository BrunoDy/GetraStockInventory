package com.getra.stockinventory.utils;

import android.content.Context;
import android.net.Uri;

import com.getra.stockinventory.database.AppDatabase;
import com.getra.stockinventory.models.ArticleRecord;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;

public class DatabaseImporter {

    public interface ImportCallback {
        void onSuccess(int count);
        void onError(String message);
    }

    private final Context context;

    public DatabaseImporter(Context context) {
        this.context = context;
    }

    public void importFromUri(Uri uri, boolean replaceExisting, ImportCallback callback) {
        new Thread(() -> {
            try {
                String fileName = getFileName(uri);
                List<ArticleRecord> records;

                if (fileName != null && (fileName.endsWith(".xlsx") || fileName.endsWith(".xls"))) {
                    records = importFromExcel(uri);
                } else {
                    // Default to CSV
                    records = importFromCsv(uri);
                }

                AppDatabase db = AppDatabase.getInstance(context);
                if (replaceExisting) {
                    db.articleRecordDao().deleteAll();
                }
                db.articleRecordDao().insertAll(records);
                callback.onSuccess(records.size());

            } catch (Exception e) {
                callback.onError("Import failed: " + e.getMessage());
            }
        }).start();
    }

    private List<ArticleRecord> importFromCsv(Uri uri) throws Exception {
        List<ArticleRecord> records = new ArrayList<>();
        InputStream is = context.getContentResolver().openInputStream(uri);
        BufferedReader reader = new BufferedReader(new InputStreamReader(is));

        String line;
        boolean firstLine = true;
        int barcodeCol = 0, artNumCol = 1, artDescCol = 2, unitCol = 3, catCol = 4;

        while ((line = reader.readLine()) != null) {
            if (line.trim().isEmpty()) continue;

            String[] parts = parseCsvLine(line);

            if (firstLine) {
                firstLine = false;
                // Auto-detect column order from header
                for (int i = 0; i < parts.length; i++) {
                    String h = parts[i].trim().toLowerCase();
                    if (h.contains("barcode") || h.contains("ean") || h.equals("code")) barcodeCol = i;
                    else if (h.contains("article") && h.contains("num")) artNumCol = i;
                    else if (h.contains("article") || h.contains("description") || h.contains("desc") || h.contains("name")) artDescCol = i;
                    else if (h.equals("unit") || h.contains("uom")) unitCol = i;
                    else if (h.contains("category") || h.contains("group")) catCol = i;
                }
                continue;
            }

            if (parts.length > Math.max(barcodeCol, artNumCol)) {
                String barcode = getSafe(parts, barcodeCol);
                String artNum = getSafe(parts, artNumCol);
                String artDesc = getSafe(parts, artDescCol);
                String unit = getSafe(parts, unitCol);
                String cat = getSafe(parts, catCol);

                if (!barcode.isEmpty()) {
                    records.add(new ArticleRecord(barcode, artNum, artDesc, unit, cat));
                }
            }
        }
        reader.close();
        return records;
    }

    private List<ArticleRecord> importFromExcel(Uri uri) throws Exception {
        List<ArticleRecord> records = new ArrayList<>();
        InputStream is = context.getContentResolver().openInputStream(uri);
        Workbook workbook = new XSSFWorkbook(is);
        Sheet sheet = workbook.getSheetAt(0);

        int barcodeCol = 0, artNumCol = 1, artDescCol = 2, unitCol = 3, catCol = 4;
        boolean firstRow = true;

        for (Row row : sheet) {
            if (firstRow) {
                firstRow = false;
                for (Cell cell : row) {
                    String h = getCellString(cell).toLowerCase();
                    int i = cell.getColumnIndex();
                    if (h.contains("barcode") || h.contains("ean") || h.equals("code")) barcodeCol = i;
                    else if (h.contains("article") && h.contains("num")) artNumCol = i;
                    else if (h.contains("article") || h.contains("description") || h.contains("desc") || h.contains("name")) artDescCol = i;
                    else if (h.equals("unit") || h.contains("uom")) unitCol = i;
                    else if (h.contains("category") || h.contains("group")) catCol = i;
                }
                continue;
            }

            String barcode = getCellString(row.getCell(barcodeCol));
            if (barcode.isEmpty()) continue;

            String artNum = getCellString(row.getCell(artNumCol));
            String artDesc = getCellString(row.getCell(artDescCol));
            String unit = getCellString(row.getCell(unitCol));
            String cat = getCellString(row.getCell(catCol));

            records.add(new ArticleRecord(barcode, artNum, artDesc, unit, cat));
        }
        workbook.close();
        is.close();
        return records;
    }

    private String getCellString(Cell cell) {
        if (cell == null) return "";
        if (cell.getCellType() == CellType.NUMERIC) {
            return String.valueOf((long) cell.getNumericCellValue());
        }
        return cell.toString().trim();
    }

    private String[] parseCsvLine(String line) {
        List<String> result = new ArrayList<>();
        boolean inQuotes = false;
        StringBuilder current = new StringBuilder();
        for (char c : line.toCharArray()) {
            if (c == '"') {
                inQuotes = !inQuotes;
            } else if (c == ',' && !inQuotes) {
                result.add(current.toString().trim());
                current = new StringBuilder();
            } else {
                current.append(c);
            }
        }
        result.add(current.toString().trim());
        return result.toArray(new String[0]);
    }

    private String getSafe(String[] arr, int index) {
        if (index >= 0 && index < arr.length) return arr[index].trim();
        return "";
    }

    private String getFileName(Uri uri) {
        String path = uri.getPath();
        if (path != null) {
            int slash = path.lastIndexOf('/');
            if (slash >= 0) return path.substring(slash + 1);
        }
        return null;
    }
}
