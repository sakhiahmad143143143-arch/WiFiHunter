package com.wifihunter;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class ScriptSafetyChecker {
    // Only genuinely dangerous patterns that indicate credential theft,
    // data destruction, or unauthorized attacks.
    private static final String[] CRITICAL_PATTERNS = {
        "rm -rf /", "rm -rf /*", "mkfs", "dd if=", "format c:", "del /f /s /q",
        "shutil.rmtree", "os.remove('/", "os.unlink('/",
        "password.*extract", "password.*steal", "credential.*steal",
        "keylog", "keylogger", "phish", "exfiltrate",
        "deauth", "deauthenticate", "aireplay-ng", "aircrack-ng",
        "hydra", "hashcat", "john the ripper",
        "reverse shell", "bind shell", "nc -e", "ncat -e",
        "wget.*|.*sh", "curl.*|.*sh", "eval(base64", "exec(base64"
    };

    private static final String[] HIGH_PATTERNS = {
        "os.system(", "subprocess.call(", "subprocess.Popen(",
        "socket.connect", "socket.bind",
        "requests.post", "urllib.request.urlopen",
        "shutil.copy(", "os.chmod(", "os.chown("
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
                String line = sc.nextLine();
                String lower = line.toLowerCase();
                lineNum++;

                // Skip comments and docstrings
                String trimmed = line.trim();
                if (trimmed.startsWith("#") || trimmed.startsWith("\"\"\"") || trimmed.startsWith("'''")) {
                    continue;
                }

                for (String pat : CRITICAL_PATTERNS) {
                    if (lower.contains(pat.toLowerCase())) {
                        result.warnings.add("Line " + lineNum + ": critical pattern '" + pat + "'");
                        result.safe = false;
                        result.riskLevel = "CRITICAL";
                    }
                }

                if (!result.riskLevel.equals("CRITICAL")) {
                    for (String pat : HIGH_PATTERNS) {
                        if (lower.contains(pat.toLowerCase())) {
                            result.warnings.add("Line " + lineNum + ": high-risk pattern '" + pat + "'");
                            result.safe = false;
                            if (result.riskLevel.equals("LOW")) {
                                result.riskLevel = "HIGH";
                            }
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
            result.safe = true;
            result.riskLevel = "LOW";
        } else if (result.riskLevel.equals("LOW")) {
            result.riskLevel = "MEDIUM";
            result.safe = true; // Medium requires confirmation but not blocked
        }

        return result;
    }
}
