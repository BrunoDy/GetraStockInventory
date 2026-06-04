package com.getra.stockinventory.activities;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Switch;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.getra.stockinventory.R;
import com.getra.stockinventory.utils.PreferenceManager;

public class SettingsActivity extends AppCompatActivity {

    private PreferenceManager prefs;
    private EditText etEmail, etExactGlobePath;
    private Switch swBeep, swVibrate;
    private Button btnSave;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        setSupportActionBar(findViewById(R.id.toolbar));
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Settings");
        }

        prefs = new PreferenceManager(this);

        etEmail = findViewById(R.id.et_email_recipient);
        etExactGlobePath = findViewById(R.id.et_exact_globe_path);
        swBeep = findViewById(R.id.sw_beep);
        swVibrate = findViewById(R.id.sw_vibrate);
        btnSave = findViewById(R.id.btn_save_settings);

        // Load current settings
        etEmail.setText(prefs.getEmailRecipient());
        etExactGlobePath.setText(prefs.getExactGlobePath());
        swBeep.setChecked(prefs.isBeepEnabled());
        swVibrate.setChecked(prefs.isVibrateEnabled());

        btnSave.setOnClickListener(v -> saveSettings());
    }

    private void saveSettings() {
        prefs.setEmailRecipient(etEmail.getText().toString().trim());
        prefs.setExactGlobePath(etExactGlobePath.getText().toString().trim());
        prefs.setBeepEnabled(swBeep.isChecked());
        prefs.setVibrateEnabled(swVibrate.isChecked());
        Toast.makeText(this, "Settings saved", Toast.LENGTH_SHORT).show();
        finish();
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
