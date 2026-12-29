package com.gilla.temprooter;

import android.app.Activity;
import android.os.Bundle;
import android.os.Build;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

public class MainActivity extends Activity {

    int bg = Color.rgb(13, 15, 20);
    int panel = Color.rgb(25, 28, 36);
    int orange = Color.rgb(255, 132, 52);
    int white = Color.WHITE;
    int muted = Color.rgb(165, 171, 185);
    int green = Color.rgb(90, 220, 145);

    TextView connectionStatus;
    TextView rootStatus;
    TextView console;
    EditText ipInput;
    EditText portInput;
    EditText codeInput;

    LinearLayout content;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        getWindow().setFlags(
            WindowManager.LayoutParams.FLAG_FULLSCREEN,
            WindowManager.LayoutParams.FLAG_FULLSCREEN
        );

        buildInterface();
    }

    int dp(int value) {
        return (int)(value *
            getResources().getDisplayMetrics().density + 0.5f);
    }

    GradientDrawable shape(int color, int radius) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(dp(radius));
        return d;
    }

    TextView text(String value, int size, int color) {
        TextView t = new TextView(this);
        t.setText(value);
        t.setTextSize(size);
        t.setTextColor(color);
        t.setPadding(dp(12), dp(9), dp(12), dp(9));
        return t;
    }

    void heading(String value) {
        TextView t = text(value, 17, orange);
        t.setTypeface(null, Typeface.BOLD);

        LinearLayout.LayoutParams p =
            new LinearLayout.LayoutParams(-1, -2);

        p.setMargins(0, dp(15), 0, dp(5));
        content.addView(t, p);
    }

    EditText input(String hint, int type) {
        EditText e = new EditText(this);
        e.setSingleLine(true);
        e.setHint(hint);
        e.setTextColor(white);
        e.setHintTextColor(muted);
        e.setTextSize(14);
        e.setInputType(type);
        e.setPadding(dp(12), dp(8), dp(12), dp(8));
        e.setBackground(shape(panel, 10));

        LinearLayout.LayoutParams p =
            new LinearLayout.LayoutParams(-1, dp(48));

        p.setMargins(0, dp(5), 0, dp(5));
        content.addView(e, p);

        return e;
    }

    Button button(String label, boolean enabled) {
        Button b = new Button(this);
        b.setText(label);
        b.setAllCaps(false);
        b.setTextColor(white);
        b.setEnabled(enabled);
        b.setBackgroundTintList(
            android.content.res.ColorStateList.valueOf(
                enabled ? orange : Color.rgb(65, 68, 76)
            )
        );

        LinearLayout.LayoutParams p =
            new LinearLayout.LayoutParams(-1, dp(48));

        p.setMargins(0, dp(5), 0, dp(5));
        content.addView(b, p);

        return b;
    }

    void buildInterface() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(bg);
        root.setPadding(dp(16), dp(12), dp(16), dp(10));

        LinearLayout top = new LinearLayout(this);
        top.setOrientation(LinearLayout.VERTICAL);
        top.setPadding(dp(5), dp(3), dp(5), dp(8));

        TextView brand = text("PARROTX2", 27, white);
        brand.setTypeface(null, Typeface.BOLD);
        top.addView(brand);

        top.addView(text(
            "TEMP ROOTER  /  QUEST DEVICE CONSOLE",
            11, orange
        ));

        root.addView(top);

        ScrollView scroll = new ScrollView(this);

        content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(dp(4), dp(4), dp(4), dp(12));

        heading("DEVICE INFORMATION");

        TextView device = text(
            "Model: " + Build.MODEL
            + "\nManufacturer: " + Build.MANUFACTURER
            + "\nAndroid: " + Build.VERSION.RELEASE
            + "\nSDK: " + Build.VERSION.SDK_INT
            + "\nBuild: " + Build.DISPLAY,
            14, white
        );

        device.setBackground(shape(panel, 12));
        content.addView(device);

        heading("WIRELESS ADB PAIRING");

        content.addView(text(
            "Enter the IP address, pairing port and pairing code "
            + "displayed in the headset's Wireless Debugging settings.",
            13, muted
        ));

        ipInput = input(
            "Headset IP address",
            android.text.InputType.TYPE_CLASS_TEXT
        );

        portInput = input(
            "Pairing port",
            android.text.InputType.TYPE_CLASS_NUMBER
        );

        codeInput = input(
            "Wireless pairing code",
            android.text.InputType.TYPE_CLASS_NUMBER
        );

        Button pair = button("PAIR DEVICE", true);

        connectionStatus = text(
            "STATUS: NOT CONNECTED",
            14, muted
        );

        connectionStatus.setBackground(shape(panel, 10));
        content.addView(connectionStatus);

        pair.setOnClickListener(v -> {
            String ip = ipInput.getText().toString().trim();
            String port = portInput.getText().toString().trim();
            String code = codeInput.getText().toString().trim();

            if (ip.isEmpty() || port.isEmpty() || code.isEmpty()) {
                connectionStatus.setText(
                    "STATUS: ENTER ALL PAIRING DETAILS"
                );
                return;
            }

            connectionStatus.setText(
                "STATUS: NOT CONNECTED\n"
                + "Pairing UI only. An ADB connection backend "
                + "has not been implemented."
            );

            console.setText(
                "Pairing details entered.\n"
                + "No connection was made and no credentials "
                + "were transmitted."
            );
        });

        heading("ROOT STATUS");

        rootStatus = text(
            "ROOT: NOT VERIFIED",
            15, muted
        );

        rootStatus.setBackground(shape(panel, 10));
        content.addView(rootStatus);

        Button check = button("CHECK BASIC ROOT INDICATORS", true);

        check.setOnClickListener(v -> {
            boolean found =
                new java.io.File("/system/bin/su").exists()
                || new java.io.File("/system/xbin/su").exists()
                || new java.io.File("/sbin/su").exists();

            rootStatus.setText(found
                ? "ROOT: POSSIBLE INDICATOR FOUND"
                : "ROOT: NO COMMON INDICATOR FOUND");

            rootStatus.setTextColor(found ? orange : muted);

            console.setText(
                "Check complete.\n"
                + "This basic check cannot prove whether "
                + "root access is available."
            );
        });

        heading("TEMPORARY ROOT");

        Button tempRoot = button("TEMP ROOT  /  UNAVAILABLE", false);
        tempRoot.setAlpha(0.55f);

        content.addView(text(
            "Disabled until a compatible method is verified "
            + "for the exact headset software build.",
            13, muted
        ));

        heading("TERMINAL");

        console = text(
            "PARROTX2 CONSOLE\nReady.",
            13, green
        );

        console.setBackground(shape(Color.BLACK, 12));
        content.addView(console);

        scroll.addView(content);

        root.addView(scroll, new LinearLayout.LayoutParams(
            -1, 0, 1f
        ));

        TextView footer = text(
            "PARROTX2  •  LOCAL DEVICE INTERFACE",
            10, muted
        );

        footer.setGravity(Gravity.CENTER);
        root.addView(footer);

        setContentView(root);
    }
}
