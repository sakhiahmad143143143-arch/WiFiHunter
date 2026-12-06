package com.wifihunter;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

public class ScriptManager {
    private static final String PREFS = "wifihunter_scripts";
    private static final String KEY_LIST = "script_list";
    private final Context context;
    private final File scriptsDir;

    public ScriptManager(Context context) {
        this.context = context.getApplicationContext();
        this.scriptsDir = new File(this.context.getFilesDir(), "scripts");
        if (!scriptsDir.exists()) scriptsDir.mkdirs();
    }

    public File getScriptsDir() { return scriptsDir; }

    public List<String> listScripts() {
        List<String> names = new ArrayList<>();
        try {
            SharedPreferences prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
            String json = prefs.getString(KEY_LIST, "[]");
            JSONArray arr = new JSONArray(json);
            for (int i = 0; i < arr.length(); i++) names.add(arr.getString(i));
        } catch (Exception ignored) {}
        return names;
    }

    public boolean addScript(String name, String content) {
        try {
            File f = new File(scriptsDir, name);
            java.io.FileWriter w = new java.io.FileWriter(f);
            w.write(content);
            w.close();
            List<String> list = listScripts();
            if (!list.contains(name)) {
                list.add(name);
                saveList(list);
            }
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    public boolean deleteScript(String name) {
        File f = new File(scriptsDir, name);
        if (f.exists()) f.delete();
        List<String> list = listScripts();
        list.remove(name);
        saveList(list);
        return true;
    }

    public File getScriptFile(String name) {
        return new File(scriptsDir, name);
    }

    private void saveList(List<String> list) {
        try {
            JSONArray arr = new JSONArray();
            for (String n : list) arr.put(n);
            context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                    .edit().putString(KEY_LIST, arr.toString()).apply();
        } catch (Exception ignored) {}
    }
}
