package com.gilla.temprooter;

import android.app.Activity;
import android.os.Bundle;
import android.os.Build;
import android.os.Environment;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.text.format.Formatter;
import android.view.Gravity;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.io.File;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;

public class MainActivity extends Activity {

    private final int BG = Color.rgb(7, 10, 12);
    private final int PANEL = Color.rgb(20, 28, 28);
    private final int GREEN = Color.rgb(65, 255, 140);
    private final int WHITE = Color.WHITE;
    private final int MUTED = Color.rgb(160, 180, 170);
    private final int YELLOW = Color.rgb(255, 205, 70);

    private LinearLayout content;
    private TextView pageTitle;
    private SharedPreferences prefs;
    private final ArrayList<String> logs = new ArrayList<>();

    @Override
    public void onCreate(Bundle state) {
        super.onCreate(state);

        getWindow().setFlags(
            WindowManager.LayoutParams.FLAG_FULLSCREEN,
            WindowManager.LayoutParams.FLAG_FULLSCREEN
        );

        prefs = getSharedPreferences("parrotx2_settings", MODE_PRIVATE);

        addLog("APP START", "INFO", "ParrotX2 Temp Root started");

        showStartup();
    }

    private int dp(int value) {
        return (int) (value *
            getResources().getDisplayMetrics().density + 0.5f);
    }

    private GradientDrawable panelBackground() {
        GradientDrawable d = new GradientDrawable();
        d.setColor(PANEL);
        d.setCornerRadius(dp(14));
        d.setStroke(dp(1), GREEN);
        return d;
    }

    private TextView makeText(
        String value, int size, int color, boolean bold
    ) {
        TextView t = new TextView(this);
        t.setText(value);
        t.setTextSize(size);
        t.setTextColor(color);
        t.setPadding(dp(12), dp(10), dp(12), dp(10));

        if (bold) {
            t.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        }

        return t;
    }

    private Button makeButton(String value, boolean primary) {
        Button b = new Button(this);
        b.setText(value);
        b.setTextSize(14);
        b.setAllCaps(false);
        b.setTextColor(primary ? BG : WHITE);
        b.setMinHeight(dp(50));
        b.setBackground(panelBackground());

        if (primary) {
            GradientDrawable d = new GradientDrawable();
            d.setColor(GREEN);
            d.setCornerRadius(dp(12));
            b.setBackground(d);
        }

        return b;
    }

