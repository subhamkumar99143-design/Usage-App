package com.example.appbatteryreal;

import android.app.AppOpsManager;
import android.app.usage.UsageStats;
import android.app.usage.UsageStatsManager;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.provider.Settings;
import android.view.Gravity;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class MainActivity extends AppCompatActivity {

    private LinearLayout list;
    private TextView status;
    private TextView summary;
    private Button accessButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        list = findViewById(R.id.list);
        status = findViewById(R.id.status);
        summary = findViewById(R.id.summary);
        accessButton = findViewById(R.id.accessButton);

        accessButton.setOnClickListener(v ->
                startActivity(
                        new Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS)
                )
        );
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadUsage();
    }

    private boolean hasUsageAccess() {
        AppOpsManager appOps =
                (AppOpsManager) getSystemService(APP_OPS_SERVICE);

        int mode = appOps.checkOpNoThrow(
                AppOpsManager.OPSTR_GET_USAGE_STATS,
                android.os.Process.myUid(),
                getPackageName()
        );

        return mode == AppOpsManager.MODE_ALLOWED;
    }

    private void loadUsage() {

        if (!hasUsageAccess()) {
            status.setText("Usage Access permission is required.");
            summary.setText(
                    "Enable access below, then return to this app."
            );

            accessButton.setVisibility(Button.VISIBLE);
            list.removeAllViews();
            return;
        }

        status.setText("Live device usage data • Today");
        accessButton.setVisibility(Button.GONE);

        UsageStatsManager usageStatsManager =
                (UsageStatsManager)
                        getSystemService(Context.USAGE_STATS_SERVICE);

        long end = System.currentTimeMillis();
        long start = startOfToday();

        Map<String, UsageStats> stats =
                usageStatsManager.queryAndAggregateUsageStats(
                        start,
                        end
                );

        PackageManager packageManager = getPackageManager();

        List<UsageStats> rows = new ArrayList<>();

        for (UsageStats usage : stats.values()) {
            if (usage.getTotalTimeInForeground() > 0) {
                rows.add(usage);
            }
        }

        Collections.sort(
                rows,
                (a, b) -> Long.compare(
                        b.getTotalTimeInForeground(),
                        a.getTotalTimeInForeground()
                )
        );

        long total = 0;

        for (UsageStats usage : rows) {
            total += usage.getTotalTimeInForeground();
        }

        summary.setText(
                "Tracked app usage today: "
                        + formatDuration(total)
                        + "\nPercentage = share of tracked foreground time."
        );

        list.removeAllViews();

        int shown = 0;

        for (UsageStats usage : rows) {

            if (shown++ >= 100) {
                break;
            }

            try {

                ApplicationInfo info =
                        packageManager.getApplicationInfo(
                                usage.getPackageName(),
                                0
                        );

                String appName =
                        packageManager
                                .getApplicationLabel(info)
                                .toString();

                Drawable icon =
                        packageManager.getApplicationIcon(info);

                double percentage =
                        total == 0
                                ? 0
                                : usage.getTotalTimeInForeground()
                                * 100.0
                                / total;

                LinearLayout card =
                        new LinearLayout(this);

                card.setOrientation(
                        LinearLayout.HORIZONTAL
                );

                card.setGravity(
                        Gravity.CENTER_VERTICAL
                );

                card.setPadding(
                        16,
                        14,
                        16,
                        14
                );

                card.setBackgroundColor(
                        Color.WHITE
                );

                ImageView image =
                        new ImageView(this);

                image.setImageDrawable(icon);

                LinearLayout.LayoutParams imageParams =
                        new LinearLayout.LayoutParams(
                                58,
                                58
                        );

                card.addView(
                        image,
                        imageParams
                );

                LinearLayout textBox =
                        new LinearLayout(this);

                textBox.setOrientation(
                        LinearLayout.VERTICAL
                );

                textBox.setPadding(
                        16,
                        0,
                        0,
                        0
                );

                TextView title =
                        new TextView(this);

                title.setText(appName);
                title.setTextSize(17);
                title.setTextColor(
                        Color.rgb(25, 25, 25)
                );

                title.setTypeface(
                        null,
                        Typeface.BOLD
                );

                TextView details =
                        new TextView(this);

                details.setText(
                        formatDuration(
                                usage.getTotalTimeInForeground()
                        )
                        + "  •  "
                        + String.format(
                                Locale.US,
                                "%.1f%%",
                                percentage
                        )
                );

                details.setTextSize(14);
                details.setTextColor(
                        Color.DKGRAY
                );

                textBox.addView(title);
                textBox.addView(details);

                LinearLayout.LayoutParams textParams =
                        new LinearLayout.LayoutParams(
                                0,
                                LinearLayout.LayoutParams.WRAP_CONTENT,
                                1
                        );

                card.addView(
                        textBox,
                        textParams
                );

                LinearLayout.LayoutParams cardParams =
                        new LinearLayout.LayoutParams(
                                LinearLayout.LayoutParams.MATCH_PARENT,
                                LinearLayout.LayoutParams.WRAP_CONTENT
                        );

                cardParams.setMargins(
                        0,
                        0,
                        0,
                        8
                );

                list.addView(
                        card,
                        cardParams
                );

            } catch (
                    PackageManager.NameNotFoundException ignored
            ) {
                // App disappeared while reading usage data.
            }
        }
    }

    private long startOfToday() {

        Calendar calendar =
                Calendar.getInstance();

        calendar.set(
                Calendar.HOUR_OF_DAY,
                0
        );

        calendar.set(
                Calendar.MINUTE,
                0
        );

        calendar.set(
                Calendar.SECOND,
                0
        );

        calendar.set(
                Calendar.MILLISECOND,
                0
        );

        return calendar.getTimeInMillis();
    }

    private String formatDuration(long milliseconds) {

        long seconds =
                milliseconds / 1000;

        long minutes =
                seconds / 60;

        long hours =
                minutes / 60;

        minutes %= 60;

        if (hours > 0) {
            return hours + "h " + minutes + "m";
        }

        return minutes + "m";
    }
}
