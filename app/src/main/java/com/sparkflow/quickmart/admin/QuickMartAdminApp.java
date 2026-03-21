package com.sparkflow.quickmart.admin;

import android.app.Application;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.os.Build;

import com.sparkflow.quickmart.admin.data.preferences.PreferenceManager;
import com.sparkflow.quickmart.admin.util.Constants;

public class QuickMartAdminApp extends Application {

    @Override
    public void onCreate() {
        super.onCreate();
        PreferenceManager.getInstance().init(this);
        createNotificationChannels();
    }

    private void createNotificationChannels() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel ordersChannel = new NotificationChannel(
                    Constants.CHANNEL_ORDERS,
                    "Order Notifications",
                    NotificationManager.IMPORTANCE_HIGH
            );
            ordersChannel.setDescription("Notifications for new orders and order updates");
            ordersChannel.enableVibration(true);

            NotificationChannel systemChannel = new NotificationChannel(
                    Constants.CHANNEL_SYSTEM,
                    "System Notifications",
                    NotificationManager.IMPORTANCE_DEFAULT
            );
            systemChannel.setDescription("System notifications and alerts");

            NotificationManager manager = getSystemService(NotificationManager.class);
            if (manager != null) {
                manager.createNotificationChannel(ordersChannel);
                manager.createNotificationChannel(systemChannel);
            }
        }
    }
}