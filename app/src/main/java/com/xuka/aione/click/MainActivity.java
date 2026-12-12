
package com.xuka.aione.click;

import android.app.Activity;
import android.app.AlertDialog;
import android.os.Bundle;
import android.graphics.Color;
import android.view.Gravity;
import android.widget.*;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

public class MainActivity extends Activity {

    private SharedPreferences prefs;
    private TextView status;
    private TextView selectedApps;

    private static final String PREFS = "AI_ONE_CLICK";
    private static final String KEY_APPS = "selected_apps";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        prefs = getSharedPreferences(PREFS, MODE_PRIVATE);

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setGravity(Gravity.CENTER);
        layout.setPadding(24, 24, 24, 24);
        layout.setBackgroundColor(Color.WHITE);

        TextView title = new TextView(this);
        title.setText("AI ONE CLICK");
        title.setTextSize(30);
        title.setTextColor(Color.BLUE);
        title.setGravity(Gravity.CENTER);

        Button stop = new Button(this);
        stop.setText("TẮT TẤT CẢ");

        Button add = new Button(this);
        add.setText("+ THÊM ỨNG DỤNG");

        status = new TextView(this);
        status.setTextSize(18);
        status.setTextColor(Color.BLACK);
        status.setGravity(Gravity.CENTER);

        selectedApps = new TextView(this);
        selectedApps.setTextSize(16);
        selectedApps.setTextColor(Color.DKGRAY);
        selectedApps.setPadding(8, 20, 8, 8);

        layout.addView(title);
        layout.addView(stop);
        layout.addView(add);
        layout.addView(status);
        layout.addView(selectedApps);

        setContentView(layout);

        updateSelectedApps();

        stop.setOnClickListener(v ->
            status.setText("ĐANG CHỜ CẤU HÌNH TẮT ỨNG DỤNG")
        );

        add.setOnClickListener(v -> showAppPicker());
    }

    private void showAppPicker() {

        Intent intent = new Intent(Intent.ACTION_MAIN);
        intent.addCategory(Intent.CATEGORY_LAUNCHER);

        PackageManager pm = getPackageManager();

        ArrayList<ResolveInfo> apps =
            new ArrayList<>(pm.queryIntentActivities(intent, 0));

        apps.removeIf(app ->
            app.activityInfo.packageName.equals(getPackageName())
        );

        Collections.sort(apps, (a, b) ->
            a.loadLabel(pm).toString().compareToIgnoreCase(
                b.loadLabel(pm).toString()
            )
        );

        if (apps.isEmpty()) {
            Toast.makeText(this,
                "Không tìm thấy ứng dụng",
                Toast.LENGTH_SHORT).show();
            return;
        }

        ArrayList<String> names = new ArrayList<>();
        ArrayList<String> packages = new ArrayList<>();

        Set<String> saved = prefs.getStringSet(
            KEY_APPS, new HashSet<>());

        boolean[] checked = new boolean[apps.size()];

        for (int i = 0; i < apps.size(); i++) {
            ResolveInfo app = apps.get(i);

            String packageName = app.activityInfo.packageName;
            String appName = app.loadLabel(pm).toString();

            names.add(appName);
            packages.add(packageName);

            checked[i] = saved.contains(packageName);
        }

        String[] items = names.toArray(new String[0]);

        AlertDialog dialog = new AlertDialog.Builder(this)
            .setTitle("CHỌN ỨNG DỤNG")
            .setMultiChoiceItems(items, checked,
                (d, which, isChecked) -> {
                    checked[which] = isChecked;
                })
            .setPositiveButton("LƯU", (d, which) -> {

                Set<String> selected = new HashSet<>();

                for (int i = 0; i < checked.length; i++) {
                    if (checked[i]) {
                        selected.add(packages.get(i));
                    }
                }

                prefs.edit()
                    .putStringSet(KEY_APPS, selected)
                    .apply();

                updateSelectedApps();

                status.setText("ĐÃ LƯU ỨNG DỤNG");
            })
            .setNegativeButton("HỦY", null)
            .create();

        dialog.show();
    }

    private void updateSelectedApps() {

        Set<String> selected = prefs.getStringSet(
            KEY_APPS, new HashSet<>());

        StringBuilder result = new StringBuilder();

        result.append("ĐÃ THÊM: ")
              .append(selected.size())
              .append(" ỨNG DỤNG\n\n");

        PackageManager pm = getPackageManager();

        for (String packageName : selected) {
            try {
                CharSequence name = pm.getApplicationLabel(
                    pm.getApplicationInfo(packageName, 0));

                result.append("• ")
                      .append(name)
                      .append("\n");

            } catch (PackageManager.NameNotFoundException e) {
                // Ứng dụng đã bị gỡ cài đặt.
            }
        }

        selectedApps.setText(result.toString());
        status.setText("SẴN SÀNG");
    }
}