    private void showStartup() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER);
        root.setBackgroundColor(BG);

        TextView logo = makeText(
            "PARROTX2", 32, GREEN, true
        );
        logo.setGravity(Gravity.CENTER);
        root.addView(logo);

        TextView name = makeText(
            "TEMP ROOT", 22, WHITE, true
        );
        name.setGravity(Gravity.CENTER);
        root.addView(name);

        TextView status = makeText(
            "Initializing device information...",
            15, MUTED, false
        );
        status.setGravity(Gravity.CENTER);
        root.addView(status);

        setContentView(root);

        logo.setAlpha(0.3f);
        logo.animate().alpha(1f).setDuration(700).start();

        root.postDelayed(() -> {
            buildInterface();
            showPage("Dashboard");
        }, 800);
    }

    private void buildInterface() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.HORIZONTAL);
        root.setBackgroundColor(BG);

        LinearLayout sidebar = new LinearLayout(this);
        sidebar.setOrientation(LinearLayout.VERTICAL);
        sidebar.setPadding(dp(8), dp(8), dp(8), dp(8));
        sidebar.setBackgroundColor(Color.rgb(12, 17, 18));

        TextView logo = makeText("PX2", 25, GREEN, true);
        sidebar.addView(logo);

        TextView subtitle = makeText(
            "TEMP ROOT", 12, MUTED, true
        );
        sidebar.addView(subtitle);

        addNavigation(sidebar, "Dashboard");
        addNavigation(sidebar, "Compatibility");
        addNavigation(sidebar, "Device Info");
        addNavigation(sidebar, "Connection");
        addNavigation(sidebar, "Operation Logs");
        addNavigation(sidebar, "Settings");
        addNavigation(sidebar, "About");

        root.addView(
            sidebar,
            new LinearLayout.LayoutParams(dp(150), -1)
        );

        LinearLayout right = new LinearLayout(this);
        right.setOrientation(LinearLayout.VERTICAL);
        right.setPadding(dp(12), dp(8), dp(12), dp(8));

        pageTitle = makeText("Dashboard", 24, WHITE, true);
        right.addView(pageTitle);

        ScrollView scroll = new ScrollView(this);
        content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);

        scroll.addView(content);

        right.addView(
            scroll,
            new LinearLayout.LayoutParams(-1, 0, 1)
        );

        root.addView(
            right,
            new LinearLayout.LayoutParams(0, -1, 1)
        );

        setContentView(root);
    }

    private void addNavigation(
        LinearLayout sidebar, String name
    ) {
        Button b = makeButton(name, false);

        sidebar.addView(
            b,
            new LinearLayout.LayoutParams(-1, dp(48))
        );

        b.setOnClickListener(v -> showPage(name));
    }

    private void addCard(String title, String body) {
        TextView t = makeText(
            title + "\n" + body, 15, WHITE, false
        );

        t.setBackground(panelBackground());

        LinearLayout.LayoutParams lp =
            new LinearLayout.LayoutParams(-1, -2);

        lp.setMargins(0, dp(5), 0, dp(5));

        content.addView(t, lp);
    }

    private void addAction(
        String label, boolean primary, Runnable action
    ) {
        Button b = makeButton(label, primary);

        LinearLayout.LayoutParams lp =
            new LinearLayout.LayoutParams(-1, -2);

        lp.setMargins(0, dp(4), 0, dp(4));

        content.addView(b, lp);

        b.setOnClickListener(v -> action.run());
    }

    private String getDeviceInfo() {
        long available =
            Environment.getDataDirectory().getUsableSpace();

        return "Model: " + Build.MODEL
            + "\nManufacturer: " + Build.MANUFACTURER
            + "\nDevice: " + Build.DEVICE
            + "\nAndroid: " + Build.VERSION.RELEASE
            + "\nSDK: " + Build.VERSION.SDK_INT
            + "\nBuild: " + Build.DISPLAY
            + "\nFingerprint: " + Build.FINGERPRINT
            + "\nAvailable storage: "
            + Formatter.formatFileSize(this, available)
            + "\nADB: Not connected by this app";
    }

    private boolean hasSuIndicator() {
        return new File("/system/bin/su").exists()
            || new File("/system/xbin/su").exists()
            || new File("/sbin/su").exists();
    }

    private void addLog(
        String operation, String status, String message
    ) {
        String timestamp = new SimpleDateFormat(
            "yyyy-MM-dd HH:mm:ss", Locale.US
        ).format(new Date());

        logs.add(
            0, timestamp + " | " + status
            + " | " + operation + " | " + message
        );

        if (logs.size() > 300) {
            logs.remove(logs.size() - 1);
        }
    }

    private String getLogs() {
        StringBuilder result = new StringBuilder();

        for (String log : logs) {
            result.append(log).append("\n");
        }

        return result.length() == 0
            ? "No logs available."
            : result.toString();
    }

    private void copyText(String value) {
        ClipboardManager clipboard =
            (ClipboardManager) getSystemService(
                Context.CLIPBOARD_SERVICE
            );

        clipboard.setPrimaryClip(
            ClipData.newPlainText("ParrotX2", value)
        );

        Toast.makeText(
            this, "Copied", Toast.LENGTH_SHORT
        ).show();
    }

    private void exportLogs() {
        Intent intent = new Intent(Intent.ACTION_SEND);
        intent.setType("text/plain");
        intent.putExtra(Intent.EXTRA_TEXT, getLogs());

        startActivity(
            Intent.createChooser(intent, "Export ParrotX2 logs")
        );
    }

    private void showPage(String page) {
        if (content == null) return;

        content.removeAllViews();
        pageTitle.setText(page);

        switch (page) {
            case "Dashboard":
                addCard(
                    "PARROTX2 TEMP ROOT",
                    "Device utility for Meta Quest"
                );

                addCard(
                    "DEVICE",
                    Build.MODEL + "\nAndroid "
                    + Build.VERSION.RELEASE
                );

                addCard(
                    "ROOT STATUS",
                    "TEMPORARY ROOT UNAVAILABLE\n"
                    + "Compatibility is unknown. "
                    + "No verified root method is configured."
                );

                addAction(
                    "TEMP ROOT  •  UNAVAILABLE",
                    false,
                    () -> Toast.makeText(
                        this,
                        "No verified compatible method is available.",
                        Toast.LENGTH_LONG
                    ).show()
                );

                addAction(
                    "CHECK COMPATIBILITY",
                    true,
                    () -> showPage("Compatibility")
                );

                addAction(
                    "DEVICE INFORMATION",
                    false,
                    () -> showPage("Device Info")
                );

                addAction(
                    "CONNECTION STATUS",
                    false,
                    () -> showPage("Connection")
                );

                addAction(
                    "OPERATION LOGS",
                    false,
                    () -> showPage("Operation Logs")
                );
                break;

            case "Compatibility":
                addCard(
                    "COMPATIBILITY",
                    "Status: UNKNOWN\n"
                    + "Detected build: " + Build.DISPLAY
                    + "\nFingerprint: " + Build.FINGERPRINT
                );

                addCard(
                    "TEMPORARY ROOT UNAVAILABLE",
                    "No verified compatible temporary-root "
                    + "method is configured in this app. "
                    + "The APK does not grant root access."
                );

                addAction(
                    "CHECK BASIC ROOT INDICATORS",
                    true,
                    () -> {
                        boolean found = hasSuIndicator();

                        addLog(
                            "ROOT INDICATOR CHECK",
                            "WARNING",
                            found
                                ? "su file found; root not verified"
                                : "No common su file found; root not verified"
                        );

                        Toast.makeText(
                            this,
                            found
                                ? "Indicator found. Root is NOT verified."
                                : "No indicator found. Root is NOT verified.",
                            Toast.LENGTH_LONG
                        ).show();
                    }
                );
                break;

            case "Device Info":
                addCard(
                    "DEVICE INFORMATION",
                    getDeviceInfo()
                );

                addAction(
                    "COPY DEVICE INFORMATION",
                    true,
                    () -> copyText(getDeviceInfo())
                );
                break;

            case "Connection":
                addCard(
                    "ADB CONNECTION",
                    "Status: NOT CONNECTED\n\n"
                    + "This app does not contain an ADB client, "
                    + "so pairing cannot be performed here yet."
                );

                addCard(
                    "PAIRING REQUIREMENTS",
                    "Wireless ADB requires an authorized ADB "
                    + "client, network address, pairing port, "
                    + "pairing code, and connection port. "
                    + "ADB access does not mean root access."
                );

                addAction(
                    "REFRESH STATUS",
                    true,
                    () -> {
                        addLog(
                            "CONNECTION CHECK",
                            "INFO",
                            "No ADB connection attempted"
                        );

                        showPage("Connection");
                    }
                );
                break;

            case "Operation Logs":
                addCard("OPERATION LOGS", getLogs());

                addAction(
                    "REFRESH LOGS",
                    false,
                    () -> showPage("Operation Logs")
                );

                addAction(
                    "COPY LOGS",
                    false,
                    () -> copyText(getLogs())
                );

                addAction(
                    "EXPORT LOGS",
                    true,
                    this::exportLogs
                );

                addAction(
                    "CLEAR LOGS",
                    false,
                    () -> {
                        logs.clear();
                        addLog(
                            "LOGS CLEARED",
                            "INFO",
                            "Session logs cleared"
                        );
                        showPage("Operation Logs");
                    }
                );
                break;

            case "Settings":
                addCard(
                    "SETTINGS",
                    "App version: 1.0\n"
                    + "Theme: Black and neon green\n"
                    + "Privacy: Device information is not "
                    + "sent anywhere by this prototype."
                );

                addAction(
                    "ANIMATIONS: "
                    + (prefs.getBoolean("animations", true)
                    ? "ON" : "OFF"),
                    false,
                    () -> {
                        boolean next =
                            !prefs.getBoolean("animations", true);

                        prefs.edit()
                            .putBoolean("animations", next)
                            .apply();

                        showPage("Settings");
                    }
                );

                addAction(
                    "RESET PREFERENCES",
                    false,
                    () -> {
                        prefs.edit().clear().apply();
                        showPage("Settings");
                    }
                );
                break;

            case "About":
                addCard(
                    "ABOUT PARROTX2",
                    "ParrotX2 Temp Root\n"
                    + "Version 1.0\n\n"
                    + "This app provides device information "
                    + "and status screens. Temporary root and "
                    + "real ADB pairing are not implemented."
                );
                break;
        }
    }
}
