package com.wifihunter;

import android.content.Context;
import android.content.SharedPreferences;

public class PermissionManager {
    private static final String PREFS = "wifihunter_perms";
    private final SharedPreferences prefs;

    public PermissionManager(Context context) {
        prefs = context.getApplicationContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    public boolean isTrusted(String scriptName) {
        return prefs.getBoolean("trusted_" + scriptName, false);
    }

    public void setTrusted(String scriptName, boolean trusted) {
        prefs.edit().putBoolean("trusted_" + scriptName, trusted).apply();
    }

    public boolean isBlocked(String scriptName) {
        return prefs.getBoolean("blocked_" + scriptName, false);
    }

    public void setBlocked(String scriptName, boolean blocked) {
        prefs.edit().putBoolean("blocked_" + scriptName, blocked).apply();
    }
}
