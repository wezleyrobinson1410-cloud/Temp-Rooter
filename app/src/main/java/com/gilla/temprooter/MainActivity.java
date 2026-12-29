package com.gilla.temprooter;

import android.app.Activity;
import android.os.Build;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

public class MainActivity extends Activity {
    private TextView deviceInfo;
    private TextView rootStatus;
    private TextView console;

    private int bg = Color.rgb(12, 14, 18);
    private int orange = Color.rgb(255, 125, 45);
    private int green = Color.rgb(90, 230, 145);

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        getWindow().getDecorView().setSystemUiVisibility(
            View.SYSTEM_UI_FLAG_FULLSCREEN |
            View.SYSTEM_UI_FLAG_HIDE_NAVIGATION |
            View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
        );

        buildMenu();
        refreshDevice();
    }

    private int dp(int value) {
        return (int) (value * getResources()
            .getDisplayMetrics().density + 0.5f);
    }

    private TextView text(String value, int size, int color) {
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
        b.setTextColor(Color.WHITE);
        b.setAllCaps(false);
        b.setBackgroundTintList(
            android.content.res.ColorStateList.valueOf(orange)
        );
        return b;
    }

    private void buildMenu() {
        LinearLayout main = new LinearLayout(this);
        main.setOrientation(LinearLayout.VERTICAL);
        main.setPadding(dp(18), dp(12), dp(18), dp(12));
        main.setBackgroundColor(bg);

        TextView title = text("GILLA TEMP ROOTER", 26, Color.WHITE);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        main.addView(title);

        main.addView(text(
            "DEVICE CONSOLE  /  SAFE MODE",
            13, orange
        ));

        ScrollView scroll = new ScrollView(this);

        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);

        deviceInfo = text("Loading device information...", 15,
            Color.LTGRAY);
        deviceInfo.setBackgroundColor(Color.rgb(25, 29, 36));
        content.addView(deviceInfo);

        rootStatus = text("ROOT STATUS: NOT CHECKED", 16,
            Color.YELLOW);
        content.addView(rootStatus);

        Button refresh = makeButton("REFRESH DEVICE INFO");
        refresh.setOnClickListener(v -> refreshDevice());
        content.addView(refresh);

        Button check = makeButton("CHECK ROOT INDICATORS");
        check.setOnClickListener(v -> checkRoot());
        content.addView(check);

        Button tempRoot = makeButton("TEMP ROOT");
        tempRoot.setEnabled(false);
        tempRoot.setAlpha(0.5f);
        content.addView(tempRoot);

        content.addView(text(
            "TEMP ROOT is disabled because no compatible method "
            + "has been verified for this device build.",
            14, Color.LTGRAY
        ));

        console = text("CONSOLE\nReady.", 14, green);
        console.setBackgroundColor(Color.BLACK);
        content.addView(console);

        scroll.addView(content);
        main.addView(scroll, new LinearLayout.LayoutParams(
            -1, 0, 1
        ));

        setContentView(main);
    }

    private void refreshDevice() {
        String info =
            "DEVICE INFORMATION\n\n"
            + "Model: " + Build.MODEL + "\n"
            + "Manufacturer: " + Build.MANUFACTURER + "\n"
            + "Android version: " + Build.VERSION.RELEASE + "\n"
            + "SDK: " + Build.VERSION.SDK_INT + "\n"
            + "Build: " + Build.DISPLAY + "\n"
            + "Fingerprint:\n" + Build.FINGERPRINT;

        deviceInfo.setText(info);

        console.setText(
            "CONSOLE\nDevice information refreshed."
        );
    }

    private void checkRoot() {
        boolean found =
            new java.io.File("/system/bin/su").exists()
            || new java.io.File("/system/xbin/su").exists()
            || new java.io.File("/sbin/su").exists();

        if (found) {
            rootStatus.setText(
                "ROOT STATUS: POSSIBLE INDICATOR FOUND"
            );
            rootStatus.setTextColor(Color.YELLOW);
        } else {
            rootStatus.setText(
                "ROOT STATUS: NO COMMON INDICATOR FOUND"
            );
            rootStatus.setTextColor(Color.LTGRAY);
        }

        console.setText(
            "CONSOLE\nCheck complete.\n"
            + "This basic check cannot confirm or rule out root access."
        );
    }
}
