package com.getra.stockinventory.utils;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Environment;

import androidx.core.content.FileProvider;

import com.getra.stockinventory.models.InventoryItem;
import com.getra.stockinventory.models.InventorySession;

import org.apache.poi.ss.usermodel.BorderStyle;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.HorizontalAlignment;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.File;
import java.io.FileOutputStream;
import java.io.FileWriter;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class ExportManager {

    private final Context context;
    private static final String EXPORT_DIR = "GetraInventory";

    public ExportManager(Context context) {
        this.context = context;
    }

    /**
     * Export inventory to Excel (.xlsx) — compatible with Exact Globe import
     */
    public File exportToExcel(InventorySession session, List<InventoryItem> items) throws IOException {
        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("Inventory");

        // Header style
        CellStyle headerStyle = workbook.createCellStyle();
        headerStyle.setFillForegroundColor(IndexedColors.DARK_BLUE.getIndex());
        headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        headerStyle.setAlignment(HorizontalAlignment.CENTER);
        headerStyle.setBorderBottom(BorderStyle.THIN);
        headerStyle.setBorderTop(BorderStyle.THIN);
        headerStyle.setBorderLeft(BorderStyle.THIN);
        headerStyle.setBorderRight(BorderStyle.THIN);
        Font headerFont = workbook.createFont();
        headerFont.setColor(IndexedColors.WHITE.getIndex());
        headerFont.setBold(true);
        headerStyle.setFont(headerFont);

        // Data style
        CellStyle dataStyle = workbook.createCellStyle();
        dataStyle.setBorderBottom(BorderStyle.THIN);
        dataStyle.setBorderTop(BorderStyle.THIN);
        dataStyle.setBorderLeft(BorderStyle.THIN);
        dataStyle.setBorderRight(BorderStyle.THIN);

        // Number style
        CellStyle numStyle = workbook.createCellStyle();
        numStyle.setAlignment(HorizontalAlignment.CENTER);
        numStyle.setBorderBottom(BorderStyle.THIN);
        numStyle.setBorderTop(BorderStyle.THIN);
        numStyle.setBorderLeft(BorderStyle.THIN);
        numStyle.setBorderRight(BorderStyle.THIN);

        // Title row
        Row titleRow = sheet.createRow(0);
        Cell titleCell = titleRow.createCell(0);
        titleCell.setCellValue("GETRA STOCK INVENTORY - " + session.getName());
        CellStyle titleStyle = workbook.createCellStyle();
        Font titleFont = workbook.createFont();
        titleFont.setBold(true);
        titleFont.setFontHeightInPoints((short) 14);
        titleStyle.setFont(titleFont);
        titleCell.setCellStyle(titleStyle);

        // Date row
        Row dateRow = sheet.createRow(1);
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault());
        dateRow.createCell(0).setCellValue("Date: " + sdf.format(new Date()));

        // Empty row
        sheet.createRow(2);

        // Header row
        Row headerRow = sheet.createRow(3);
        String[] headers = {"Barcode", "Article Number", "Article Description", "Quantity"};
        for (int i = 0; i < headers.length; i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(headers[i]);
            cell.setCellStyle(headerStyle);
        }

        // Data rows
        int rowNum = 4;
        for (InventoryItem item : items) {
            Row row = sheet.createRow(rowNum++);

            Cell barcodeCell = row.createCell(0);
            barcodeCell.setCellValue(item.getBarcode());
            barcodeCell.setCellStyle(dataStyle);

            Cell artNumCell = row.createCell(1);
            artNumCell.setCellValue(item.getArticleNumber() != null ? item.getArticleNumber() : "");
            artNumCell.setCellStyle(dataStyle);

            Cell artDescCell = row.createCell(2);
            artDescCell.setCellValue(item.getArticleDescription() != null ? item.getArticleDescription() : "");
            artDescCell.setCellStyle(dataStyle);

            Cell qtyCell = row.createCell(3);
            qtyCell.setCellValue(item.getQuantity());
            qtyCell.setCellStyle(numStyle);
        }

        // Auto-size columns
        for (int i = 0; i < 4; i++) {
            sheet.autoSizeColumn(i);
        }

        // Summary row
        Row summaryRow = sheet.createRow(rowNum + 1);
        summaryRow.createCell(0).setCellValue("Total Lines: " + items.size());
        int totalQty = items.stream().mapToInt(InventoryItem::getQuantity).sum();
        summaryRow.createCell(3).setCellValue("Total: " + totalQty);

        // Save file
        File file = getExportFile(session.getName(), "xlsx");
        try (FileOutputStream fos = new FileOutputStream(file)) {
            workbook.write(fos);
        }
        workbook.close();
        return file;
    }

    /**
     * Export to CSV format for Exact Globe import
     * Exact Globe expects: ArticleCode, Quantity (with optional warehouse/location)
     */
    public File exportToExactGlobe(InventorySession session, List<InventoryItem> items) throws IOException {
        File file = getExportFile(session.getName() + "_ExactGlobe", "csv");
        try (FileWriter writer = new FileWriter(file)) {
            // Exact Globe standard inventory import format
            writer.write("ArticleCode,Description,Barcode,Quantity,Unit\n");
            for (InventoryItem item : items) {
                String artNum = item.getArticleNumber() != null ? item.getArticleNumber() : item.getBarcode();
                String artDesc = item.getArticleDescription() != null ? item.getArticleDescription() : "";
                // Escape commas in description
                if (artDesc.contains(",")) {
                    artDesc = "\"" + artDesc + "\"";
                }
                writer.write(String.format("%s,%s,%s,%d,PC\n",
                        artNum,
                        artDesc,
                        item.getBarcode(),
                        item.getQuantity()));
            }
        }
        return file;
    }

    /**
     * Export to plain CSV
     */
    public File exportToCsv(InventorySession session, List<InventoryItem> items) throws IOException {
        File file = getExportFile(session.getName(), "csv");
        try (FileWriter writer = new FileWriter(file)) {
            writer.write("Barcode,Article Number,Article Description,Quantity\n");
            for (InventoryItem item : items) {
                String artNum = item.getArticleNumber() != null ? item.getArticleNumber() : "";
                String artDesc = item.getArticleDescription() != null ? item.getArticleDescription() : "";
                if (artDesc.contains(",")) artDesc = "\"" + artDesc + "\"";
                writer.write(String.format("%s,%s,%s,%d\n",
                        item.getBarcode(), artNum, artDesc, item.getQuantity()));
            }
        }
        return file;
    }

    public Uri getFileUri(File file) {
        return FileProvider.getUriForFile(
                context,
                context.getPackageName() + ".fileprovider",
                file
        );
    }

    public Intent getShareIntent(File file, String mimeType) {
        Uri uri = getFileUri(file);
        Intent intent = new Intent(Intent.ACTION_SEND);
        intent.setType(mimeType);
        intent.putExtra(Intent.EXTRA_STREAM, uri);
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        return intent;
    }

    public Intent getEmailIntent(File file, String recipient, String sessionName) {
        Uri uri = getFileUri(file);
        String mimeType = file.getName().endsWith(".xlsx")
                ? "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"
                : "text/csv";

        Intent intent = new Intent(Intent.ACTION_SEND);
        intent.setType(mimeType);
        if (recipient != null && !recipient.isEmpty()) {
            intent.putExtra(Intent.EXTRA_EMAIL, new String[]{recipient});
        }
        intent.putExtra(Intent.EXTRA_SUBJECT, "Getra Stock Inventory - " + sessionName);
        intent.putExtra(Intent.EXTRA_TEXT, "Please find the inventory report attached.\n\nSession: " + sessionName);
        intent.putExtra(Intent.EXTRA_STREAM, uri);
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        return intent;
    }

    private File getExportFile(String sessionName, String extension) {
        File dir;
        if (Environment.getExternalStorageState().equals(Environment.MEDIA_MOUNTED)) {
            dir = new File(Environment.getExternalStoragePublicDirectory(
                    Environment.DIRECTORY_DOCUMENTS), EXPORT_DIR);
        } else {
            dir = new File(context.getFilesDir(), EXPORT_DIR);
        }
        if (!dir.exists()) dir.mkdirs();

        String safeName = sessionName.replaceAll("[^a-zA-Z0-9_-]", "_");
        SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd_HHmm", Locale.getDefault());
        String timestamp = sdf.format(new Date());
        return new File(dir, "Getra_" + safeName + "_" + timestamp + "." + extension);
    }
}
