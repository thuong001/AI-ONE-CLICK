
package com.xuka.aione.click;

import android.app.Activity;
import android.app.AlertDialog;
import android.os.Bundle;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.graphics.Color;
import android.view.Gravity;
import android.widget.*;
import android.view.ViewGroup;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

public class MainActivity extends Activity {

    private SharedPreferences prefs;
    private TextView status;
    private TextView appList;
    private Button master;
    private boolean active = false;

    private static final String KEY_APPS = "selected_apps";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        prefs = getSharedPreferences("AI_ONE_CLICK", MODE_PRIVATE);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER);
        root.setPadding(24, 30, 24, 30);
        root.setBackgroundColor(Color.WHITE);

        TextView title = new TextView(this);
        title.setText("AI ONE CLICK");
        title.setTextSize(30);
        title.setTextColor(Color.BLUE);
        title.setGravity(Gravity.CENTER);

        master = new Button(this);
        master.setText("●");
        master.setTextSize(48);
        master.setTextColor(Color.WHITE);
        master.setBackgroundTintList(
            android.content.res.ColorStateList.valueOf(
                Color.rgb(210, 40, 40)));

        LinearLayout.LayoutParams circleParams =
            new LinearLayout.LayoutParams(230, 230);
        circleParams.gravity = Gravity.CENTER;
        circleParams.setMargins(0, 35, 0, 20);
        master.setLayoutParams(circleParams);
        master.setBackground(
            getDrawable(android.R.drawable.btn_default));
        master.setBackgroundTintList(
            android.content.res.ColorStateList.valueOf(
                Color.rgb(210, 40, 40)));

        status = new TextView(this);
        status.setTextSize(18);
        status.setTextColor(Color.BLACK);
        status.setGravity(Gravity.CENTER);

        Button add = new Button(this);
        add.setText("+ THÊM ỨNG DỤNG");

        appList = new TextView(this);
        appList.setTextSize(15);
        appList.setTextColor(Color.DKGRAY);
        appList.setPadding(10, 20, 10, 10);

        root.addView(title);
        root.addView(master);
        root.addView(status);
        root.addView(add);
        root.addView(appList);

        setContentView(root);

        updateList();

        master.setOnClickListener(v -> runCycle());

        add.setOnClickListener(v -> showApps());
    }

    private void showApps() {
        Intent intent = new Intent(Intent.ACTION_MAIN);
        intent.addCategory(Intent.CATEGORY_LAUNCHER);

        PackageManager pm = getPackageManager();
        ArrayList<ResolveInfo> apps =
            new ArrayList<>(pm.queryIntentActivities(intent, 0));

        apps.removeIf(a ->
            a.activityInfo.packageName.equals(getPackageName()));

        Collections.sort(apps, (a,b) ->
            a.loadLabel(pm).toString().compareToIgnoreCase(
                b.loadLabel(pm).toString()));

        ArrayList<String> names = new ArrayList<>();
        ArrayList<String> packages = new ArrayList<>();

        Set<String> saved = prefs.getStringSet(
            KEY_APPS, new HashSet<>());

        boolean[] checked = new boolean[apps.size()];

        for (int i = 0; i < apps.size(); i++) {
            names.add(apps.get(i).loadLabel(pm).toString());
            packages.add(apps.get(i).activityInfo.packageName);
            checked[i] = saved.contains(packages.get(i));
        }

        new AlertDialog.Builder(this)
            .setTitle("CHỌN ỨNG DỤNG")
            .setMultiChoiceItems(
                names.toArray(new String[0]),
                checked,
                (d, which, value) -> checked[which] = value)
            .setPositiveButton("LƯU", (d,w) -> {
                Set<String> result = new HashSet<>();
                for (int i=0; i<checked.length; i++) {
                    if (checked[i]) result.add(packages.get(i));
                }
                prefs.edit().putStringSet(KEY_APPS, result).apply();
                updateList();
            })
            .setNegativeButton("HỦY", null)
            .show();
    }

    private void updateList() {
        Set<String> saved = prefs.getStringSet(
            KEY_APPS, new HashSet<>());

        StringBuilder text = new StringBuilder();
        text.append("ĐÃ CHỌN: ").append(saved.size())
            .append(" ỨNG DỤNG\n");

        PackageManager pm = getPackageManager();

        for (String p : saved) {
            try {
                text.append("• ").append(
                    pm.getApplicationLabel(
                        pm.getApplicationInfo(p, 0)))
                    .append("\n");
            } catch (Exception ignored) {}
        }

        appList.setText(text.toString());
        status.setText("SẴN SÀNG");
    }

    private void runCycle() {
        Set<String> selected = prefs.getStringSet(
            KEY_APPS, new HashSet<>());

        if (selected.isEmpty()) {
            status.setText("HÃY THÊM ỨNG DỤNG TRƯỚC");
            return;
        }

        if (!isAccessibilityEnabled()) {
            status.setText("HÃY BẬT QUYỀN TRỢ NĂNG");
            startActivity(new Intent(
                android.provider.Settings.ACTION_ACCESSIBILITY_SETTINGS));
            return;
        }

        Intent service = new Intent(this, AIService.class);
        service.setAction("START_CYCLE");
        startService(service);

        status.setText("ĐANG THỰC HIỆN...");
    }

    private boolean isAccessibilityEnabled() {
        String enabled = android.provider.Settings.Secure.getString(
            getContentResolver(),
            android.provider.Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES);

        return enabled != null &&
            enabled.contains(getPackageName() + "/");
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (status != null && !isAccessibilityEnabled()) {
            status.setText("CHƯA BẬT QUYỀN TRỢ NĂNG");
        }
    }
}
