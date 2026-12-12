
package com.xuka.aione.click;

import android.accessibilityservice.AccessibilityService;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Handler;
import android.os.Looper;
import android.view.accessibility.AccessibilityEvent;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;

public class AIService extends AccessibilityService {

    private Handler handler = new Handler(Looper.getMainLooper());

    @Override
    public void onAccessibilityEvent(AccessibilityEvent event) {
    }

    @Override
    public void onInterrupt() {
    }

    @Override
    protected void onServiceConnected() {
        super.onServiceConnected();
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {

        if (intent != null &&
            "START_CYCLE".equals(intent.getAction())) {

            performGlobalAction(GLOBAL_ACTION_HOME);

            handler.removeCallbacksAndMessages(null);

            handler.postDelayed(() -> {
                reopenApps();
            }, 5000);
        }

        return START_NOT_STICKY;
    }

    private void reopenApps() {

        SharedPreferences prefs = getSharedPreferences(
            "AI_ONE_CLICK", MODE_PRIVATE);

        Set<String> saved = prefs.getStringSet(
            "selected_apps", new HashSet<>());

        ArrayList<String> apps = new ArrayList<>(saved);

        apps.removeIf(p -> {
            String name = p.toLowerCase();
            return name.contains("grab") ||
                   name.contains("vpro");
        });

        for (int i = 0; i < apps.size(); i++) {

            final String packageName = apps.get(i);

            handler.postDelayed(() -> {

                Intent launch =
                    getPackageManager()
                    .getLaunchIntentForPackage(packageName);

                if (launch != null) {
                    launch.addFlags(
                        Intent.FLAG_ACTIVITY_NEW_TASK);
                    startActivity(launch);
                }

            }, i * 1500L);
        }

        Toast.makeText(this,
            "AI ONE CLICK ĐÃ HOÀN TẤT",
            Toast.LENGTH_LONG).show();
    }

    @Override
    public void onDestroy() {
        handler.removeCallbacksAndMessages(null);
        super.onDestroy();
    }
}
