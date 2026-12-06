package com.wifihunter;

import android.content.Context;
import android.content.SharedPreferences;

public class FullAccessLabMode {
    private static final String PREFS = "wifihunter_fullaccess";
    private final SharedPreferences prefs;

    public FullAccessLabMode(Context context) {
        prefs = context.getApplicationContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    public boolean isEnabled() {
        return prefs.getBoolean("full_access", false);
    }

    public void setEnabled(boolean enabled) {
        prefs.edit().putBoolean("full_access", enabled).apply();
    }
}
