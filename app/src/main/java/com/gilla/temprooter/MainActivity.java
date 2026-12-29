package com.parrotx2.temprooter;

import android.app.Activity;
import android.os.Build;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.View;
import android.view.Gravity;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

public class MainActivity extends Activity {

    private final int BG = Color.rgb(13, 15, 20);
    private final int PANEL = Color.rgb(25, 29, 37);
    private final int ORANGE = Color.rgb(255, 132, 52);
    private final int WHITE = Color.WHITE;
    private final int MUTED = Color.rgb(165, 171, 185);
    private final int GREEN = Color.rgb(90, 220, 145);

    private LinearLayout content;
    private TextView pageTitle;
    private TextView console;
    private TextView connection;
    private TextView rootStatus;
    private EditText pairingCode;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        getWindow().setFlags(
            WindowManager.LayoutParams.FLAG_FULLSCREEN,
            WindowManager.LayoutParams.FLAG_FULLSCREEN
        );

        buildLayout();
        showPage("Dashboard");
    }

    private int dp(int value) {
        return (int)(value *
            getResources().getDisplayMetrics().density + 0.5f);
    }

    private GradientDrawable panel(int color) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(dp(12));
        return d;
    }

    private TextView label(String value, int size, int color) {
        TextView t = new TextView(this);
        t.setText(value);
        t.setTextSize(size);
        t.setTextColor(color);
        t.setPadding(dp(12), dp(10), dp(12), dp(10));
        return t;
    }

    private Button makeButton(String value) {
        Button b = new Button(this);
        b.setText(value);
        b.setTextColor(WHITE);
        b.setAllCaps(false);
        b.setBackgroundTintList(
            android.content.res.ColorStateList.valueOf(ORANGE)
        );

        return b;
    }

    private void buildLayout() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.HORIZONTAL);
        root.setBackgroundColor(BG);

        LinearLayout sidebar = new LinearLayout(this);
        sidebar.setOrientation(LinearLayout.VERTICAL);
        sidebar.setPadding(dp(8), dp(12), dp(8), dp(8));
        sidebar.setBackgroundColor(Color.rgb(19, 21, 27));

        TextView brand = label("PARROTX2", 19, ORANGE);
        brand.setTypeface(null, Typeface.BOLD);
        sidebar.addView(brand);

        addNav(sidebar, "Dashboard");
        addNav(sidebar, "Pairing");
        addNav(sidebar, "Root Status");
        addNav(sidebar, "Terminal");
        addNav(sidebar, "Settings");

        root.addView(sidebar, new LinearLayout.LayoutParams(
            dp(155), -1
        ));

        LinearLayout right = new LinearLayout(this);
        right.setOrientation(LinearLayout.VERTICAL);
        right.setPadding(dp(12), dp(8), dp(12), dp(8));

        pageTitle = label("Dashboard", 23, WHITE);
        pageTitle.setTypeface(null, Typeface.BOLD);
        right.addView(pageTitle);

        ScrollView scroll = new ScrollView(this);

        content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(dp(4), dp(4), dp(4), dp(12));

        scroll.addView(content);

        right.addView(scroll, new LinearLayout.LayoutParams(
            -1, 0, 1
        ));

        root.addView(right, new LinearLayout.LayoutParams(
            0, -1, 1
        ));

        setContentView(root);
    }

    private void addNav(LinearLayout sidebar, String name) {
        Button b = new Button(this);
        b.setText(name);
        b.setAllCaps(false);
        b.setTextColor(WHITE);
        b.setTextSize(12);
        b.setGravity(Gravity.CENTER_VERTICAL);
        b.setBackgroundTintList(
            android.content.res.ColorStateList.valueOf(
                Color.rgb(35, 38, 47)
            )
        );

        LinearLayout.LayoutParams p =
            new LinearLayout.LayoutParams(-1, dp(45));

        p.setMargins(0, dp(4), 0, dp(4));
        sidebar.addView(b, p);

        b.setOnClickListener(v -> showPage(name));
    }

    private void heading(String value) {
        TextView t = label(value, 16, ORANGE);
        t.setTypeface(null, Typeface.BOLD);

        content.addView(t);
    }

    private void addCard(String value) {
        TextView t = label(value, 14, WHITE);
        t.setBackground(panel(PANEL));

        LinearLayout.LayoutParams p =
            new LinearLayout.LayoutParams(-1, -2);

        p.setMargins(0, dp(4), 0, dp(4));
        content.addView(t, p);
    }

    private void showPage(String page) {
        content.removeAllViews();
        pageTitle.setText(page);

        switch (page) {
            case "Dashboard":
                heading("DEVICE INFORMATION");

                addCard(
                    "Model: " + Build.MODEL
                    + "\nManufacturer: " + Build.MANUFACTURER
                    + "\nAndroid: " + Build.VERSION.RELEASE
                    + "\nSDK: " + Build.VERSION.SDK_INT
                    + "\nBuild: " + Build.DISPLAY
                );

                heading("CONNECTION");
                addCard("Wireless ADB: Not connected");

                heading("ROOT STATUS");
                addCard("Root: Not verified");

                Button pair = makeButton("OPEN PAIRING");
                content.addView(pair);
                pair.setOnClickListener(v -> showPage("Pairing"));
                break;

            case "Pairing":
                heading("WIRELESS PAIRING");

                addCard(
                    "Enter the Wi-Fi pairing code shown in "
                    + "the headset's Wireless Debugging settings."
                );

                pairingCode = new EditText(this);
                pairingCode.setSingleLine(true);
                pairingCode.setHint("Wi-Fi pairing code");
                pairingCode.setTextColor(WHITE);
                pairingCode.setHintTextColor(MUTED);
                pairingCode.setBackground(panel(PANEL));
                pairingCode.setPadding(dp(12), dp(8), dp(12), dp(8));

                content.addView(pairingCode);

                Button pairButton = makeButton("PAIR DEVICE");
                content.addView(pairButton);

                connection = label(
                    "STATUS: NOT CONNECTED", 14, MUTED
                );
                content.addView(connection);

                pairButton.setOnClickListener(v -> {
                    if (pairingCode.getText().toString().trim().isEmpty()) {
                        connection.setText("Enter a pairing code first.");
                    } else {
                        connection.setText(
                            "PAIRING NOT IMPLEMENTED\n"
                            + "No ADB connection was made."
                        );
                    }
                });

                addCard(
                    "This prototype does not transmit or store "
                    + "the code. A real ADB implementation also "
                    + "needs connection details and device authorization."
                );
                break;

            case "Root Status":
                heading("ROOT STATUS");

                rootStatus = label(
                    "ROOT: NOT VERIFIED", 15, MUTED
                );
                rootStatus.setBackground(panel(PANEL));
                content.addView(rootStatus);

                Button check = makeButton("CHECK BASIC INDICATORS");
                content.addView(check);

                check.setOnClickListener(v -> {
                    boolean found =
                        new java.io.File("/system/bin/su").exists()
                        || new java.io.File("/system/xbin/su").exists()
                        || new java.io.File("/sbin/su").exists();

                    rootStatus.setText(found
                        ? "POSSIBLE ROOT INDICATOR FOUND"
                        : "NO COMMON ROOT INDICATOR FOUND");

                    rootStatus.setTextColor(found ? ORANGE : MUTED);
                });

                addCard(
                    "This check is not proof of root access "
                    + "and cannot verify a temporary root exploit."
                );

                Button tempRoot = makeButton("TEMP ROOT UNAVAILABLE");
                tempRoot.setEnabled(false);
                tempRoot.setAlpha(0.5f);
                content.addView(tempRoot);
                break;

            case "Terminal":
                heading("CONSOLE");

                console = label(
                    "PARROTX2 CONSOLE\nReady.\n"
                    + "No device commands have been run.",
                    13, GREEN
                );

                console.setBackground(panel(Color.BLACK));
                content.addView(console);
                break;

            case "Settings":
                heading("SETTINGS");
                addCard("App: ParrotX2 Temp Rooter");
                addCard("Package: com.parrotx2.temprooter");
                addCard("Mode: Interface prototype");
                addCard("ADB pairing: Not implemented");
                break;
        }
    }
}
