package com.wifihunter;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.EditText;
import android.widget.Switch;

import androidx.appcompat.app.AppCompatActivity;

public class SettingsActivity extends AppCompatActivity {

    private static final String PREFS = "wifihunter_settings";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        SharedPreferences preferences = getSharedPreferences(PREFS, MODE_PRIVATE);

        Switch autoScanSwitch = findViewById(R.id.autoScanSwitch);
        Switch showHiddenNetworksSwitch = findViewById(R.id.showHiddenNetworksSwitch);
        Switch autoSaveReportsSwitch = findViewById(R.id.autoSaveReportsSwitch);
        EditText reportPathEditText = findViewById(R.id.reportPathEditText);

        autoScanSwitch.setChecked(preferences.getBoolean("auto_scan", false));
        showHiddenNetworksSwitch.setChecked(preferences.getBoolean("show_hidden", false));
        autoSaveReportsSwitch.setChecked(preferences.getBoolean("auto_save", false));
        reportPathEditText.setText(preferences.getString("report_path",
                "/storage/emulated/0/Download/WiFiHunterReports"));

        autoScanSwitch.setOnCheckedChangeListener((buttonView, isChecked) ->
                preferences.edit().putBoolean("auto_scan", isChecked).apply());
        showHiddenNetworksSwitch.setOnCheckedChangeListener((buttonView, isChecked) ->
                preferences.edit().putBoolean("show_hidden", isChecked).apply());
        autoSaveReportsSwitch.setOnCheckedChangeListener((buttonView, isChecked) ->
                preferences.edit().putBoolean("auto_save", isChecked).apply());
        reportPathEditText.setOnFocusChangeListener((v, hasFocus) -> {
            if (!hasFocus) {
                preferences.edit().putString("report_path", reportPathEditText.getText().toString()).apply();
            }
        });
    }
}
