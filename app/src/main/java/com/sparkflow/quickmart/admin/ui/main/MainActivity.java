package com.sparkflow.quickmart.admin.ui.main;

import android.Manifest;
import android.content.IntentFilter;
import android.content.pm.PackageManager;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.net.ConnectivityManager;
import android.os.Build;
import android.os.Bundle;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.sparkflow.quickmart.admin.R;
import com.sparkflow.quickmart.admin.receiver.NetworkChangeReceiver;
import com.sparkflow.quickmart.admin.ui.main.fragments.DashboardFragment;
import com.sparkflow.quickmart.admin.ui.main.fragments.OrdersFragment;
import com.sparkflow.quickmart.admin.ui.main.fragments.ProductsFragment;
import com.sparkflow.quickmart.admin.ui.main.fragments.SettingsFragment;
import com.sparkflow.quickmart.admin.ui.main.fragments.UsersFragment;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class MainActivity extends AppCompatActivity implements SensorEventListener {

    private BottomNavigationView bottomNav;
    private NetworkChangeReceiver networkReceiver;
    private SensorManager sensorManager;
    private Sensor proximitySensor;
    private Sensor lightSensor;
    private Fragment activeFragment;
    private ActivityResultLauncher<String[]> permissionLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        initViews();
        setupBottomNav();
        setupPermissionLauncher();
        checkAndRequestPermissions();
        setupSensors();
        registerNetworkReceiver();

        if (savedInstanceState == null) {
            loadFragment(new DashboardFragment());
        }
    }

    // ─── Permission Handling ─────────────────────────────────────────────

    private void setupPermissionLauncher() {
        permissionLauncher = registerForActivityResult(
                new ActivityResultContracts.RequestMultiplePermissions(),
                results -> {
                    List<String> deniedPermissions = new ArrayList<>();
                    for (Map.Entry<String, Boolean> entry : results.entrySet()) {
                        if (!entry.getValue()) {
                            deniedPermissions.add(entry.getKey());
                        }
                    }
                    if (!deniedPermissions.isEmpty()) {
                        handleDeniedPermissions(deniedPermissions);
                    }
                }
        );
    }

    private void checkAndRequestPermissions() {
        List<String> permissionsNeeded = new ArrayList<>();

        // CAMERA
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
                != PackageManager.PERMISSION_GRANTED) {
            permissionsNeeded.add(Manifest.permission.CAMERA);
        }

        // CALL_PHONE
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CALL_PHONE)
                != PackageManager.PERMISSION_GRANTED) {
            permissionsNeeded.add(Manifest.permission.CALL_PHONE);
        }

        // POST_NOTIFICATIONS
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                    != PackageManager.PERMISSION_GRANTED) {
                permissionsNeeded.add(Manifest.permission.POST_NOTIFICATIONS);
            }
        }

        // READ_MEDIA_IMAGES
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_MEDIA_IMAGES)
                    != PackageManager.PERMISSION_GRANTED) {
                permissionsNeeded.add(Manifest.permission.READ_MEDIA_IMAGES);
            }
        }

        if (!permissionsNeeded.isEmpty()) {
            permissionLauncher.launch(permissionsNeeded.toArray(new String[0]));
        }
    }

    private void handleDeniedPermissions(List<String> deniedPermissions) {
        boolean shouldShowRationale = false;
        for (String permission : deniedPermissions) {
            if (ActivityCompat.shouldShowRequestPermissionRationale(this, permission)) {
                shouldShowRationale = true;
                break;
            }
        }

        if (shouldShowRationale) {
            new AlertDialog.Builder(this)
                    .setTitle("Permissions Required")
                    .setMessage("Some permissions are needed for full app functionality including camera, notifications, and phone calls.")
                    .setPositiveButton("Grant", (dialog, which) -> {
                        permissionLauncher.launch(deniedPermissions.toArray(new String[0]));
                    })
                    .setNegativeButton("Cancel", null)
                    .setCancelable(false)
                    .show();
        }
    }

    // ─── Views & Navigation ──────────────────────────────────────────────

    private void initViews() {
        bottomNav = findViewById(R.id.bottomNav);
    }

    private void setupBottomNav() {
        bottomNav.setOnItemSelectedListener(item -> {
            Fragment fragment = null;
            int itemId = item.getItemId();

            if (itemId == R.id.nav_dashboard) {
                fragment = new DashboardFragment();
            } else if (itemId == R.id.nav_orders) {
                fragment = new OrdersFragment();
            } else if (itemId == R.id.nav_products) {
                fragment = new ProductsFragment();
            } else if (itemId == R.id.nav_users) {
                fragment = new UsersFragment();
            } else if (itemId == R.id.nav_settings) {
                fragment = new SettingsFragment();
            }

            if (fragment != null) {
                loadFragment(fragment);
                return true;
            }
            return false;
        });
    }

    private void loadFragment(Fragment fragment) {
        activeFragment = fragment;
        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.fragmentContainer, fragment)
                .commit();
    }

    public void navigateToOrders() {
        bottomNav.setSelectedItemId(R.id.nav_orders);
    }

    public void navigateToProducts() {
        bottomNav.setSelectedItemId(R.id.nav_products);
    }

    public void navigateToUsers() {
        bottomNav.setSelectedItemId(R.id.nav_users);
    }

    // ─── Sensors ─────────────────────────────────────────────────────────

    private void setupSensors() {
        sensorManager = (SensorManager) getSystemService(SENSOR_SERVICE);
        if (sensorManager != null) {
            proximitySensor = sensorManager.getDefaultSensor(Sensor.TYPE_PROXIMITY);
            lightSensor = sensorManager.getDefaultSensor(Sensor.TYPE_LIGHT);
        }
    }

    @Override
    public void onSensorChanged(SensorEvent event) {
        if (event.sensor.getType() == Sensor.TYPE_PROXIMITY) {
            float distance = event.values[0];
            if (distance < (proximitySensor != null ? proximitySensor.getMaximumRange() : 5)) {
                getWindow().getDecorView().setAlpha(0.1f);
            } else {
                getWindow().getDecorView().setAlpha(1.0f);
            }
        } else if (event.sensor.getType() == Sensor.TYPE_LIGHT) {
            float lux = event.values[0];
            int currentMode = getResources().getConfiguration().uiMode
                    & android.content.res.Configuration.UI_MODE_NIGHT_MASK;

            if (lux < 10 && currentMode != android.content.res.Configuration.UI_MODE_NIGHT_YES) {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
            } else if (lux > 50 && currentMode != android.content.res.Configuration.UI_MODE_NIGHT_NO) {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
            }
        }
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) {
    }

    // ─── Network Receiver ────────────────────────────────────────────────

    private void registerNetworkReceiver() {
        networkReceiver = new NetworkChangeReceiver();
        IntentFilter filter = new IntentFilter(ConnectivityManager.CONNECTIVITY_ACTION);
        registerReceiver(networkReceiver, filter);
    }

    // ─── Lifecycle ───────────────────────────────────────────────────────

    @Override
    protected void onResume() {
        super.onResume();
        if (sensorManager != null) {
            if (proximitySensor != null) {
                sensorManager.registerListener(this, proximitySensor, SensorManager.SENSOR_DELAY_NORMAL);
            }
            if (lightSensor != null) {
                sensorManager.registerListener(this, lightSensor, SensorManager.SENSOR_DELAY_NORMAL);
            }
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (sensorManager != null) {
            sensorManager.unregisterListener(this);
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (networkReceiver != null) {
            try {
                unregisterReceiver(networkReceiver);
            } catch (Exception ignored) {
            }
        }
    }

    // ─── Bluetooth Barcode Scanner Dispatch ───────────────────────────────
    private final StringBuilder barcodeBuffer = new StringBuilder();
    private long lastBarcodeCharTime = 0;

    @Override
    public boolean dispatchKeyEvent(android.view.KeyEvent event) {
        android.view.View currentFocus = getCurrentFocus();
        boolean isInputFocused = currentFocus instanceof android.widget.EditText;

        androidx.fragment.app.Fragment targetFrag = getSupportFragmentManager().findFragmentById(R.id.fragmentContainer);
        if (targetFrag == null) {
            targetFrag = activeFragment;
        }

        if (!isInputFocused && targetFrag instanceof com.sparkflow.quickmart.admin.util.BarcodeScanReceiver) {
            int action = event.getAction();
            int keyCode = event.getKeyCode();

            if (action == android.view.KeyEvent.ACTION_DOWN) {
                long now = System.currentTimeMillis();

                // If gap between characters is more than 400ms, start a fresh buffer
                if (now - lastBarcodeCharTime > 400) {
                    barcodeBuffer.setLength(0);
                }
                lastBarcodeCharTime = now;

                if (keyCode == android.view.KeyEvent.KEYCODE_ENTER) {
                    String scannedCode = barcodeBuffer.toString().trim();
                    barcodeBuffer.setLength(0);
                    if (!scannedCode.isEmpty()) {
                        ((com.sparkflow.quickmart.admin.util.BarcodeScanReceiver) targetFrag).onBarcodeScanned(scannedCode);
                        return true;
                    }
                } else {
                    char unicodeChar = (char) event.getUnicodeChar();
                    if (Character.isLetterOrDigit(unicodeChar) || unicodeChar == '-' || unicodeChar == '_') {
                        barcodeBuffer.append(unicodeChar);
                        return true;
                    }
                }
            } else if (action == android.view.KeyEvent.ACTION_UP) {
                if (keyCode == android.view.KeyEvent.KEYCODE_ENTER) {
                    return true;
                }
                char unicodeChar = (char) event.getUnicodeChar();
                if (Character.isLetterOrDigit(unicodeChar) || unicodeChar == '-' || unicodeChar == '_') {
                    return true;
                }
            }
        }
        return super.dispatchKeyEvent(event);
    }
}