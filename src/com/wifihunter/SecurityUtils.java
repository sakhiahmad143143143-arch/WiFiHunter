package com.wifihunter;

import android.net.wifi.ScanResult;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Pure Java helpers describing a scanned Wi-Fi network.
 *
 * <p>The class has no Android UI dependencies so it can be unit-tested on the
 * JVM and reused by both the network list and the network detail screens.</p>
 */
public final class SecurityUtils {

    private SecurityUtils() {
        // Utility class - no instances.
    }

    /** Internal security type such as WPA2, WEP or OPEN. */
    public static String getSecurityType(ScanResult network) {
        if (network == null) {
            return "UNKNOWN";
        }
        String caps = network.capabilities == null ? "" : network.capabilities;

        if (caps.contains("WPA3")) {
            return "WPA3";
        }
        if (caps.contains("WPA2")) {
            return "WPA2";
        }
        if (caps.contains("WPA")) {
            return "WPA";
        }
        if (caps.contains("WEP")) {
            return "WEP";
        }
        if (caps.contains("OWE")) {
            return "OWE";
        }
        return "OPEN";
    }

    /** Localized label shown in the user interface. */
    public static String getSecurityLabel(ScanResult network) {
        String type = getSecurityType(network);
        boolean persian = Locale.getDefault().getLanguage().startsWith("fa");

        if (persian) {
            switch (type) {
                case "WPA3":
                    return "WPA3";
                case "WPA2":
                    return "WPA2";
                case "WPA":
                    return "WPA";
                case "WEP":
                    return "WEP";
                case "OWE":
                    return "OWE";
                case "OPEN":
                    return "باز (Open)";
                default:
                    return "نامشخص";
            }
        }

        return type;
    }

    /** Signal strength converted to a 0..4 bar count. */
    public static int getSignalBars(int rssi) {
        if (rssi >= -55) {
            return 4;
        }
        if (rssi >= -65) {
            return 3;
        }
        if (rssi >= -75) {
            return 2;
        }
        if (rssi >= -85) {
            return 1;
        }
        return 0;
    }

    /** Short localized description of a signal level. */
    public static String getSignalDescription(int rssi) {
        switch (getSignalBars(rssi)) {
            case 4:
                return String.format(Locale.getDefault(), "عالی (%d dBm)", rssi);
            case 3:
                return String.format(Locale.getDefault(), "خوب (%d dBm)", rssi);
            case 2:
                return String.format(Locale.getDefault(), "متوسط (%d dBm)", rssi);
            case 1:
                return String.format(Locale.getDefault(), "ضعیف (%d dBm)", rssi);
            default:
                return String.format(Locale.getDefault(), "خیلی ضعیف (%d dBm)", rssi);
        }
    }


    /** Band label for the scan result frequency. */
    public static String getFrequencyLabel(int frequencyMhz) {
        if (frequencyMhz <= 0) {
            return "نامشخص";
        }
        if (frequencyMhz <= 2484) {
            return "2.4 GHz";
        }
        if (frequencyMhz >= 5000 && frequencyMhz <= 6000) {
            return "5 GHz";
        }
        return String.format(Locale.US, "%.1f GHz", frequencyMhz / 1000.0);
    }

    /** Wi-Fi channel for common 2.4 GHz frequencies. */
    public static int getChannel(int frequencyMhz) {
        if (frequencyMhz <= 0) {
            return 0;
        }
        if (frequencyMhz == 2484) {
            return 14;
        }
        if (frequencyMhz >= 2412 && frequencyMhz <= 2472) {
            return (frequencyMhz - 2407) / 5;
        }
        if (frequencyMhz >= 5000 && frequencyMhz <= 6000) {
            return (frequencyMhz - 5000) / 5;
        }
        return 0;
    }

    /** Localized channel label. */
    public static String getChannelLabel(int frequencyMhz) {
        int channel = getChannel(frequencyMhz);
        return channel > 0 ? String.valueOf(channel) : "نامشخص";
    }

    /** Security weaknesses detected for a network. */
    public static List<String> findVulnerabilities(ScanResult network) {
        List<String> issues = new ArrayList<>();
        if (network == null) {
            return issues;
        }

        String caps = network.capabilities == null ? "" : network.capabilities;
        String type = getSecurityType(network);

        if ("OPEN".equals(type)) {
            issues.add("شبکه باز - ترافیک رمزگذاری نشده");
        }
        if ("WEP".equals(type)) {
            issues.add("WEP - رمزنگاری ضعیف و قابل شکست");
        }
        if ("WPA".equals(type) && caps.contains("TKIP")) {
            issues.add("WPA/TKIP - پروتکل قدیمی و ضعیف");
        }
        if (caps.contains("WPS")) {
            issues.add("WPS فعال - قابل حمله Brute-force");
        }

        String ssid = network.SSID == null ? "" : network.SSID.toLowerCase(Locale.US);
        if (ssid.startsWith("linksys")
                || ssid.startsWith("dlink")
                || ssid.startsWith("tp-link")
                || ssid.startsWith("netgear")
                || ssid.startsWith("default")
                || ssid.startsWith("androidap")) {
            issues.add("SSID پیش‌فرض - احتمال استفاده از رمز پیش‌فرض");
        }

        if (network.level < -80) {
            issues.add("سیگنال ضعیف - امکان شنود آسان‌تر");
        }

        return issues;
    }
}
