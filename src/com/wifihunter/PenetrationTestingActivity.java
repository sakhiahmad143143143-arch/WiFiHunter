package com.wifihunter;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

public class PenetrationTestingActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_penetration_testing);

        Button btnWpsAudit = findViewById(R.id.btnWpsAudit);
        Button btnPasswordStrength = findViewById(R.id.btnPasswordStrength);
        Button btnNetworkAudit = findViewById(R.id.btnNetworkAudit);
        Button btnPortScanner = findViewById(R.id.btnPortScanner);
        Button btnDeviceDiscovery = findViewById(R.id.btnDeviceDiscovery);
        Button btnRogueAp = findViewById(R.id.btnRogueAp);
        Button btnVulnReports = findViewById(R.id.btnVulnReports);

        btnWpsAudit.setOnClickListener(v -> startActivity(new Intent(this, WpsAuditActivity.class)));
        btnPasswordStrength.setOnClickListener(v -> startActivity(new Intent(this, PasswordStrengthActivity.class)));
        btnNetworkAudit.setOnClickListener(v -> startActivity(new Intent(this, NetworkAuditActivity.class)));
        btnPortScanner.setOnClickListener(v -> startActivity(new Intent(this, PortScannerActivity.class)));
        btnDeviceDiscovery.setOnClickListener(v -> startActivity(new Intent(this, DeviceDiscoveryActivity.class)));
        btnRogueAp.setOnClickListener(v -> startActivity(new Intent(this, RogueApActivity.class)));
        btnVulnReports.setOnClickListener(v -> startActivity(new Intent(this, VulnerabilityReportActivity.class)));
    }
}
