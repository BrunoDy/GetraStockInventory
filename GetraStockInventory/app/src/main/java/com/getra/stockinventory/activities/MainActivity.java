package com.getra.stockinventory.activities;

import android.Manifest;
import android.app.AlertDialog;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.media.AudioManager;
import android.media.ToneGenerator;
import android.net.Uri;
import android.os.Bundle;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.getra.stockinventory.R;
import com.getra.stockinventory.adapters.InventoryAdapter;
import com.getra.stockinventory.database.AppDatabase;
import com.getra.stockinventory.models.ArticleRecord;
import com.getra.stockinventory.models.InventoryItem;
import com.getra.stockinventory.models.InventorySession;
import com.getra.stockinventory.utils.ExportManager;
import com.getra.stockinventory.utils.PreferenceManager;
import com.journeyapps.barcodescanner.ScanContract;
import com.journeyapps.barcodescanner.ScanIntentResult;
import com.journeyapps.barcodescanner.ScanOptions;

import java.io.File;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MainActivity extends AppCompatActivity implements InventoryAdapter.OnItemActionListener {

    private static final int REQUEST_CAMERA = 100;
    private static final int REQUEST_PICK_DATABASE = 200;

    private AppDatabase db;
    private PreferenceManager prefs;
    private ExportManager exportManager;
    private ExecutorService executor = Executors.newSingleThreadExecutor();

    private InventoryAdapter adapter;
    private RecyclerView recyclerView;
    private TextView tvSessionName, tvItemCount, tvTotalQty, tvStatus, tvDbStatus;
    private EditText etManualBarcode;
    private Button btnScanCamera, btnComplete, btnNewSession;
    private long currentSessionId = -1;
    private InventorySession currentSession;

    // ZXing camera scanner launcher
    private final androidx.activity.result.ActivityResultLauncher<ScanOptions> barcodeLauncher =
            registerForActivityResult(new ScanContract(), this::onBarcodeScanned);

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        db = AppDatabase.getInstance(this);
        prefs = new PreferenceManager(this);
        exportManager = new ExportManager(this);

        setSupportActionBar(findViewById(R.id.toolbar));

        initViews();
        loadOrCreateSession();
    }

    private void initViews() {
        tvSessionName = findViewById(R.id.tv_session_name);
        tvItemCount = findViewById(R.id.tv_item_count);
        tvTotalQty = findViewById(R.id.tv_total_qty);
        tvStatus = findViewById(R.id.tv_status);
        tvDbStatus = findViewById(R.id.tv_db_status);
        etManualBarcode = findViewById(R.id.et_manual_barcode);
        btnScanCamera = findViewById(R.id.btn_scan_camera);
        btnComplete = findViewById(R.id.btn_complete);
        btnNewSession = findViewById(R.id.btn_new_session);
        recyclerView = findViewById(R.id.recycler_inventory);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new InventoryAdapter(this, this);
        recyclerView.setAdapter(adapter);

        btnScanCamera.setOnClickListener(v -> startCameraScan());

        btnComplete.setOnClickListener(v -> showCompleteDialog());

        btnNewSession.setOnClickListener(v -> showNewSessionDialog());

        // Manual barcode entry (also handles Bluetooth scanner input which comes as keyboard)
        etManualBarcode.setOnEditorActionListener((v, actionId, event) -> {
            String code = etManualBarcode.getText().toString().trim();
            if (!code.isEmpty()) {
                processBarcode(code);
                etManualBarcode.setText("");
            }
            return true;
        });

        // Support Bluetooth scanner: scanners send barcode + Enter key
        etManualBarcode.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int a, int b, int c) {}
            @Override public void afterTextChanged(Editable s) {}
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                // Bluetooth scanners typically append \n
                String text = s.toString();
                if (text.endsWith("\n") || text.endsWith("\r")) {
                    String code = text.trim();
                    if (!code.isEmpty()) {
                        processBarcode(code);
                        etManualBarcode.setText("");
                    }
                }
            }
        });

        updateDbStatus();
    }

    private void loadOrCreateSession() {
        executor.execute(() -> {
            long savedId = prefs.getActiveSessionId();
            if (savedId != -1) {
                InventorySession s = db.inventorySessionDao().getById(savedId);
                if (s != null && !s.isCompleted()) {
                    currentSession = s;
                    currentSessionId = s.getId();
                } else {
                    createNewSession(generateSessionName());
                }
            } else {
                createNewSession(generateSessionName());
            }
            runOnUiThread(this::refreshInventoryList);
        });
    }

    private void createNewSession(String name) {
        InventorySession session = new InventorySession(name);
        currentSessionId = db.inventorySessionDao().insert(session);
        session.setId(currentSessionId);
        currentSession = session;
        prefs.setActiveSessionId(currentSessionId);
    }

    private String generateSessionName() {
        SimpleDateFormat sdf = new SimpleDateFormat("dd-MM-yyyy HH:mm", Locale.getDefault());
        return "Inventory " + sdf.format(new Date());
    }

    private void startCameraScan() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
                != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.CAMERA}, REQUEST_CAMERA);
            return;
        }
        ScanOptions options = new ScanOptions();
        options.setPrompt("Scan a barcode");
        options.setBeepEnabled(prefs.isBeepEnabled());
        options.setOrientationLocked(false);
        options.setBarcodeImageEnabled(false);
        options.setDesiredBarcodeFormats(
                ScanOptions.EAN_13, ScanOptions.EAN_8, ScanOptions.CODE_128,
                ScanOptions.CODE_39, ScanOptions.QR_CODE, ScanOptions.UPC_A,
                ScanOptions.UPC_E, ScanOptions.DATA_MATRIX, ScanOptions.ITF
        );
        barcodeLauncher.launch(options);
    }

    private void onBarcodeScanned(ScanIntentResult result) {
        if (result.getContents() != null) {
            processBarcode(result.getContents());
        }
    }

    public void processBarcode(String barcode) {
        if (currentSessionId == -1) return;

        executor.execute(() -> {
            // Look up in article database
            ArticleRecord article = db.articleRecordDao().findByBarcode(barcode);

            // Check if already in session
            InventoryItem existing = db.inventoryItemDao()
                    .getItemByBarcodeAndSession(barcode, currentSessionId);

            if (existing != null) {
                db.inventoryItemDao().incrementQuantity(barcode, currentSessionId,
                        System.currentTimeMillis());
            } else {
                InventoryItem newItem = new InventoryItem(
                        barcode,
                        1,
                        article != null ? article.getArticleNumber() : null,
                        article != null ? article.getArticleDescription() : null,
                        currentSessionId
                );
                db.inventoryItemDao().insert(newItem);
            }

            runOnUiThread(() -> {
                feedback();
                String artInfo = article != null
                        ? article.getArticleNumber() + " - " + article.getArticleDescription()
                        : "Unknown article";
                tvStatus.setText("✓ Scanned: " + barcode + "\n" + artInfo);
                tvStatus.setTextColor(getColor(R.color.success_green));
                refreshInventoryList();
            });
        });
    }

    private void refreshInventoryList() {
        if (currentSessionId == -1) return;
        db.inventoryItemDao().getItemsBySession(currentSessionId)
                .observe(this, items -> {
                    adapter.setItems(items);
                    int totalQty = items.stream().mapToInt(InventoryItem::getQuantity).sum();
                    tvItemCount.setText(items.size() + " lines");
                    tvTotalQty.setText("Total: " + totalQty + " pcs");
                    if (currentSession != null) {
                        tvSessionName.setText(currentSession.getName());
                    }
                });
    }

    private void feedback() {
        if (prefs.isBeepEnabled()) {
            try {
                ToneGenerator tg = new ToneGenerator(AudioManager.STREAM_NOTIFICATION, 100);
                tg.startTone(ToneGenerator.TONE_PROP_BEEP, 100);
            } catch (Exception ignored) {}
        }
        if (prefs.isVibrateEnabled()) {
            Vibrator v = (Vibrator) getSystemService(VIBRATOR_SERVICE);
            if (v != null) v.vibrate(VibrationEffect.createOneShot(60, VibrationEffect.DEFAULT_AMPLITUDE));
        }
    }

    private void showCompleteDialog() {
        if (adapter.getItems().isEmpty()) {
            Toast.makeText(this, "No items scanned yet", Toast.LENGTH_SHORT).show();
            return;
        }

        new AlertDialog.Builder(this)
                .setTitle("Complete Inventory")
                .setMessage("Choose what to do with the inventory data:")
                .setPositiveButton("Send by Email", (d, w) -> exportAndEmail())
                .setNeutralButton("Save Locally", (d, w) -> exportAndSave())
                .setNegativeButton("Export to Exact Globe", (d, w) -> exportToExactGlobe())
                .setOnDismissListener(d -> {}) // Allow viewing all 3 options
                .create()
                .show();
    }

    private void showCompleteOptionsDialog() {
        String[] options = {
                "📧  Send by Email",
                "💾  Save Locally (Excel + CSV)",
                "🔗  Export to Exact Globe"
        };

        new AlertDialog.Builder(this)
                .setTitle("Complete Inventory - " + adapter.getItems().size() + " lines")
                .setItems(options, (dialog, which) -> {
                    switch (which) {
                        case 0: exportAndEmail(); break;
                        case 1: exportAndSave(); break;
                        case 2: exportToExactGlobe(); break;
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void exportAndEmail() {
        executor.execute(() -> {
            try {
                List<InventoryItem> items = db.inventoryItemDao()
                        .getItemsBySessionSync(currentSessionId);
                File excelFile = exportManager.exportToExcel(currentSession, items);
                String recipient = prefs.getEmailRecipient();
                Intent intent = exportManager.getEmailIntent(excelFile, recipient,
                        currentSession.getName());

                runOnUiThread(() -> {
                    startActivity(Intent.createChooser(intent, "Send Inventory via..."));
                    markSessionComplete();
                });
            } catch (Exception e) {
                runOnUiThread(() ->
                        Toast.makeText(this, "Export failed: " + e.getMessage(),
                                Toast.LENGTH_LONG).show());
            }
        });
    }

    private void exportAndSave() {
        executor.execute(() -> {
            try {
                List<InventoryItem> items = db.inventoryItemDao()
                        .getItemsBySessionSync(currentSessionId);
                File excelFile = exportManager.exportToExcel(currentSession, items);
                File csvFile = exportManager.exportToCsv(currentSession, items);

                runOnUiThread(() -> {
                    Toast.makeText(this,
                            "Saved!\n" + excelFile.getAbsolutePath(),
                            Toast.LENGTH_LONG).show();
                    markSessionComplete();
                    offerNewSession();
                });
            } catch (Exception e) {
                runOnUiThread(() ->
                        Toast.makeText(this, "Save failed: " + e.getMessage(),
                                Toast.LENGTH_LONG).show());
            }
        });
    }

    private void exportToExactGlobe() {
        executor.execute(() -> {
            try {
                List<InventoryItem> items = db.inventoryItemDao()
                        .getItemsBySessionSync(currentSessionId);
                File csvFile = exportManager.exportToExactGlobe(currentSession, items);
                File excelFile = exportManager.exportToExcel(currentSession, items);

                runOnUiThread(() -> {
                    new AlertDialog.Builder(this)
                            .setTitle("Exact Globe Export Ready")
                            .setMessage("Files saved:\n\n" +
                                    "CSV: " + csvFile.getName() + "\n" +
                                    "Excel: " + excelFile.getName() + "\n\n" +
                                    "Location: Documents/GetraInventory/\n\n" +
                                    "Import this CSV in Exact Globe via:\n" +
                                    "Inventory > Inventory Count > Import")
                            .setPositiveButton("Share File", (d, w) -> {
                                Intent share = exportManager.getShareIntent(csvFile, "text/csv");
                                startActivity(Intent.createChooser(share, "Share Exact Globe file"));
                            })
                            .setNegativeButton("OK", null)
                            .show();
                    markSessionComplete();
                });
            } catch (Exception e) {
                runOnUiThread(() ->
                        Toast.makeText(this, "Export failed: " + e.getMessage(),
                                Toast.LENGTH_LONG).show());
            }
        });
    }

    private void markSessionComplete() {
        if (currentSessionId != -1) {
            executor.execute(() ->
                    db.inventorySessionDao().markCompleted(currentSessionId,
                            System.currentTimeMillis()));
        }
    }

    private void offerNewSession() {
        new AlertDialog.Builder(this)
                .setTitle("Start New Inventory?")
                .setMessage("Start a new inventory session?")
                .setPositiveButton("Yes", (d, w) -> startNewSession())
                .setNegativeButton("No", null)
                .show();
    }

    private void showNewSessionDialog() {
        if (!adapter.getItems().isEmpty()) {
            new AlertDialog.Builder(this)
                    .setTitle("New Session")
                    .setMessage("Current session has " + adapter.getItems().size() +
                            " items. Start a new session? (Current data is saved)")
                    .setPositiveButton("Yes", (d, w) -> startNewSession())
                    .setNegativeButton("Cancel", null)
                    .show();
        } else {
            startNewSession();
        }
    }

    private void startNewSession() {
        executor.execute(() -> {
            createNewSession(generateSessionName());
            runOnUiThread(() -> {
                adapter.setItems(null);
                tvStatus.setText("Ready to scan");
                tvStatus.setTextColor(getColor(R.color.text_secondary));
                refreshInventoryList();
            });
        });
    }

    private void updateDbStatus() {
        executor.execute(() -> {
            int count = db.articleRecordDao().getCount();
            runOnUiThread(() -> {
                if (count > 0) {
                    tvDbStatus.setText("📦 Database: " + count + " articles loaded");
                    tvDbStatus.setTextColor(getColor(R.color.success_green));
                } else {
                    tvDbStatus.setText("⚠ No article database loaded");
                    tvDbStatus.setTextColor(getColor(R.color.warning_orange));
                }
            });
        });
    }

    @Override
    public void onDelete(InventoryItem item) {
        new AlertDialog.Builder(this)
                .setTitle("Delete Item")
                .setMessage("Remove " + item.getBarcode() + " from inventory?")
                .setPositiveButton("Delete", (d, w) -> {
                    executor.execute(() -> db.inventoryItemDao().delete(item));
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    @Override
    public void onEditQuantity(InventoryItem item) {
        EditText input = new EditText(this);
        input.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
        input.setText(String.valueOf(item.getQuantity()));
        input.selectAll();

        new AlertDialog.Builder(this)
                .setTitle("Edit Quantity")
                .setMessage("Barcode: " + item.getBarcode())
                .setView(input)
                .setPositiveButton("Save", (d, w) -> {
                    try {
                        int qty = Integer.parseInt(input.getText().toString().trim());
                        if (qty <= 0) {
                            executor.execute(() -> db.inventoryItemDao().delete(item));
                        } else {
                            executor.execute(() ->
                                    db.inventoryItemDao().updateQuantity(
                                            item.getBarcode(), currentSessionId, qty));
                        }
                    } catch (NumberFormatException e) {
                        Toast.makeText(this, "Invalid number", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_main, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.action_import_db) {
            openFilePicker();
            return true;
        } else if (id == R.id.action_settings) {
            startActivity(new Intent(this, SettingsActivity.class));
            return true;
        } else if (id == R.id.action_history) {
            startActivity(new Intent(this, InventoryDetailActivity.class));
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void openFilePicker() {
        Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
        intent.setType("*/*");
        intent.putExtra(Intent.EXTRA_MIME_TYPES, new String[]{
                "text/csv", "text/comma-separated-values",
                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
                "application/vnd.ms-excel"
        });
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        startActivityForResult(Intent.createChooser(intent, "Select Article Database"), REQUEST_PICK_DATABASE);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQUEST_PICK_DATABASE && resultCode == RESULT_OK && data != null) {
            Uri uri = data.getData();
            startActivity(new Intent(this, DatabaseImportActivity.class)
                    .putExtra("uri", uri.toString()));
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQUEST_CAMERA && grantResults.length > 0
                && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            startCameraScan();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        updateDbStatus();
        // Keep focus on barcode field for Bluetooth scanner
        etManualBarcode.requestFocus();
    }
}
