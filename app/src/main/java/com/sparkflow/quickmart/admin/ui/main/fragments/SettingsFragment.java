package com.sparkflow.quickmart.admin.ui.main.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.sparkflow.quickmart.admin.R;
import com.sparkflow.quickmart.admin.data.api.ApiClient;
import com.sparkflow.quickmart.admin.data.model.ApiResponse;
import com.sparkflow.quickmart.admin.data.model.UpdateSettingRequest;
import com.sparkflow.quickmart.admin.data.preferences.PreferenceManager;
import com.sparkflow.quickmart.admin.ui.analytics.AnalyticsActivity;
import com.sparkflow.quickmart.admin.ui.report.ReportActivity;
import com.sparkflow.quickmart.admin.ui.auth.LoginActivity;
import com.sparkflow.quickmart.admin.ui.notifications.NotificationsActivity;

import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class SettingsFragment extends Fragment {

    private TextInputEditText etAdminPhone;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_settings, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        etAdminPhone = view.findViewById(R.id.etAdminPhone);
        MaterialButton btnSavePhone = view.findViewById(R.id.btnSavePhone);
        MaterialButton btnLogout = view.findViewById(R.id.btnLogout);
        View btnNotifications = view.findViewById(R.id.btnNotifications);
        View btnAnalytics = view.findViewById(R.id.btnAnalytics);

        loadSettings();

        btnSavePhone.setOnClickListener(v -> saveAdminPhone());

        btnNotifications.setOnClickListener(v ->
                startActivity(new Intent(requireContext(), NotificationsActivity.class)));

        btnAnalytics.setOnClickListener(v ->
                startActivity(new Intent(requireContext(), AnalyticsActivity.class)));

        View btnReports = view.findViewById(R.id.btnReports);
        btnReports.setOnClickListener(v ->
                startActivity(new Intent(requireContext(), ReportActivity.class)));

        btnLogout.setOnClickListener(v -> showLogoutDialog());
    }

    private void loadSettings() {
        ApiClient.getApiService().getSettings().enqueue(new Callback<ApiResponse<Map<String, String>>>() {
            @Override
            public void onResponse(Call<ApiResponse<Map<String, String>>> call,
                                   Response<ApiResponse<Map<String, String>>> response) {
                if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                    Map<String, String> settings = response.body().getData();
                    if (settings != null) {
                        String phone = settings.get("admin_phone");
                        if (phone != null) {
                            etAdminPhone.setText(phone);
                            PreferenceManager.getInstance().setAdminPhone(phone);
                        }
                    }
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<Map<String, String>>> call, Throwable t) {
            }
        });
    }

    private void saveAdminPhone() {
        String phone = etAdminPhone.getText() != null ? etAdminPhone.getText().toString().trim() : "";
        if (TextUtils.isEmpty(phone)) {
            Toast.makeText(requireContext(), "Enter phone number", Toast.LENGTH_SHORT).show();
            return;
        }

        UpdateSettingRequest request = new UpdateSettingRequest("admin_phone", phone);
        ApiClient.getApiService().updateSetting(request).enqueue(new Callback<ApiResponse<Void>>() {
            @Override
            public void onResponse(Call<ApiResponse<Void>> call, Response<ApiResponse<Void>> response) {
                if (response.isSuccessful()) {
                    PreferenceManager.getInstance().setAdminPhone(phone);
                    Toast.makeText(requireContext(), "Phone saved", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<Void>> call, Throwable t) {
                Toast.makeText(requireContext(), "Failed to save", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void showLogoutDialog() {
        new AlertDialog.Builder(requireContext())
                .setTitle(R.string.logout)
                .setMessage(R.string.logout_confirm)
                .setPositiveButton(R.string.yes, (d, w) -> {
                    PreferenceManager.getInstance().logout();
                    Intent intent = new Intent(requireContext(), LoginActivity.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                })
                .setNegativeButton(R.string.no, null)
                .show();
    }
}