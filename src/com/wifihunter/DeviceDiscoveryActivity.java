package com.wifihunter;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.InputStreamReader;

public class DeviceDiscoveryActivity extends AppCompatActivity {
    private ProgressBar progressBar;
    private TextView statusText;
    private TextView resultsText;
    private Button runButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_simple_module);
        ((TextView) findViewById(R.id.titleText)).setText(R.string.mod_device_discovery);

        progressBar = findViewById(R.id.progressBar);
        statusText = findViewById(R.id.statusText);
        resultsText = findViewById(R.id.resultsText);
        runButton = findViewById(R.id.runButton);

        runButton.setOnClickListener(v -> run());
    }

    private void run() {
        progressBar.setVisibility(View.VISIBLE);
        statusText.setText("Discovering devices...");
        resultsText.setText("");
        runButton.setEnabled(false);

        StringBuilder sb = new StringBuilder();
        try {
            Process p = Runtime.getRuntime().exec("ip neigh");
            BufferedReader r = new BufferedReader(new InputStreamReader(p.getInputStream()));
            String line;
            while ((line = r.readLine()) != null) {
                sb.append(line).append("\n");
            }
            r.close();
        } catch (Exception e) {
            sb.append("Could not read ARP table: ").append(e.getMessage()).append("\n");
        }

        // Also try /proc/net/arp
        if (sb.length() == 0) {
            try (BufferedReader r = new BufferedReader(new FileReader("/proc/net/arp"))) {
                String line;
                while ((line = r.readLine()) != null) sb.append(line).append("\n");
            } catch (Exception e) {
                sb.append("No ARP data available.\n");
            }
        }

        if (sb.toString().trim().isEmpty()) {
            sb.append("No connected devices found or permission denied.\n");
        }

        progressBar.setVisibility(View.GONE);
        statusText.setText("Discovery complete");
        resultsText.setText(sb.toString());
        runButton.setEnabled(true);
    }
}
