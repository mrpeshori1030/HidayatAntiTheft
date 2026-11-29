package com.hidayat.antitheft;

import android.app.Activity;
import android.app.admin.DevicePolicyManager;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

public class MainActivity extends Activity {

    private DevicePolicyManager dpm;
    private ComponentName adminComponent;
    private TextView statusText;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        dpm = (DevicePolicyManager) getSystemService(Context.DEVICE_POLICY_SERVICE);
        adminComponent = new ComponentName(this, AdminReceiver.class);

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setGravity(Gravity.CENTER);
        layout.setPadding(48, 48, 48, 48);
        layout.setBackgroundColor(Color.parseColor("#121212"));

        TextView title = new TextView(this);
        title.setText("HIDAYAT ANTI-THEFT");
        title.setTextSize(24);
        title.setTextColor(Color.WHITE);
        title.setGravity(Gravity.CENTER);
        title.setPadding(0, 0, 0, 24);
        layout.addView(title);

        statusText = new TextView(this);
        statusText.setTextSize(16);
        statusText.setGravity(Gravity.CENTER);
        statusText.setPadding(0, 0, 0, 48);
        layout.addView(statusText);

        Button activateBtn = new Button(this);
        activateBtn.setText("1. ACTIVATE PROTECTION");
        activateBtn.setBackgroundColor(Color.parseColor("#1E88E5"));
        activateBtn.setTextColor(Color.WHITE);
        activateBtn.setOnClickListener(v -> {
            if (!dpm.isAdminActive(adminComponent)) {
                Intent intent = new Intent(DevicePolicyManager.ACTION_ADD_DEVICE_ADMIN);
                intent.putExtra(DevicePolicyManager.EXTRA_DEVICE_ADMIN, adminComponent);
                intent.putExtra(DevicePolicyManager.EXTRA_ADD_EXPLANATION,
                        "Prevents unauthorized uninstall and locks phone on tampering.");
                startActivityForResult(intent, 1);
            } else {
                Toast.makeText(this, "Protection is already active!", Toast.LENGTH_SHORT).show();
            }
        });
        layout.addView(activateBtn);

        Button lockBtn = new Button(this);
        lockBtn.setText("2. TEST EMERGENCY LOCK");
        lockBtn.setBackgroundColor(Color.parseColor("#E53935"));
        lockBtn.setTextColor(Color.WHITE);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        params.setMargins(0, 32, 0, 0);
        lockBtn.setLayoutParams(params);
        lockBtn.setOnClickListener(v -> {
            if (dpm.isAdminActive(adminComponent)) {
                dpm.lockNow();
            } else {
                Toast.makeText(this, "Please activate protection first!", Toast.LENGTH_SHORT).show();
            }
        });
        layout.addView(lockBtn);

        setContentView(layout);
        updateStatus();
    }

    @Override
    protected void onResume() {
        super.onResume();
        updateStatus();
    }

    private void updateStatus() {
        if (dpm != null && dpm.isAdminActive(adminComponent)) {
            statusText.setText("STATUS: PROTECTED (ACTIVE)");
            statusText.setTextColor(Color.parseColor("#4CAF50"));
        } else {
            statusText.setText("STATUS: NOT PROTECTED");
            statusText.setTextColor(Color.parseColor("#FF5252"));
        }
    }
}
