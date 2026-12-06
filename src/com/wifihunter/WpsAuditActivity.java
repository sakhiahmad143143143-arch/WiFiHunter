package com.wifihunter;

import android.net.wifi.ScanResult;
import android.net.wifi.WifiManager;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.List;

public class WpsAuditActivity extends AppCompatActivity {
    private WifiManager wifiManager;
    private ProgressBar progressBar;
    private TextView statusText;
    private TextView resultsText;
    private Button runButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_wps_audit);

        wifiManager = (WifiManager) getApplicationContext().getSystemService(WIFI_SERVICE);
        progressBar = findViewById(R.id.progressBar);
        statusText = findViewById(R.id.statusText);
        resultsText = findViewById(R.id.resultsText);
        runButton = findViewById(R.id.runButton);

        runButton.setOnClickListener(v -> runAudit());
    }

    private void runAudit() {
        progressBar.setVisibility(View.VISIBLE);
        statusText.setText("Scanning...");
        resultsText.setText("");
        runButton.setEnabled(false);

        List<ScanResult> results = wifiManager.getScanResults();
        StringBuilder sb = new StringBuilder();
        int wpsCount = 0;
        if (results != null) {
            for (ScanResult r : results) {
                String caps = r.capabilities == null ? "" : r.capabilities;
                if (caps.contains("WPS")) {
                    wpsCount++;
                    sb.append("SSID: ").append(r.SSID).append("\n");
                    sb.append("BSSID: ").append(r.BSSID).append("\n");
                    sb.append("Security: ").append(SecurityUtils.getSecurityLabel(r)).append("\n");
                    sb.append("WPS: ENABLED (potential risk)\n\n");
                }
            }
        }
        if (wpsCount == 0) {
            sb.append("No WPS-enabled networks detected in last scan.\n");
            sb.append("Run a Wi-Fi scan from the main screen first.");
        } else {
            sb.insert(0, "WPS-enabled networks found: " + wpsCount + "\n\n");
        }

        progressBar.setVisibility(View.GONE);
        statusText.setText("Audit complete");
        resultsText.setText(sb.toString());
        runButton.setEnabled(true);
        Toast.makeText(this, "WPS audit complete", Toast.LENGTH_SHORT).show();
    }
}
