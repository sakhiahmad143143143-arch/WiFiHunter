package com.wifihunter;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class PasswordStrengthActivity extends AppCompatActivity {
    private EditText passwordInput;
    private Button analyzeButton;
    private ProgressBar progressBar;
    private TextView statusText;
    private TextView resultsText;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_password_strength);

        passwordInput = findViewById(R.id.passwordInput);
        analyzeButton = findViewById(R.id.analyzeButton);
        progressBar = findViewById(R.id.progressBar);
        statusText = findViewById(R.id.statusText);
        resultsText = findViewById(R.id.resultsText);

        analyzeButton.setOnClickListener(v -> analyze());
    }

    private void analyze() {
        String pwd = passwordInput.getText().toString();
        progressBar.setVisibility(View.VISIBLE);
        statusText.setText("Analyzing...");
        resultsText.setText("");

        StringBuilder sb = new StringBuilder();
        int score = 0;
        if (pwd.length() >= 8) score += 20;
        if (pwd.length() >= 12) score += 10;
        if (pwd.matches(".*[A-Z].*")) score += 15;
        if (pwd.matches(".*[a-z].*")) score += 15;
        if (pwd.matches(".*[0-9].*")) score += 15;
        if (pwd.matches(".*[!@#$%^&*()_+\\-=\\[\\]{};':\"\\\\|,.<>/?].*")) score += 25;

        sb.append("Length: ").append(pwd.length()).append("\n");
        sb.append("Score: ").append(score).append("/100\n");
        if (score < 40) sb.append("Strength: Weak\n");
        else if (score < 70) sb.append("Strength: Moderate\n");
        else sb.append("Strength: Strong\n");

        sb.append("\nTips:\n");
        if (pwd.length() < 12) sb.append("- Use at least 12 characters\n");
        if (!pwd.matches(".*[A-Z].*")) sb.append("- Add uppercase letters\n");
        if (!pwd.matches(".*[0-9].*")) sb.append("- Add numbers\n");
        if (!pwd.matches(".*[!@#$%^&*()_+\\-=\\[\\]{};':\"\\\\|,.<>/?].*")) sb.append("- Add special characters\n");

        progressBar.setVisibility(View.GONE);
        statusText.setText("Analysis complete");
        resultsText.setText(sb.toString());
    }
}
