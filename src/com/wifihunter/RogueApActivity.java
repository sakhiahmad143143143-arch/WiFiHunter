package com.wifihunter;

import android.net.wifi.ScanResult;
import android.net.wifi.WifiManager;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class RogueApActivity extends AppCompatActivity {
    private WifiManager wifiManager;
    private ProgressBar progressBar;
    private TextView statusText;
    private TextView resultsText;
    private Button runButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_simple_module);
        ((TextView) findViewById(R.id.titleText)).setText(R.string.mod_rogue_ap);

        wifiManager = (WifiManager) getApplicationContext().getSystemService(WIFI_SERVICE);
        progressBar = findViewById(R.id.progressBar);
        statusText = findViewById(R.id.statusText);
        resultsText = findViewById(R.id.resultsText);
        runButton = findViewById(R.id.runButton);

        runButton.setOnClickListener(v -> run());
    }

    private void run() {
        progressBar.setVisibility(View.VISIBLE);
        statusText.setText("Detecting rogue APs...");
        resultsText.setText("");
        runButton.setEnabled(false);

        List<ScanResult> results = wifiManager.getScanResults();
        Map<String, Integer> ssidCount = new HashMap<>();
        if (results != null) {
            for (ScanResult r : results) {
                ssidCount.put(r.SSID, ssidCount.getOrDefault(r.SSID, 0) + 1);
            }
        }

        StringBuilder sb = new StringBuilder();
        int rogue = 0;
        if (results != null) {
            for (Map.Entry<String, Integer> e : ssidCount.entrySet()) {
                if (e.getValue() > 1) {
                    rogue++;
                    sb.append("SSID: ").append(e.getKey()).append(" (").append(e.getValue()).append(" BSSIDs)\n");
                    for (ScanResult r : results) {
                        if (r.SSID.equals(e.getKey())) {
                            sb.append("  BSSID: ").append(r.BSSID).append(" Signal: ").append(r.level).append("dBm\n");
                        }
                    }
                    sb.append("  -> Possible rogue/evil-twin AP\n\n");
                }
            }
        }
        if (rogue == 0) {
            sb.append("No duplicate SSIDs detected. No obvious rogue APs.\n");
        } else {
            sb.insert(0, "Potential rogue AP groups: " + rogue + "\n\n");
        }

        progressBar.setVisibility(View.GONE);
        statusText.setText("Detection complete");
        resultsText.setText(sb.toString());
        runButton.setEnabled(true);
    }
}
