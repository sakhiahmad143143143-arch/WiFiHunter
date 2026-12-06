package com.wifihunter;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.net.InetSocketAddress;
import java.net.Socket;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class PortScannerActivity extends AppCompatActivity {
    private EditText ipInput;
    private Button scanButton;
    private ProgressBar progressBar;
    private TextView statusText;
    private TextView resultsText;

    private final int[] commonPorts = {21,22,23,25,53,80,110,139,143,443,445,3306,3389,8080,8443};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_port_scanner);

        ipInput = findViewById(R.id.ipInput);
        scanButton = findViewById(R.id.scanButton);
        progressBar = findViewById(R.id.progressBar);
        statusText = findViewById(R.id.statusText);
        resultsText = findViewById(R.id.resultsText);

        scanButton.setOnClickListener(v -> scan());
    }

    private void scan() {
        String ip = ipInput.getText().toString().trim();
        if (ip.isEmpty()) {
            statusText.setText("Enter an IP address");
            return;
        }
        progressBar.setVisibility(View.VISIBLE);
        statusText.setText("Scanning ports...");
        resultsText.setText("");
        scanButton.setEnabled(false);

        ExecutorService exec = Executors.newSingleThreadExecutor();
        exec.execute(() -> {
            StringBuilder sb = new StringBuilder();
            sb.append("Port scan for ").append(ip).append("\n\n");
            for (int port : commonPorts) {
                try (Socket s = new Socket()) {
                    s.connect(new InetSocketAddress(ip, port), 500);
                    sb.append("Port ").append(port).append(": OPEN\n");
                } catch (Exception e) {
                    sb.append("Port ").append(port).append(": closed\n");
                }
            }
            runOnUiThread(() -> {
                progressBar.setVisibility(View.GONE);
                statusText.setText("Scan complete");
                resultsText.setText(sb.toString());
                scanButton.setEnabled(true);
            });
        });
    }
}
