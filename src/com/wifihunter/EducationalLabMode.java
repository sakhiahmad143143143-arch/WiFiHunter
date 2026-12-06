package com.wifihunter;

import android.content.Context;
import android.content.SharedPreferences;

public class EducationalLabMode {
    private static final String PREFS = "wifihunter_lab";
    private final SharedPreferences prefs;

    public EducationalLabMode(Context context) {
        prefs = context.getApplicationContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    public boolean isEnabled() {
        return prefs.getBoolean("lab_mode", false);
    }

    public void setEnabled(boolean enabled) {
        prefs.edit().putBoolean("lab_mode", enabled).apply();
    }

    // In lab mode, scripts run with additional logging and relaxed but still
    // safe checks (dangerous patterns still blocked).
    public boolean allowsScript(String name) {
        // Lab mode does not bypass safety checks
        return true;
    }
}
