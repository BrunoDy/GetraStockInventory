package com.getra.stockinventory.utils;

import android.content.Context;
import android.content.SharedPreferences;

public class PreferenceManager {

    private static final String PREF_NAME = "GetraInventoryPrefs";
    private static final String KEY_EMAIL = "email_recipient";
    private static final String KEY_BEEP = "beep_on_scan";
    private static final String KEY_VIBRATE = "vibrate_on_scan";
    private static final String KEY_SCAN_MODE = "scan_mode"; // camera or bluetooth
    private static final String KEY_ACTIVE_SESSION = "active_session_id";
    private static final String KEY_EXACT_GLOBE_PATH = "exact_globe_path";

    private final SharedPreferences prefs;

    public PreferenceManager(Context context) {
        prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }

    public String getEmailRecipient() {
        return prefs.getString(KEY_EMAIL, "");
    }

    public void setEmailRecipient(String email) {
        prefs.edit().putString(KEY_EMAIL, email).apply();
    }

    public boolean isBeepEnabled() {
        return prefs.getBoolean(KEY_BEEP, true);
    }

    public void setBeepEnabled(boolean enabled) {
        prefs.edit().putBoolean(KEY_BEEP, enabled).apply();
    }

    public boolean isVibrateEnabled() {
        return prefs.getBoolean(KEY_VIBRATE, true);
    }

    public void setVibrateEnabled(boolean enabled) {
        prefs.edit().putBoolean(KEY_VIBRATE, enabled).apply();
    }

    public String getScanMode() {
        return prefs.getString(KEY_SCAN_MODE, "camera");
    }

    public void setScanMode(String mode) {
        prefs.edit().putString(KEY_SCAN_MODE, mode).apply();
    }

    public long getActiveSessionId() {
        return prefs.getLong(KEY_ACTIVE_SESSION, -1);
    }

    public void setActiveSessionId(long id) {
        prefs.edit().putLong(KEY_ACTIVE_SESSION, id).apply();
    }

    public String getExactGlobePath() {
        return prefs.getString(KEY_EXACT_GLOBE_PATH, "");
    }

    public void setExactGlobePath(String path) {
        prefs.edit().putString(KEY_EXACT_GLOBE_PATH, path).apply();
    }
}
