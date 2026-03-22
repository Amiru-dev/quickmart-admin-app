package com.sparkflow.quickmart.admin.ui.notifications;

import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.sparkflow.quickmart.admin.R;
import com.sparkflow.quickmart.admin.adapter.NotificationAdapter;
import com.sparkflow.quickmart.admin.data.api.ApiClient;
import com.sparkflow.quickmart.admin.data.model.ApiResponse;
import com.sparkflow.quickmart.admin.data.model.NotificationResponse;
import com.sparkflow.quickmart.admin.data.preferences.PreferenceManager;
import com.sparkflow.quickmart.admin.util.EmptyStateHelper;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class NotificationsActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private NotificationAdapter adapter;
    private List<NotificationResponse> notifList = new ArrayList<>();
    private EmptyStateHelper emptyStateHelper;
    private View btnMarkAll;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_notifications);

        Toolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());

        recyclerView = findViewById(R.id.recyclerView);
        btnMarkAll = findViewById(R.id.btnMarkAll);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new NotificationAdapter(this, notifList);
        recyclerView.setAdapter(adapter);

        emptyStateHelper = new EmptyStateHelper(findViewById(android.R.id.content));

        btnMarkAll.setOnClickListener(v -> markAllRead());
        loadNotifications();
    }

    private void loadNotifications() {
        if (emptyStateHelper != null) emptyStateHelper.hide();

        long userId = PreferenceManager.getInstance().getUserId();
        ApiClient.getApiService().getNotifications(userId).enqueue(new Callback<ApiResponse<List<NotificationResponse>>>() {
            @Override
            public void onResponse(Call<ApiResponse<List<NotificationResponse>>> call,
                                   Response<ApiResponse<List<NotificationResponse>>> response) {
                if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                    notifList.clear();
                    notifList.addAll(response.body().getData());
                    adapter.notifyDataSetChanged();

                    if (notifList.isEmpty()) {
                        recyclerView.setVisibility(View.GONE);
                        btnMarkAll.setVisibility(View.GONE);
                        emptyStateHelper.show(
                                "All Caught Up! 🎉",
                                "You have no notifications right now.\nWe'll notify you when something happens.",
                                "Refresh",
                                v -> loadNotifications()
                        );
                    } else {
                        recyclerView.setVisibility(View.VISIBLE);
                        btnMarkAll.setVisibility(View.VISIBLE);
                        emptyStateHelper.hide();
                    }
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<List<NotificationResponse>>> call, Throwable t) {
                if (notifList.isEmpty()) {
                    recyclerView.setVisibility(View.GONE);
                    btnMarkAll.setVisibility(View.GONE);
                    emptyStateHelper.show(
                            "Connection Error",
                            "Could not load notifications.\nPlease check your connection.",
                            "Try Again",
                            v -> loadNotifications()
                    );
                } else {
                    Toast.makeText(NotificationsActivity.this, "Failed to refresh", Toast.LENGTH_SHORT).show();
                }
            }
        });
    }

    private void markAllRead() {
        long userId = PreferenceManager.getInstance().getUserId();
        ApiClient.getApiService().markAllRead(userId).enqueue(new Callback<ApiResponse<Void>>() {
            @Override
            public void onResponse(Call<ApiResponse<Void>> call, Response<ApiResponse<Void>> response) {
                Toast.makeText(NotificationsActivity.this, "All marked as read", Toast.LENGTH_SHORT).show();
                loadNotifications();
            }

            @Override
            public void onFailure(Call<ApiResponse<Void>> call, Throwable t) {
            }
        });
    }
}