package com.wifihunter;

import android.content.Context;

import java.io.File;

public class RuntimeManager {
    private final Context context;

    public RuntimeManager(Context context) {
        this.context = context.getApplicationContext();
    }

    public boolean isPythonAvailable() {
        try {
            com.chaquo.python.Python.getInstance();
            return true;
        } catch (Exception ignored) {}
        try {
            Process p = Runtime.getRuntime().exec("python --version");
            p.waitFor();
            return p.exitValue() == 0;
        } catch (Exception e) {
            return false;
        }
    }

    public String getPythonVersion() {
        try {
            com.chaquo.python.Python py = com.chaquo.python.Python.getInstance();
            return py.getModule("sys").get("version").toString();
        } catch (Exception e) {
            return "unavailable";
        }
    }

    public boolean isShellAvailable() {
        try {
            Process p = Runtime.getRuntime().exec("sh -c echo ok");
            p.waitFor();
            return p.exitValue() == 0;
        } catch (Exception e) {
            return false;
        }
    }

    public String detectType(String name) {
        if (name.endsWith(".py")) return "python";
        if (name.endsWith(".sh")) return "shell";
        if (name.endsWith(".conf") || name.endsWith(".cfg") || name.endsWith(".json") || name.endsWith(".yaml") || name.endsWith(".yml")) return "config";
        return "unknown";
    }

    public String getRuntimeStatus() {
        StringBuilder sb = new StringBuilder();
        sb.append("Python: ").append(isPythonAvailable() ? "available" : "not available (install Termux/Chaquopy)").append("\n");
        sb.append("Shell: ").append(isShellAvailable() ? "available" : "not available").append("\n");
        return sb.toString();
    }
}
