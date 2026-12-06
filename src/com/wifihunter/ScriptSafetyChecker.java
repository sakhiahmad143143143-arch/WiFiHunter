package com.wifihunter;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class ScriptSafetyChecker {
    private static final String[] DANGEROUS_PATTERNS = {
        "password", "passwd", "credential", "secret", "token", "api_key",
        "deauth", "deauthenticate", "aireplay", "aircrack", "hashcat", "john",
        "rm -rf", "rm -r /", "format", "mkfs", "dd if=", "shutdown", "reboot",
        "curl.*|.*sh", "wget.*|.*sh", "eval(", "exec(", "os.system",
        "subprocess", "socket", "scapy", "pywifi", "wifi.password"
    };

    public static class SafetyResult {
        public boolean safe;
        public List<String> warnings = new ArrayList<>();
        public String riskLevel; // LOW, MEDIUM, HIGH, CRITICAL
    }

    public static SafetyResult check(File scriptFile) {
        SafetyResult result = new SafetyResult();
        result.safe = true;
        result.riskLevel = "LOW";

        if (!scriptFile.exists()) {
            result.safe = false;
            result.warnings.add("File does not exist");
            result.riskLevel = "CRITICAL";
            return result;
        }

        try {
            Scanner sc = new Scanner(scriptFile);
            int lineNum = 0;
            while (sc.hasNextLine()) {
                String line = sc.nextLine().toLowerCase();
                lineNum++;
                for (String pat : DANGEROUS_PATTERNS) {
                    if (line.contains(pat.toLowerCase())) {
                        result.warnings.add("Line " + lineNum + ": contains '" + pat + "'");
                        result.safe = false;
                        if (pat.contains("deauth") || pat.contains("password") || pat.contains("rm -rf") || pat.contains("shutdown")) {
                            result.riskLevel = "CRITICAL";
                        } else if (result.riskLevel.equals("LOW")) {
                            result.riskLevel = "MEDIUM";
                        }
                    }
                }
            }
            sc.close();
        } catch (Exception e) {
            result.safe = false;
            result.warnings.add("Could not read file: " + e.getMessage());
            result.riskLevel = "HIGH";
        }

        if (result.warnings.isEmpty()) {
            result.riskLevel = "LOW";
        } else if (result.riskLevel.equals("LOW")) {
            result.riskLevel = "MEDIUM";
        }
        return result;
    }
}
