package com.sparkflow.quickmart.admin.data.preferences;

import android.content.Context;
import android.content.SharedPreferences;

public class PreferenceManager {

    private static final String PREF_NAME = "quickmart_admin_prefs";
    private static PreferenceManager instance;
    private SharedPreferences prefs;

    private static final String KEY_IS_LOGGED_IN = "is_logged_in";
    private static final String KEY_AUTH_TOKEN = "auth_token";
    private static final String KEY_USER_ID = "user_id";
    private static final String KEY_FIRST_NAME = "first_name";
    private static final String KEY_LAST_NAME = "last_name";
    private static final String KEY_PHONE = "phone";
    private static final String KEY_ROLE = "role";
    private static final String KEY_PROFILE_IMAGE = "profile_image";
    private static final String KEY_ADMIN_PHONE = "admin_phone";
    private static final String KEY_DEVICE_TOKEN = "device_token";

    private PreferenceManager() {
    }

    public static synchronized PreferenceManager getInstance() {
        if (instance == null) {
            instance = new PreferenceManager();
        }
        return instance;
    }

    public void init(Context context) {
        if (prefs == null) {
            prefs = context.getApplicationContext()
                    .getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        }
    }

    // Login State
    public void setLoggedIn(boolean loggedIn) {
        prefs.edit().putBoolean(KEY_IS_LOGGED_IN, loggedIn).apply();
    }

    public boolean isLoggedIn() {
        return prefs.getBoolean(KEY_IS_LOGGED_IN, false);
    }

    // Auth Token
    public void setAuthToken(String token) {
        prefs.edit().putString(KEY_AUTH_TOKEN, token).apply();
    }

    public String getAuthToken() {
        return prefs.getString(KEY_AUTH_TOKEN, null);
    }

    // User ID
    public void setUserId(long userId) {
        prefs.edit().putLong(KEY_USER_ID, userId).apply();
    }

    public long getUserId() {
        return prefs.getLong(KEY_USER_ID, -1);
    }

    // First Name
    public void setFirstName(String name) {
        prefs.edit().putString(KEY_FIRST_NAME, name).apply();
    }

    public String getFirstName() {
        return prefs.getString(KEY_FIRST_NAME, "Admin");
    }

    // Last Name
    public void setLastName(String name) {
        prefs.edit().putString(KEY_LAST_NAME, name).apply();
    }

    public String getLastName() {
        return prefs.getString(KEY_LAST_NAME, "");
    }

    // Phone
    public void setPhone(String phone) {
        prefs.edit().putString(KEY_PHONE, phone).apply();
    }

    public String getPhone() {
        return prefs.getString(KEY_PHONE, "");
    }

    // Role
    public void setRole(String role) {
        prefs.edit().putString(KEY_ROLE, role).apply();
    }

    public String getRole() {
        return prefs.getString(KEY_ROLE, "ADMIN");
    }

    // Profile Image
    public void setProfileImage(String url) {
        prefs.edit().putString(KEY_PROFILE_IMAGE, url).apply();
    }

    public String getProfileImage() {
        return prefs.getString(KEY_PROFILE_IMAGE, null);
    }

    // Admin Phone (contact number)
    public void setAdminPhone(String phone) {
        prefs.edit().putString(KEY_ADMIN_PHONE, phone).apply();
    }

    public String getAdminPhone() {
        return prefs.getString(KEY_ADMIN_PHONE, "");
    }

    // Device Token
    public void setDeviceToken(String token) {
        prefs.edit().putString(KEY_DEVICE_TOKEN, token).apply();
    }

    public String getDeviceToken() {
        return prefs.getString(KEY_DEVICE_TOKEN, null);
    }

    // Save login data
    public void saveLoginData(long userId, String token, String firstName,
                              String lastName, String phone, String role,
                              String profileImage) {
        SharedPreferences.Editor editor = prefs.edit();
        editor.putBoolean(KEY_IS_LOGGED_IN, true);
        editor.putLong(KEY_USER_ID, userId);
        editor.putString(KEY_AUTH_TOKEN, token);
        editor.putString(KEY_FIRST_NAME, firstName);
        editor.putString(KEY_LAST_NAME, lastName);
        editor.putString(KEY_PHONE, phone);
        editor.putString(KEY_ROLE, role);
        editor.putString(KEY_PROFILE_IMAGE, profileImage);
        editor.apply();
    }

    // Logout
    public void logout() {
        String deviceToken = getDeviceToken();
        prefs.edit().clear().apply();
        if (deviceToken != null) {
            setDeviceToken(deviceToken);
        }
    }

    public String getFullName() {
        return getFirstName() + " " + getLastName();
    }
}