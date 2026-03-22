package com.sparkflow.quickmart.admin.ui.main;

import android.content.Intent;
import android.content.IntentFilter;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.net.ConnectivityManager;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.sparkflow.quickmart.admin.R;
import com.sparkflow.quickmart.admin.receiver.NetworkChangeReceiver;
import com.sparkflow.quickmart.admin.ui.main.fragments.DashboardFragment;
import com.sparkflow.quickmart.admin.ui.main.fragments.OrdersFragment;
import com.sparkflow.quickmart.admin.ui.main.fragments.ProductsFragment;
import com.sparkflow.quickmart.admin.ui.main.fragments.SettingsFragment;
import com.sparkflow.quickmart.admin.ui.main.fragments.UsersFragment;
import com.sparkflow.quickmart.admin.ui.noInternet.NoInternetActivity;

public class MainActivity extends AppCompatActivity implements SensorEventListener {

    private BottomNavigationView bottomNav;
    private NetworkChangeReceiver networkReceiver;
    private SensorManager sensorManager;
    private Sensor proximitySensor;
    private Sensor lightSensor;
    private Fragment activeFragment;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        initViews();
        setupBottomNav();
        setupSensors();
        registerNetworkReceiver();

        if (savedInstanceState == null) {
            loadFragment(new DashboardFragment());
        }
    }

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

    private void setupSensors() {
        sensorManager = (SensorManager) getSystemService(SENSOR_SERVICE);
        if (sensorManager != null) {
            proximitySensor = sensorManager.getDefaultSensor(Sensor.TYPE_PROXIMITY);
            lightSensor = sensorManager.getDefaultSensor(Sensor.TYPE_LIGHT);
        }
    }

    private void registerNetworkReceiver() {
        networkReceiver = new NetworkChangeReceiver();
        IntentFilter filter = new IntentFilter(ConnectivityManager.CONNECTIVITY_ACTION);
        registerReceiver(networkReceiver, filter);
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
                androidx.appcompat.app.AppCompatDelegate.setDefaultNightMode(
                        androidx.appcompat.app.AppCompatDelegate.MODE_NIGHT_YES);
            } else if (lux > 50 && currentMode != android.content.res.Configuration.UI_MODE_NIGHT_NO) {
                androidx.appcompat.app.AppCompatDelegate.setDefaultNightMode(
                        androidx.appcompat.app.AppCompatDelegate.MODE_NIGHT_NO);
            }
        }
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) {
    }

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
}