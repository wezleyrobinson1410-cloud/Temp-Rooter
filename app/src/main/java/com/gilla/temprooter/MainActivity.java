```java
package com.parrotx2.temprooter;

import android.app.Activity;
import android.os.Build;
import android.os.Bundle;
import android.os.StatFs;
import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.io.File;
import java.util.Locale;

public class MainActivity extends Activity {

    private LinearLayout content;
    private LinearLayout root;
    private TextView status;
    private TextView logs;
    private final StringBuilder logText = new StringBuilder();

    private final int bg = Color.rgb(8, 10, 12);
    private final int card = Color.rgb(20, 24, 27);
    private final int green = Color.rgb(0, 255, 120);
    private final int white = Color.WHITE;
    private final int muted = Color.rgb(160, 170, 165);

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        log("App started");
        showDashboard();
    }

    private void setup(String title) {
        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(22, 20, 22, 20);
        root.setBackgroundColor(bg);

        TextView brand = new TextView(this);
        brand.setText("PARROTX2  /  TEMP ROOT");
        brand.setTextColor(green);
        brand.setTextSize(23);
        brand.setTypeface(Typeface.DEFAULT_BOLD);
        root.addView(brand);

        TextView heading = new TextView(this);
        heading.setText(title);
        heading.setTextColor(white);
        heading.setTextSize(19);
        heading.setPadding(0, 16, 0, 12);
        root.addView(heading);

        ScrollView scroll = new ScrollView(this);
        content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        scroll.addView(content);
        root.addView(scroll, new LinearLayout.LayoutParams(
                -1, 0, 1f));

        LinearLayout nav = new LinearLayout(this);
        nav.setOrientation(LinearLayout.HORIZONTAL);

        addNav(nav, "HOME", this::showDashboard);
        addNav(nav, "DEVICE", this::showDevice);
        addNav(nav, "ROOT", this::showRoot);
        addNav(nav, "LOGS", this::showLogs);

        root.addView(nav);
        setContentView(root);
    }

    private void addNav(LinearLayout parent, String text, Runnable action) {
        Button b = new Button(this);
        b.setText(text);
        b.setTextSize(10);
        b.setTextColor(green);
        b.setBackgroundColor(card);
        b.setOnClickListener(v -> action.run());
        parent.addView(b, new LinearLayout.LayoutParams(0, 55, 1f));
    }

    private void addCard(String title, String body) {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(16, 14, 16, 14);
        box.setBackgroundColor(card);

        LinearLayout.LayoutParams params =
                new LinearLayout.LayoutParams(-1, -2);
        params.setMargins(0, 0, 0, 12);

        TextView h = new TextView(this);
        h.setText(title);
        h.setTextColor(green);
        h.setTextSize(17);
        h.setTypeface(Typeface.DEFAULT_BOLD);
        box.addView(h);

        TextView bodyView = new TextView(this);
        bodyView.setText(body);
        bodyView.setTextColor(white);
        bodyView.setTextSize(14);
        bodyView.setPadding(0, 8, 0, 0);
        box.addView(bodyView);

        content.addView(box, params);
    }

    private void addButton(String label, Runnable action) {
        Button b = new Button(this);
        b.setText(label);
        b.setTextColor(green);
        b.setBackgroundColor(card);
        b.setOnClickListener(v -> action.run());

        LinearLayout.LayoutParams p =
                new LinearLayout.LayoutParams(-1, -2);
        p.setMargins(0, 0, 0, 10);
        content.addView(b, p);
    }

    private void showDashboard() {
        setup("Dashboard");

        addCard("ROOT STATUS",
                "NOT VERIFIED\nThis app has not obtained root access.");

        addCard("TEMP ROOT",
                "UNAVAILABLE\nNo verified compatible root method is configured.");

        addCard("DEVICE",
                Build.MANUFACTURER + " " + Build.MODEL +
                "\nAndroid: " + Build.VERSION.RELEASE +
                "\nSDK: " + Build.VERSION.SDK_INT);

        addCard("CONNECTION",
                "ADB connection: Not checked\nPairing: Not implemented");

        addButton("Refresh device info", () -> {
            log("Device information refreshed");
            showDashboard();
        });

        addButton("Check root status", this::showRoot);
    }

    private void showDevice() {
        setup("Device Information");

        File data = getFilesDir();
        StatFs fs = new StatFs(data.getAbsolutePath());
        long free = fs.getAvailableBytes() / (1024 * 1024);
        long total = fs.getTotalBytes() / (1024 * 1024);

        addCard("HARDWARE",
                "Manufacturer: " + Build.MANUFACTURER +
                "\nModel: " + Build.MODEL +
                "\nDevice: " + Build.DEVICE +
                "\nProduct: " + Build.PRODUCT +
                "\nHardware: " + Build.HARDWARE);

        addCard("SYSTEM",
                "Android: " + Build.VERSION.RELEASE +
                "\nSDK: " + Build.VERSION.SDK_INT +
                "\nBuild ID: " + Build.DISPLAY +
                "\nFingerprint:\n" + Build.FINGERPRINT);

        addCard("APP STORAGE",
                "Available: " + free + " MB\nTotal: " + total +
                " MB\nThis is app-accessible storage, not total headset storage.");

        addCard("ROOT CHECK LIMITATION",
                "Device information does not prove root access. A device build fingerprint alone cannot verify compatibility with a root method.");
    }

    private void showRoot() {
        setup("Root Status");

        boolean suFound = false;
        String[] paths = {
                "/system/bin/su",
                "/system/xbin/su",
                "/sbin/su",
                "/system/bin/.ext/.su"
        };

        for (String path : paths) {
            if (new File(path).exists()) {
                suFound = true;
                break;
            }
        }

        addCard("RESULT",
                suFound
                ? "Possible su binary detected.\nRoot access is NOT confirmed."
                : "No common su binary found.\nRoot access is NOT confirmed.");

        addCard("TEMP ROOT",
                "UNAVAILABLE\nNo verified root method has been configured for this device.");

        addCard("IMPORTANT",
                "Finding or not finding an su file is not a definitive root test. This app does not run privileged commands or bypass device security.");

        log("Root status check: " +
                (suFound ? "possible su file detected" : "no common su file found"));
    }

    private void showLogs() {
        setup("Operation Logs");

        TextView output = new TextView(this);
        output.setTextColor(white);
        output.setTextSize(13);
        output.setText(logText.length() == 0 ? "No logs yet." : logText.toString());
        content.addView(output);

        addButton("Refresh logs", this::showLogs);

        addButton("Clear logs", () -> {
            logText.setLength(0);
            log("Logs cleared");
            showLogs();
        });
    }

    private void log(String message) {
        String time = new java.text.SimpleDateFormat(
                "HH:mm:ss", Locale.US).format(new java.util.Date());

        logText.append("[")
                .append(time)
                .append("] ")
                .append(message)
                .append("\n");
    }
}
```
