package com.example.everfresh;

import android.app.admin.DevicePolicyManager;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.switchmaterial.SwitchMaterial;

import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private TextView statusText;
    private TextView adminStatusText;
    private EditText intervalInput;
    private Spinner unitSpinner;
    private SwitchMaterial enableSwitch;
    private DevicePolicyManager dpm;
    private ComponentName adminComponent;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        dpm = (DevicePolicyManager) getSystemService(Context.DEVICE_POLICY_SERVICE);
        adminComponent = new ComponentName(this, AdminReceiver.class);

        statusText = findViewById(R.id.statusText);
        adminStatusText = findViewById(R.id.adminStatusText);
        intervalInput = findViewById(R.id.intervalInput);
        unitSpinner = findViewById(R.id.unitSpinner);
        enableSwitch = findViewById(R.id.enableSwitch);
        Button saveButton = findViewById(R.id.saveButton);
        Button rebootNowButton = findViewById(R.id.rebootNowButton);
        Button enableAdminButton = findViewById(R.id.enableAdminButton);

        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(
                this,
                R.array.interval_units,
                android.R.layout.simple_spinner_item
        );
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        unitSpinner.setAdapter(adapter);

        loadState();

        saveButton.setOnClickListener(v -> onSave());
        rebootNowButton.setOnClickListener(v -> onRebootNow());
        enableAdminButton.setOnClickListener(v -> requestAdmin());

        refreshAdminStatus();
        refreshStatus();
    }

    @Override
    protected void onResume() {
        super.onResume();
        refreshAdminStatus();
        refreshStatus();
    }

    private void loadState() {
        long minutes = Prefs.getIntervalMinutes(this);
        enableSwitch.setChecked(Prefs.isEnabled(this));

        // Display in hours when divisible, otherwise minutes.
        if (minutes % 60 == 0) {
            intervalInput.setText(String.valueOf(minutes / 60));
            unitSpinner.setSelection(1); // hours
        } else {
            intervalInput.setText(String.valueOf(minutes));
            unitSpinner.setSelection(0); // minutes
        }
    }

    private void onSave() {
        String raw = intervalInput.getText().toString().trim();
        if (raw.isEmpty()) {
            Toast.makeText(this, R.string.error_interval_required, Toast.LENGTH_SHORT).show();
            return;
        }

        long value;
        try {
            value = Long.parseLong(raw);
        } catch (NumberFormatException e) {
            Toast.makeText(this, R.string.error_interval_invalid, Toast.LENGTH_SHORT).show();
            return;
        }

        if (value <= 0) {
            Toast.makeText(this, R.string.error_interval_invalid, Toast.LENGTH_SHORT).show();
            return;
        }

        boolean useHours = unitSpinner.getSelectedItemPosition() == 1;
        long minutes = useHours ? value * 60L : value;
        if (minutes < 15) {
            Toast.makeText(this, R.string.error_interval_min_15, Toast.LENGTH_LONG).show();
            return;
        }

        Prefs.setIntervalMinutes(this, minutes);
        Prefs.setEnabled(this, enableSwitch.isChecked());

        if (enableSwitch.isChecked()) {
            RebootScheduler.scheduleNext(this);
            Toast.makeText(this, R.string.schedule_saved, Toast.LENGTH_SHORT).show();
        } else {
            RebootScheduler.cancel(this);
            Toast.makeText(this, R.string.schedule_disabled, Toast.LENGTH_SHORT).show();
        }

        refreshStatus();
    }

    private void onRebootNow() {
        if (!isAdminActive()) {
            Toast.makeText(this, R.string.admin_required, Toast.LENGTH_LONG).show();
            requestAdmin();
            return;
        }
        try {
            dpm.reboot(adminComponent);
        } catch (SecurityException se) {
            Toast.makeText(this, R.string.reboot_requires_owner, Toast.LENGTH_LONG).show();
        } catch (Throwable t) {
            Toast.makeText(this, R.string.reboot_failed, Toast.LENGTH_LONG).show();
        }
    }

    private void requestAdmin() {
        if (isAdminActive()) {
            Toast.makeText(this, R.string.admin_already_active, Toast.LENGTH_SHORT).show();
            return;
        }
        Intent intent = new Intent(DevicePolicyManager.ACTION_ADD_DEVICE_ADMIN);
        intent.putExtra(DevicePolicyManager.EXTRA_DEVICE_ADMIN, adminComponent);
        intent.putExtra(DevicePolicyManager.EXTRA_ADD_EXPLANATION,
                getString(R.string.admin_explanation));
        startActivity(intent);
    }

    private boolean isAdminActive() {
        return dpm != null && dpm.isAdminActive(adminComponent);
    }

    private boolean isDeviceOwner() {
        return dpm != null && dpm.isDeviceOwnerApp(getPackageName());
    }

    private void refreshAdminStatus() {
        String admin = isAdminActive() ? getString(R.string.yes) : getString(R.string.no);
        String owner = isDeviceOwner() ? getString(R.string.yes) : getString(R.string.no);
        adminStatusText.setText(String.format(Locale.getDefault(),
                getString(R.string.admin_status_format), admin, owner));
    }

    private void refreshStatus() {
        if (Prefs.isEnabled(this)) {
            long minutes = Prefs.getIntervalMinutes(this);
            statusText.setText(String.format(Locale.getDefault(),
                    getString(R.string.status_enabled_format), formatInterval(minutes)));
        } else {
            statusText.setText(R.string.status_disabled);
        }
    }

    private String formatInterval(long minutes) {
        if (minutes % 60 == 0) {
            long hours = minutes / 60;
            return hours == 1 ? getString(R.string.one_hour) : getString(R.string.n_hours, hours);
        }
        return minutes == 1 ? getString(R.string.one_minute) : getString(R.string.n_minutes, minutes);
    }
}
