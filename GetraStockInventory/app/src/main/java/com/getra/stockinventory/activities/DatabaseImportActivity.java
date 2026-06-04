package com.getra.stockinventory.activities;

import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.getra.stockinventory.R;
import com.getra.stockinventory.utils.DatabaseImporter;

public class DatabaseImportActivity extends AppCompatActivity {

    private TextView tvFileName, tvStatus;
    private ProgressBar progressBar;
    private Button btnImport, btnCancel;
    private CheckBox cbReplace;
    private Uri fileUri;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_database_import);

        setSupportActionBar(findViewById(R.id.toolbar));
        if (getSupportActionBar() != null) getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        tvFileName = findViewById(R.id.tv_file_name);
        tvStatus = findViewById(R.id.tv_import_status);
        progressBar = findViewById(R.id.progress_import);
        btnImport = findViewById(R.id.btn_start_import);
        btnCancel = findViewById(R.id.btn_cancel_import);
        cbReplace = findViewById(R.id.cb_replace_existing);

        String uriString = getIntent().getStringExtra("uri");
        if (uriString != null) {
            fileUri = Uri.parse(uriString);
            String path = fileUri.getLastPathSegment();
            tvFileName.setText("File: " + (path != null ? path : uriString));
        }

        btnImport.setOnClickListener(v -> startImport());
        btnCancel.setOnClickListener(v -> finish());
    }

    private void startImport() {
        if (fileUri == null) {
            Toast.makeText(this, "No file selected", Toast.LENGTH_SHORT).show();
            return;
        }

        btnImport.setEnabled(false);
        progressBar.setVisibility(View.VISIBLE);
        tvStatus.setText("Importing article database...");

        DatabaseImporter importer = new DatabaseImporter(this);
        importer.importFromUri(fileUri, cbReplace.isChecked(), new DatabaseImporter.ImportCallback() {
            @Override
            public void onSuccess(int count) {
                runOnUiThread(() -> {
                    progressBar.setVisibility(View.GONE);
                    tvStatus.setText("✓ Successfully imported " + count + " articles!");
                    tvStatus.setTextColor(getColor(R.color.success_green));
                    btnImport.setEnabled(true);
                    btnCancel.setText("Done");
                    Toast.makeText(DatabaseImportActivity.this,
                            count + " articles imported", Toast.LENGTH_SHORT).show();
                });
            }

            @Override
            public void onError(String message) {
                runOnUiThread(() -> {
                    progressBar.setVisibility(View.GONE);
                    tvStatus.setText("✗ Error: " + message);
                    tvStatus.setTextColor(getColor(R.color.error_red));
                    btnImport.setEnabled(true);
                });
            }
        });
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
