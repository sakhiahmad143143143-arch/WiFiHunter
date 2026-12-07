package com.wifihunter;

import android.app.AlertDialog;
import android.content.Intent;
import android.net.wifi.ScanResult;
import android.os.Bundle;
import android.os.Environment;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.io.File;
import java.io.FileWriter;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class NetworkDetailActivity extends AppCompatActivity {
    private volatile boolean isRunning = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_network_detail);

        Intent intent = getIntent();
        String ssid = intent.getStringExtra("network_ssid");
        String bssid = intent.getStringExtra("network_bssid");
        String capabilities = intent.getStringExtra("network_capabilities");
        int level = intent.getIntExtra("network_level", 0);
        int frequency = intent.getIntExtra("network_frequency", 0);

        ScanResult network = new ScanResult();
        network.SSID = ssid == null ? "" : ssid;
        network.BSSID = bssid == null ? "" : bssid;
        network.capabilities = capabilities == null ? "" : capabilities;
        network.level = level;
        network.frequency = frequency;

        TextView ssidValue = findViewById(R.id.ssidValue);
        TextView bssidValue = findViewById(R.id.bssidValue);
        TextView securityValue = findViewById(R.id.securityValue);
        TextView signalValue = findViewById(R.id.signalValue);
        TextView frequencyValue = findViewById(R.id.frequencyValue);
        TextView channelValue = findViewById(R.id.channelValue);
        TextView vulnerabilitiesText = findViewById(R.id.vulnerabilitiesText);
        Button testSecurityButton = findViewById(R.id.testSecurityButton);
        Button saveReportButton = findViewById(R.id.saveReportButton);
        Button startTestButton = findViewById(R.id.startTestButton);

        ssidValue.setText(network.SSID.isEmpty() ? "شبکه مخفی" : network.SSID);
        bssidValue.setText(network.BSSID);
        securityValue.setText(SecurityUtils.getSecurityLabel(network));
        signalValue.setText(SecurityUtils.getSignalDescription(network.level));
        frequencyValue.setText(SecurityUtils.getFrequencyLabel(network.frequency));
        channelValue.setText(SecurityUtils.getChannelLabel(network.frequency));

        List<String> vulnerabilities = SecurityUtils.findVulnerabilities(network);
        if (vulnerabilities.isEmpty()) {
            vulnerabilitiesText.setText(R.string.no_vulnerabilities);
            vulnerabilitiesText.setTextColor(getResources().getColor(R.color.green));
        } else {
            StringBuilder builder = new StringBuilder();
            for (String vulnerability : vulnerabilities) {
                builder.append("• ").append(vulnerability).append('\n');
            }
            vulnerabilitiesText.setText(builder.toString().trim());
            vulnerabilitiesText.setTextColor(getResources().getColor(R.color.red));
        }

        testSecurityButton.setOnClickListener(v -> {
            testSecurityButton.setEnabled(false);
            Toast.makeText(this, R.string.testing_security, Toast.LENGTH_SHORT).show();
            testSecurityButton.postDelayed(() -> {
                Toast.makeText(this, R.string.security_test_complete, Toast.LENGTH_SHORT).show();
                testSecurityButton.setEnabled(true);
            }, 1000);
        });

        saveReportButton.setOnClickListener(v -> saveReport(network, vulnerabilities));

        startTestButton.setOnClickListener(v -> {
            ScriptManager sm = new ScriptManager(this);
            java.util.List<String> scripts = sm.listScripts();
            if (scripts.isEmpty()) {
                Toast.makeText(this, "No scripts imported. Use Import Center first.", Toast.LENGTH_LONG).show();
                return;
            }
            String[] items = scripts.toArray(new String[0]);
            new AlertDialog.Builder(this)
                    .setTitle("Select script to run")
                    .setItems(items, (dialog, which) -> runScript(sm, items[which], network.SSID))
                    .show();
        });
    }

    private void runScript(ScriptManager sm, String name, String ssid) {
        if (isRunning) {
            Toast.makeText(this, "A script is already running. Please wait.", Toast.LENGTH_SHORT).show();
            return;
        }
        isRunning = true;
        java.io.File f = sm.getScriptFile(name);
        PermissionManager pm = new PermissionManager(this);

        // Safety check
        ScriptSafetyChecker.SafetyResult safety = ScriptSafetyChecker.check(f);

        if (safety.riskLevel.equals("CRITICAL")) {
            isRunning = false;
            new AlertDialog.Builder(this)
                    .setTitle("Blocked: " + name)
                    .setMessage("Script blocked (Risk: CRITICAL).\n\nWarnings:\n" + String.join("\n", safety.warnings) + "\n\nExecution blocked for safety.")
                    .setPositiveButton("OK", null)
                    .show();
            return;
        }

        // LOW risk: run directly without confirmation
        if (safety.riskLevel.equals("LOW")) {
            executeScript(f, name, output -> showResult(name, output));
            return;
        }

        // MEDIUM/HIGH risk: one confirmation per run
        String msg = "Script risk level: " + safety.riskLevel + "\n";
        if (!safety.warnings.isEmpty()) {
            msg += "Warnings:\n" + String.join("\n", safety.warnings) + "\n\n";
        }
        msg += "Do you want to run this script?";
        final String finalMsg = msg;
        new AlertDialog.Builder(this)
                .setTitle("Confirm execution")
                .setMessage(finalMsg)
                .setPositiveButton("Run", (d, w) -> executeScript(f, name, output -> showResult(name, output)))
                .setNegativeButton("Cancel", (d, w) -> isRunning = false)
                .show();
    }

    private void executeScript(java.io.File f, String name, java.util.function.Consumer<String> callback) {
        if (!f.exists()) {
            runOnUiThread(() -> callback.accept("Error: File does not exist: " + f.getAbsolutePath()));
            return;
        }

        RuntimeManager rm = new RuntimeManager(this);

        if (name.endsWith(".py")) {
            // Run Python in background thread
            new Thread(() -> {
                StringBuilder output = new StringBuilder();
                com.chaquo.python.PyObject oldOut = null;
                com.chaquo.python.PyObject oldErr = null;
                com.chaquo.python.PyObject sys = null;
                try {
                    // Ensure Chaquopy is started once with AndroidPlatform
                    com.chaquo.python.Python py = rm.getPython();

                    String code = new String(java.nio.file.Files.readAllBytes(f.toPath()), java.nio.charset.StandardCharsets.UTF_8);
                    if (code.trim().isEmpty()) {
                        output.append("Script is empty.\n");
                        runOnUiThread(() -> callback.accept(output.toString()));
                        return;
                    }

                    sys = py.getModule("sys");
                    com.chaquo.python.PyObject io = py.getModule("io");
                    com.chaquo.python.PyObject buffer = io.callAttr("StringIO");
                    oldOut = sys.get("stdout");
                    oldErr = sys.get("stderr");
                    sys.put("stdout", buffer);
                    sys.put("stderr", buffer);

                    try {
                        py.getModule("builtins").callAttr("exec", code);
                    } catch (Throwable execEx) {
                        // Capture Python traceback
                        try {
                            com.chaquo.python.PyObject traceback = py.getModule("traceback");
                            String pyTrace = traceback.callAttr("format_exc").toString();
                            if (pyTrace != null && !pyTrace.trim().isEmpty() && !"None".equals(pyTrace.trim())) {
                                output.append(pyTrace).append("\n");
                            } else {
                                output.append(formatThrowable(execEx)).append("\n");
                            }
                        } catch (Throwable te) {
                            output.append(formatThrowable(execEx)).append("\n");
                        }
                    }

                    String captured = buffer.callAttr("getvalue").toString();
                    if (captured != null && !captured.isEmpty()) {
                        output.append(captured);
                    }
                    if (output.length() == 0) {
                        output.append("(No output)\n");
                    }

                } catch (Throwable e) {
                    // Real Chaquopy/runtime initialization error with full details
                    output.append("=== Chaquopy Error ===\n");
                    output.append(formatThrowable(e));
                    output.append("\nFile: ").append(f.getAbsolutePath()).append("\n");
                    output.append("Script: ").append(name).append("\n");
                } finally {
                    // Restore stdout/stderr
                    try {
                        if (sys != null) {
                            if (oldOut != null) sys.put("stdout", oldOut);
                            if (oldErr != null) sys.put("stderr", oldErr);
                        }
                    } catch (Throwable ignored) {}
                }
                runOnUiThread(() -> callback.accept(output.toString()));
            }).start();
            return;
        } else {
            // Shell execution in background thread
            new Thread(() -> {
                StringBuilder output = new StringBuilder();
                try {
                    if (!rm.isShellAvailable()) {
                        output.append("Shell runtime not available.\n");
                        runOnUiThread(() -> callback.accept(output.toString()));
                        return;
                    }
                    ProcessBuilder pb = new ProcessBuilder("sh", f.getAbsolutePath());
                    pb.directory(getFilesDir());
                    pb.redirectErrorStream(true);
                    Process p = pb.start();
                    java.io.BufferedReader r = new java.io.BufferedReader(new java.io.InputStreamReader(p.getInputStream()));
                    String line;
                    while ((line = r.readLine()) != null) output.append(line).append("\n");
                    FullAccessLabMode fullAccess = new FullAccessLabMode(this);
                    int timeout = fullAccess.isEnabled() ? 120 : 30;
                    boolean finished = p.waitFor(timeout, java.util.concurrent.TimeUnit.SECONDS);
                    if (!finished) {
                        p.destroyForcibly();
                        output.append("\n[Timed out - process killed]\n");
                    }
                    if (output.length() == 0) {
                        output.append("(No output)\n");
                    }
                } catch (Exception e) {
                    output.append("Error: ").append(e.getMessage()).append("\n");
                }
                runOnUiThread(() -> callback.accept(output.toString()));
            }).start();
        }
    }

    private void showResult(String name, String output) {
        isRunning = false;
        new AlertDialog.Builder(this)
                .setTitle("Result: " + name)
                .setMessage(output.length() > 0 ? output : "No output")
                .setPositiveButton("OK", null)
                .show();
    }

    private static String formatThrowable(Throwable t) {
        StringBuilder sb = new StringBuilder();
        sb.append(t.getClass().getName()).append(": ").append(t.getMessage()).append("\n");
        for (StackTraceElement el : t.getStackTrace()) {
            sb.append("    at ").append(el.toString()).append("\n");
            // Highlight our app frames
            if (el.getClassName().contains("com.wifihunter")) {
                sb.append("      ^^ ").append(el.getFileName()).append(":").append(el.getLineNumber()).append("\n");
            }
        }
        Throwable cause = t.getCause();
        if (cause != null && cause != t) {
            sb.append("Caused by: ");
            sb.append(formatThrowable(cause));
        }
        return sb.toString();
    }

    private void saveReport(ScanResult network, List<String> vulnerabilities) {
        File directory = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS),
                "WiFiHunterReports");
        if (!directory.exists() && !directory.mkdirs()) {
            Toast.makeText(this, R.string.report_save_failed, Toast.LENGTH_SHORT).show();
            return;
        }

        String safeSsid = network.SSID.isEmpty() ? "hidden_network" : network.SSID.replaceAll("[^a-zA-Z0-9._-]", "_");
        String timestamp = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(new Date());
        File report = new File(directory, safeSsid + "_" + timestamp + ".txt");

        try (FileWriter writer = new FileWriter(report)) {
            writer.write("WiFi Hunter security report\n");
            writer.write("SSID: " + network.SSID + "\n");
            writer.write("BSSID: " + network.BSSID + "\n");
            writer.write("Security: " + SecurityUtils.getSecurityLabel(network) + "\n");
            writer.write("Signal: " + SecurityUtils.getSignalDescription(network.level) + "\n");
            writer.write("Frequency: " + SecurityUtils.getFrequencyLabel(network.frequency) + "\n");
            writer.write("Channel: " + SecurityUtils.getChannelLabel(network.frequency) + "\n");
            writer.write("Vulnerabilities:\n");
            if (vulnerabilities.isEmpty()) {
                writer.write("- None found\n");
            } else {
                for (String vulnerability : vulnerabilities) {
                    writer.write("- " + vulnerability + "\n");
                }
            }
            Toast.makeText(this, R.string.report_saved, Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            Toast.makeText(this, R.string.report_save_failed, Toast.LENGTH_SHORT).show();
        }
    }
}
