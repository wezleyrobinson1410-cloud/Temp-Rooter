```java
package com.parrotx2.temprooter;

import android.app.Activity;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.Bundle;
import android.os.StatFs;
import android.view.Gravity;
import android.widget.Button;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.io.File;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class MainActivity extends Activity {

    private final int BG = Color.rgb(7, 10, 12);
    private final int CARD = Color.rgb(18, 25, 27);
    private final int CARD2 = Color.rgb(27, 37, 39);
    private final int GREEN = Color.rgb(65, 255, 145);
    private final int WHITE = Color.rgb(240, 247, 243);
    private final int GRAY = Color.rgb(160, 177, 168);

    private LinearLayout content;
    private String currentPage = "HOME";
    private final StringBuilder logs = new StringBuilder();

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        getWindow().setStatusBarColor(BG);
        getWindow().setNavigationBarColor(BG);

        addLog("ParrotX2 launched");
        showPage("HOME");
    }

    private int dp(float value) {
        return (int) (value *
                getResources().getDisplayMetrics().density + 0.5f);
    }

    private GradientDrawable background(
            int color, int stroke, int radius) {

        GradientDrawable shape = new GradientDrawable();
        shape.setColor(color);
        shape.setCornerRadius(dp(radius));

        if (stroke != Color.TRANSPARENT) {
            shape.setStroke(dp(1), stroke);
        }

        return shape;
    }

    private TextView text(
            String value, int size, int color, boolean bold) {

        TextView view = new TextView(this);
        view.setText(value);
        view.setTextSize(size);
        view.setTextColor(color);
        view.setGravity(Gravity.CENTER_VERTICAL);

        if (bold) {
            view.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        }

        view.setIncludeFontPadding(true);
        return view;
    }

    private LinearLayout column() {
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        return layout;
    }

    private LinearLayout row() {
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.HORIZONTAL);
        layout.setGravity(Gravity.CENTER_VERTICAL);
        return layout;
    }

    private void showPage(String destination) {
        currentPage = destination;

        LinearLayout outer = column();
        outer.setBackgroundColor(BG);
        outer.setPadding(dp(18), dp(16), dp(18), dp(12));

        LinearLayout branding = row();

        TextView logo = text("PX", 22, BG, true);
        logo.setGravity(Gravity.CENTER);
        logo.setBackground(background(
                GREEN, Color.TRANSPARENT, 14));

        branding.addView(logo,
                new LinearLayout.LayoutParams(dp(50), dp(48)));

        LinearLayout brandLabels = column();

        TextView brand = text("PARROTX2", 21, GREEN, true);
        TextView subtitle = text(
                "TEMP ROOTER  /  DEVICE TOOLKIT",
                10, GRAY, true);

        brandLabels.addView(brand);
        brandLabels.addView(subtitle);

        LinearLayout.LayoutParams brandParams =
                new LinearLayout.LayoutParams(0, -2, 1);

        brandParams.leftMargin = dp(12);
        branding.addView(brandLabels, brandParams);
        outer.addView(branding);

        TextView heading = text(
                pageTitle(destination), 27, WHITE, true);

        heading.setPadding(0, dp(22), 0, dp(4));
        outer.addView(heading);

        TextView description = text(
                pageDescription(destination), 14, GRAY, false);

        description.setPadding(0, 0, 0, dp(16));
        outer.addView(description);

        ScrollView scroll = new ScrollView(this);

        content = column();
        content.setPadding(0, 0, 0, dp(12));
        scroll.addView(content);

        outer.addView(scroll,
                new LinearLayout.LayoutParams(-1, 0, 1));

        HorizontalScrollView navScroll =
                new HorizontalScrollView(this);

        navScroll.setHorizontalScrollBarEnabled(false);

        LinearLayout nav = row();
        nav.setPadding(0, dp(10), 0, 0);

        addNavigation(nav, "HOME");
        addNavigation(nav, "DEVICE");
        addNavigation(nav, "ROOT");
        addNavigation(nav, "LOGS");
        addNavigation(nav, "ABOUT");

        navScroll.addView(nav);
        outer.addView(navScroll);

        setContentView(outer);

        switch (destination) {
            case "DEVICE":
                devicePage();
                break;

            case "ROOT":
                rootPage();
                break;

            case "LOGS":
                logsPage();
                break;

            case "ABOUT":
                aboutPage();
                break;

            default:
                dashboard();
                break;
        }
    }

    private String pageTitle(String page) {
        switch (page) {
            case "DEVICE":
                return "Device details";
            case "ROOT":
                return "Root status";
            case "LOGS":
                return "Activity logs";
            case "ABOUT":
                return "About ParrotX2";
            default:
                return "Dashboard";
        }
    }

    private String pageDescription(String page) {
        switch (page) {
            case "DEVICE":
                return "Live information reported by Android";
            case "ROOT":
                return "Real status checks without fake results";
            case "LOGS":
                return "Review actions performed in this app";
            case "ABOUT":
                return "Your headset companion";
            default:
                return "Your headset overview at a glance";
        }
    }

    private void addNavigation(
            LinearLayout nav, String name) {

        Button button = new Button(this);
        button.setText(name);
        button.setTextSize(11);
        button.setAllCaps(false);

        boolean selected = currentPage.equals(name);

        button.setTextColor(selected ? BG : GREEN);

        button.setBackground(background(
                selected ? GREEN : CARD2,
                Color.TRANSPARENT, 12));

        LinearLayout.LayoutParams params =
                new LinearLayout.LayoutParams(dp(84), dp(46));

        params.setMargins(0, 0, dp(8), 0);
        nav.addView(button, params);

        button.setOnClickListener(v -> showPage(name));
    }

    private void addCard(
            String category,
            String title,
            String description,
            String badge) {

        LinearLayout box = column();

        box.setPadding(dp(17), dp(16), dp(17), dp(16));

        box.setBackground(background(
                CARD, Color.rgb(40, 65, 51), 17));

        LinearLayout.LayoutParams params =
                new LinearLayout.LayoutParams(-1, -2);

        params.setMargins(0, 0, 0, dp(13));
        content.addView(box, params);

        LinearLayout top = row();

        TextView categoryText =
                text(category.toUpperCase(Locale.US),
                        11, GREEN, true);

        top.addView(categoryText,
                new LinearLayout.LayoutParams(0, -2, 1));

        if (badge != null && !badge.isEmpty()) {
            TextView badgeText = text(
                    badge, 10, GRAY, true);

            badgeText.setGravity(Gravity.CENTER);
            badgeText.setPadding(
                    dp(9), dp(6), dp(9), dp(6));

            badgeText.setBackground(background(
                    CARD2, Color.TRANSPARENT, 9));

            top.addView(badgeText);
        }

        box.addView(top);

        TextView heading = text(title, 19, WHITE, true);
        heading.setPadding(0, dp(10), 0, dp(6));
        box.addView(heading);

        TextView body = text(description, 14, GRAY, false);
        body.setLineSpacing(dp(4), 1f);
        box.addView(body);
    }

    private void addAction(String title, Runnable action) {
        Button button = new Button(this);

        button.setText(title);
        button.setTextSize(14);
        button.setAllCaps(false);
        button.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        button.setTextColor(GREEN);

        button.setBackground(background(
                CARD2, Color.rgb(42, 77, 56), 13));

        LinearLayout.LayoutParams params =
                new LinearLayout.LayoutParams(-1, dp(54));

        params.setMargins(0, 0, 0, dp(10));
        content.addView(button, params);

        button.setOnClickListener(v -> action.run());
    }

    private String deviceName() {
        return safe(Build.MANUFACTURER)
                + " " + safe(Build.MODEL);
    }

    private String safe(String value) {
        if (value == null || value.trim().isEmpty()) {
            return "Unknown";
        }

        return value;
    }

    private String appVersion() {
        try {
            return getPackageManager()
                    .getPackageInfo(getPackageName(), 0)
                    .versionName;
        } catch (Exception e) {
            return "Unknown";
        }
    }

    private void dashboard() {
        addCard(
                "System status",
                "TEMP ROOT UNAVAILABLE",
                "No verified compatible root method is configured. "
                        + "The app will not pretend root access is active.",
                "NOT VERIFIED");

        addCard(
                "Headset",
                deviceName(),
                "Android " + safe(Build.VERSION.RELEASE)
                        + "  /  SDK " + Build.VERSION.SDK_INT,
                "DEVICE INFO");

        addCard(
                "Compatibility",
                "Not verified",
                "Device information alone cannot prove that a "
                        + "temporary root method supports this build.",
                "CHECK REQUIRED");

        addCard(
                "Connection",
                "ADB not connected",
                "ADB pairing is not implemented in this version.",
                "NO SESSION");

        addAction("Refresh device information", () -> {
            addLog("Device information refreshed");
            showPage("HOME");
        });

        addAction("View root status", () -> showPage("ROOT"));
    }

    private void devicePage() {
        StatFs storage = new StatFs(
                getFilesDir().getAbsolutePath());

        long available =
                storage.getAvailableBytes() / (1024 * 1024);

        long total =
                storage.getTotalBytes() / (1024 * 1024);

        addCard(
                "Hardware",
                "Device identity",
                "Manufacturer: " + safe(Build.MANUFACTURER)
                        + "\nModel: " + safe(Build.MODEL)
                        + "\nDevice: " + safe(Build.DEVICE)
                        + "\nProduct: " + safe(Build.PRODUCT)
                        + "\nHardware: " + safe(Build.HARDWARE),
                "LIVE");

        addCard(
                "Operating system",
                "Build information",
                "Android: " + safe(Build.VERSION.RELEASE)
                        + "\nSDK: " + Build.VERSION.SDK_INT
                        + "\nBuild ID: " + safe(Build.DISPLAY)
                        + "\nFingerprint:\n"
                        + safe(Build.FINGERPRINT),
                "LIVE");

        addCard(
                "Storage",
                "App storage volume",
                "Available: " + available + " MB"
                        + "\nTotal: " + total + " MB"
                        + "\nThis describes the volume used by the app.",
                "LIVE");

        addCard(
                "Application",
                "ParrotX2 Temp Rooter",
                "Package: " + getPackageName()
                        + "\nVersion: " + appVersion(),
                "APP");

        addAction("Refresh details", () -> {
            addLog("Device details refreshed");
            showPage("DEVICE");
        });
    }

    private void rootPage() {
        boolean found = false;
        String foundPath = "";

        String[] paths = {
                "/system/bin/su",
                "/system/xbin/su",
                "/sbin/su",
                "/system/bin/.ext/.su"
        };

        for (String path : paths) {
            if (new File(path).exists()) {
                found = true;
                foundPath = path;
                break;
            }
        }

        addCard(
                "Root verification",
                found ? "Possible su file detected"
                        : "Root not confirmed",
                found
                        ? "A file exists at " + foundPath
                        + ". This does not prove privileged access."
                        : "No common su binary was found. "
                        + "This does not conclusively prove the "
                        + "device is unrooted.",
                "INFORMATION ONLY");

        addCard(
                "Temporary root",
                "Unavailable",
                "No verified compatible method is configured. "
                        + "No exploit or privileged command was run.",
                "NOT READY");

        addCard(
                "ADB",
                "Separate from root",
                "ADB debugging does not itself grant root privileges. "
                        + "Pairing is not implemented in this build.",
                "NOT CONNECTED");

        addAction("Check status again", () -> {
            addLog("Root status checked");
            showPage("ROOT");
        });
    }

    private void logsPage() {
        addCard(
                "Session history",
                "Local activity log",
                logs.length() == 0
                        ? "No activity recorded yet."
                        : logs.toString(),
                "LOCAL");

        addAction("Copy logs", () -> {
            ClipboardManager clipboard =
                    (ClipboardManager) getSystemService(
                            Context.CLIPBOARD_SERVICE);

            clipboard.setPrimaryClip(
                    ClipData.newPlainText(
                            "ParrotX2 logs", logs.toString()));

            Toast.makeText(
                    this, "Logs copied",
                    Toast.LENGTH_SHORT).show();
        });

        addAction("Share logs", () -> {
            Intent intent = new Intent(Intent.ACTION_SEND);
            intent.setType("text/plain");

            intent.putExtra(
                    Intent.EXTRA_SUBJECT,
                    "ParrotX2 Temp Rooter logs");

            intent.putExtra(
                    Intent.EXTRA_TEXT,
                    logs.toString());

            startActivity(Intent.createChooser(
                    intent, "Share logs"));
        });

        addAction("Clear logs", () -> {
            logs.setLength(0);
            addLog("Logs cleared");
            showPage("LOGS");
        });
    }

    private void aboutPage() {
        addCard(
                "Application",
                "ParrotX2 Temp Rooter",
                "Version " + appVersion()
                        + "\nA device information and status-check "
                        + "interface for compatible Android devices.",
                "ABOUT");

        addCard(
                "Transparency",
                "No fake root results",
                "This build does not contain a root exploit. "
                        + "It reports device information and limited "
                        + "indicators only.",
                "SAFETY");

        addCard(
                "Connection",
                "ADB not integrated",
                "This version does not implement ADB pairing "
                        + "or establish a debugging session.",
                "INFO");

        addAction("Back to dashboard", () -> showPage("HOME"));
    }

    private void addLog(String message) {
        String time = new SimpleDateFormat(
                "HH:mm:ss", Locale.US).format(new Date());

        logs.append("[")
                .append(time)
                .append("] ")
                .append(message)
                .append("\n");
    }
}
```
