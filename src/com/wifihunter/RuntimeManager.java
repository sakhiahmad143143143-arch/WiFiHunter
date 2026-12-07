package com.wifihunter;

import android.content.Context;

import com.chaquo.python.Python;
import com.chaquo.python.android.AndroidPlatform;

public class RuntimeManager {
    private final Context context;
    private static final Object PYTHON_LOCK = new Object();

    public RuntimeManager(Context context) {
        this.context = context.getApplicationContext();
    }

    /**
     * Ensures Chaquopy Python is started exactly once with AndroidPlatform.
     * Must be called before Python.getInstance().
     */
    public void ensurePythonStarted() {
        synchronized (PYTHON_LOCK) {
            if (!Python.isStarted()) {
                Python.start(new AndroidPlatform(context.getApplicationContext()));
            }
        }
    }

    public Python getPython() {
        ensurePythonStarted();
        return Python.getInstance();
    }

    public boolean isPythonAvailable() {
        try {
            ensurePythonStarted();
            Python.getInstance();
            return true;
        } catch (Throwable t) {
            return false;
        }
    }

    public String getPythonVersion() {
        try {
            Python py = getPython();
            return py.getModule("sys").get("version").toString();
        } catch (Throwable t) {
            return "unavailable: " + t.getMessage();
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
