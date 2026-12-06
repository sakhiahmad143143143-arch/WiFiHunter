package com.wifihunter;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class ExecutionHistory {
    private static final String PREFS = "wifihunter_history";
    private static final String KEY = "executions";
    private final SharedPreferences prefs;

    public static class Entry {
        public String scriptName;
        public String networkSsid;
        public long timestamp;
        public String output;
        public boolean success;
        public String riskLevel;
    }

    public ExecutionHistory(Context context) {
        prefs = context.getApplicationContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    public void add(Entry e) {
        try {
            JSONArray arr = new JSONArray(prefs.getString(KEY, "[]"));
            JSONObject o = new JSONObject();
            o.put("script", e.scriptName);
            o.put("network", e.networkSsid);
            o.put("timestamp", e.timestamp);
            o.put("output", e.output);
            o.put("success", e.success);
            o.put("risk", e.riskLevel);
            arr.put(o);
            // keep last 50
            if (arr.length() > 50) {
                JSONArray trimmed = new JSONArray();
                for (int i = arr.length() - 50; i < arr.length(); i++) trimmed.put(arr.get(i));
                arr = trimmed;
            }
            prefs.edit().putString(KEY, arr.toString()).apply();
        } catch (Exception ignored) {}
    }

    public List<Entry> getAll() {
        List<Entry> list = new ArrayList<>();
        try {
            JSONArray arr = new JSONArray(prefs.getString(KEY, "[]"));
            for (int i = 0; i < arr.length(); i++) {
                JSONObject o = arr.getJSONObject(i);
                Entry e = new Entry();
                e.scriptName = o.optString("script");
                e.networkSsid = o.optString("network");
                e.timestamp = o.optLong("timestamp");
                e.output = o.optString("output");
                e.success = o.optBoolean("success");
                e.riskLevel = o.optString("risk");
                list.add(e);
            }
        } catch (Exception ignored) {}
        return list;
    }

    public String formatTimestamp(long ts) {
        return new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).format(new Date(ts));
    }
}
