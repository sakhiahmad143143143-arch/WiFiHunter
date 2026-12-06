package com.wifihunter;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;

public class GitHubImportActivity extends AppCompatActivity {
    private EditText urlInput;
    private EditText nameInput;
    private Button importButton;
    private ProgressBar progressBar;
    private TextView statusText;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_github_import);

        urlInput = findViewById(R.id.urlInput);
        nameInput = findViewById(R.id.nameInput);
        importButton = findViewById(R.id.importButton);
        progressBar = findViewById(R.id.progressBar);
        statusText = findViewById(R.id.statusText);

        importButton.setOnClickListener(v -> doImport());
    }

    private void doImport() {
        String url = urlInput.getText().toString().trim();
        String name = nameInput.getText().toString().trim();
        if (url.isEmpty()) { statusText.setText("Enter a GitHub raw URL"); return; }
        if (name.isEmpty()) {
            // derive name from URL
            int idx = url.lastIndexOf('/');
            name = (idx >= 0) ? url.substring(idx + 1) : "github_script.py";
        }
        name = name.replaceAll("[^a-zA-Z0-9._-]", "_");

        progressBar.setVisibility(View.VISIBLE);
        statusText.setText("Downloading...");
        importButton.setEnabled(false);

        final String finalName = name;
        new Thread(() -> {
            try {
                HttpURLConnection conn = (HttpURLConnection) new URL(url).openConnection();
                conn.setConnectTimeout(15000);
                conn.setReadTimeout(15000);
                BufferedReader r = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                StringBuilder sb = new StringBuilder();
                String line;
                while ((line = r.readLine()) != null) sb.append(line).append("\n");
                r.close();

                ScriptManager sm = new ScriptManager(this);
                boolean ok = sm.addScript(finalName, sb.toString());
                runOnUiThread(() -> {
                    progressBar.setVisibility(View.GONE);
                    importButton.setEnabled(true);
                    if (ok) {
                        statusText.setText("Imported: " + finalName);
                        Toast.makeText(this, "Imported: " + finalName, Toast.LENGTH_SHORT).show();
                    } else {
                        statusText.setText("Import failed");
                    }
                });
            } catch (Exception e) {
                runOnUiThread(() -> {
                    progressBar.setVisibility(View.GONE);
                    importButton.setEnabled(true);
                    statusText.setText("Error: " + e.getMessage());
                });
            }
        }).start();
    }
}
