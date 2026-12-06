package com.wifihunter;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.wifi.WifiManager;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

public class MainActivity extends AppCompatActivity {

    private static final int LOCATION_PERMISSION_REQUEST_CODE = 1001;
    private static final int WIFI_PERMISSION_REQUEST_CODE = 1002;

    private Button scanButton;
    private Button settingsButton;
    private Button pentestButton;
    private Button importButton;
    private Button labModeButton;
    private Button fullAccessButton;
    private EducationalLabMode labMode;
    private FullAccessLabMode fullAccess;
    private ProgressBar progressBar;
    private TextView statusText;
    private WifiManager wifiManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Initialize views
        scanButton = findViewById(R.id.scanButton);
        settingsButton = findViewById(R.id.settingsButton);
        pentestButton = findViewById(R.id.pentestButton);
        importButton = findViewById(R.id.importButton);
        labModeButton = findViewById(R.id.labModeButton);
        fullAccessButton = findViewById(R.id.fullAccessButton);
        labMode = new EducationalLabMode(this);
        fullAccess = new FullAccessLabMode(this);
        updateLabModeButton();
        updateFullAccessButton();
        progressBar = findViewById(R.id.progressBar);
        statusText = findViewById(R.id.statusText);

        // Get WiFi manager
        wifiManager = (WifiManager) getApplicationContext().getSystemService(WIFI_SERVICE);

        // Check if WiFi is enabled
        if (!wifiManager.isWifiEnabled()) {
            Toast.makeText(this, "Wi-Fi غیرفعال است. لطفاً Wi-Fi را فعال کنید.", Toast.LENGTH_LONG).show();
        }

        // Set click listeners
        scanButton.setOnClickListener(v -> {
            if (checkPermissions()) {
                startScan();
            } else {
                requestPermissions();
            }
        });

        settingsButton.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, SettingsActivity.class);
            startActivity(intent);
        });

        pentestButton.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, PenetrationTestingActivity.class);
            startActivity(intent);
        });

        importButton.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, ImportCenterActivity.class);
            startActivity(intent);
        });

        labModeButton.setOnClickListener(v -> {
            labMode.setEnabled(!labMode.isEnabled());
            updateLabModeButton();
        });

        fullAccessButton.setOnClickListener(v -> {
            fullAccess.setEnabled(!fullAccess.isEnabled());
            updateFullAccessButton();
        });
    }

    private boolean checkPermissions() {
        // Check location permission (required for WiFi scanning on Android 6+)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) 
                    != PackageManager.PERMISSION_GRANTED) {
                return false;
            }
        }

        // Check WiFi permissions
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_WIFI_STATE) 
                != PackageManager.PERMISSION_GRANTED) {
            return false;
        }

        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CHANGE_WIFI_STATE) 
                != PackageManager.PERMISSION_GRANTED) {
            return false;
        }

        return true;
    }

    private void requestPermissions() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            ActivityCompat.requestPermissions(this,
                    new String[]{
                            Manifest.permission.ACCESS_FINE_LOCATION,
                            Manifest.permission.ACCESS_COARSE_LOCATION,
                            Manifest.permission.ACCESS_WIFI_STATE,
                            Manifest.permission.CHANGE_WIFI_STATE
                    },
                    LOCATION_PERMISSION_REQUEST_CODE);
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == LOCATION_PERMISSION_REQUEST_CODE) {
            boolean allGranted = true;
            for (int result : grantResults) {
                if (result != PackageManager.PERMISSION_GRANTED) {
                    allGranted = false;
                    break;
                }
            }

            if (allGranted) {
                startScan();
            } else {
                Toast.makeText(this, getString(R.string.permission_required), Toast.LENGTH_LONG).show();
            }
        }
    }

    private void updateLabModeButton() {
        if (labMode.isEnabled()) {
            labModeButton.setText("Educational Lab Mode: ON");
        } else {
            labModeButton.setText("Educational Lab Mode: OFF");
        }
    }

    private void updateFullAccessButton() {
        if (fullAccess.isEnabled()) {
            fullAccessButton.setText("Full Access Lab Mode: ON");
        } else {
            fullAccessButton.setText("Full Access Lab Mode: OFF");
        }
    }

    private void startScan() {
        // Show progress
        scanButton.setEnabled(false);
        settingsButton.setEnabled(false);
        progressBar.setVisibility(View.VISIBLE);
        statusText.setVisibility(View.VISIBLE);
        statusText.setText(getString(R.string.scan_in_progress));

        // Start network list activity
        Intent intent = new Intent(MainActivity.this, NetworkListActivity.class);
        startActivity(intent);
        
        // Hide progress after a short delay
        progressBar.postDelayed(() -> {
            progressBar.setVisibility(View.GONE);
            statusText.setVisibility(View.GONE);
            scanButton.setEnabled(true);
            settingsButton.setEnabled(true);
        }, 1000);
    }
}
