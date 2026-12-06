package com.wifihunter;

import android.Manifest;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.PackageManager;
import android.net.wifi.ScanResult;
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
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class NetworkListActivity extends AppCompatActivity {

    private static final int LOCATION_PERMISSION_REQUEST_CODE = 1001;

    private RecyclerView recyclerView;
    private NetworkAdapter networkAdapter;
    private List<ScanResult> networkList;
    private WifiManager wifiManager;
    private Button refreshButton;
    private ProgressBar progressBar;
    private TextView emptyText;
    private BroadcastReceiver wifiScanReceiver;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_network_list);

        // Initialize views
        recyclerView = findViewById(R.id.networkRecyclerView);
        refreshButton = findViewById(R.id.refreshButton);
        progressBar = findViewById(R.id.progressBar);
        emptyText = findViewById(R.id.emptyText);

        // Setup RecyclerView
        networkList = new ArrayList<>();
        networkAdapter = new NetworkAdapter(networkList, this::onNetworkClick);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(networkAdapter);

        // Get WiFi manager
        wifiManager = (WifiManager) getApplicationContext().getSystemService(WIFI_SERVICE);

        // Register broadcast receiver for scan results
        wifiScanReceiver = new BroadcastReceiver() {
            @Override
            public void onReceive(Context context, Intent intent) {
                if (WifiManager.SCAN_RESULTS_AVAILABLE_ACTION.equals(intent.getAction())) {
                    onScanResults();
                }
            }
        };

        registerReceiver(wifiScanReceiver, new IntentFilter(WifiManager.SCAN_RESULTS_AVAILABLE_ACTION));

        // Set click listener for refresh button
        refreshButton.setOnClickListener(v -> startScan());

        // Start initial scan
        startScan();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (wifiScanReceiver != null) {
            unregisterReceiver(wifiScanReceiver);
        }
    }

    private void startScan() {
        if (checkPermissions()) {
            performScan();
        } else {
            requestPermissions();
        }
    }

    private boolean checkPermissions() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) 
                    != PackageManager.PERMISSION_GRANTED) {
                return false;
            }
        }

        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_WIFI_STATE) 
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
                            Manifest.permission.ACCESS_WIFI_STATE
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
                performScan();
            } else {
                Toast.makeText(this, getString(R.string.permission_required), Toast.LENGTH_LONG).show();
                finish();
            }
        }
    }

    private void performScan() {
        progressBar.setVisibility(View.VISIBLE);
        emptyText.setVisibility(View.GONE);
        refreshButton.setEnabled(false);

        boolean success = wifiManager.startScan();
        if (!success) {
            progressBar.setVisibility(View.GONE);
            refreshButton.setEnabled(true);
            Toast.makeText(this, "خطا در شروع اسکن", Toast.LENGTH_SHORT).show();
        }
    }

    private void onScanResults() {
        progressBar.setVisibility(View.GONE);
        refreshButton.setEnabled(true);

        List<ScanResult> results = wifiManager.getScanResults();
        networkList.clear();
        if (results != null) {
            networkList.addAll(results);
        }

        if (networkList.isEmpty()) {
            emptyText.setVisibility(View.VISIBLE);
            recyclerView.setVisibility(View.GONE);
        } else {
            emptyText.setVisibility(View.GONE);
            recyclerView.setVisibility(View.VISIBLE);
        }

        networkAdapter.notifyDataSetChanged();
        Toast.makeText(this, getString(R.string.scan_complete), Toast.LENGTH_SHORT).show();
    }

    private void onNetworkClick(ScanResult network) {
        Intent intent = new Intent(NetworkListActivity.this, NetworkDetailActivity.class);
        intent.putExtra("network_ssid", network.SSID);
        intent.putExtra("network_bssid", network.BSSID);
        intent.putExtra("network_capabilities", network.capabilities);
        intent.putExtra("network_level", network.level);
        intent.putExtra("network_frequency", network.frequency);
        intent.putExtra("network_timestamp", network.timestamp);
        startActivity(intent);
    }
}
