package com.wifihunter;

import android.net.wifi.ScanResult;
import android.net.wifi.WifiManager;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.List;

public class NetworkAuditActivity extends AppCompatActivity {
    private WifiManager wifiManager;
    private ProgressBar progressBar;
    private TextView statusText;
    private TextView resultsText;
    private Button runButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_network_audit);

        wifiManager = (WifiManager) getApplicationContext().getSystemService(WIFI_SERVICE);
        progressBar = findViewById(R.id.progressBar);
        statusText = findViewById(R.id.statusText);
        resultsText = findViewById(R.id.resultsText);
        runButton = findViewById(R.id.runButton);

        runButton.setOnClickListener(v -> runAudit());
    }

    private void runAudit() {
        progressBar.setVisibility(View.VISIBLE);
        statusText.setText("Auditing...");
        resultsText.setText("");
        runButton.setEnabled(false);

        List<ScanResult> results = wifiManager.getScanResults();
        StringBuilder sb = new StringBuilder();
        int count = 0;
        if (results != null) {
            for (ScanResult r : results) {
                count++;
                sb.append("SSID: ").append(r.SSID).append("\n");
                sb.append("Security: ").append(SecurityUtils.getSecurityLabel(r)).append("\n");
                List<String> vulns = SecurityUtils.findVulnerabilities(r);
                if (vulns.isEmpty()) {
                    sb.append("Status: OK\n");
                } else {
                    sb.append("Vulnerabilities:\n");
                    for (String v : vulns) sb.append("  - ").append(v).append("\n");
                }
                sb.append("\n");
            }
        }
        if (count == 0) {
            sb.append("No networks in cache. Run a Wi-Fi scan first.");
        } else {
            sb.insert(0, "Audited " + count + " network(s)\n\n");
        }

        progressBar.setVisibility(View.GONE);
        statusText.setText("Audit complete");
        resultsText.setText(sb.toString());
        runButton.setEnabled(true);
    }
}
