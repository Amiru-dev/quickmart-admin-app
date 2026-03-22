package com.sparkflow.quickmart.admin.ui.rider;

import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.sparkflow.quickmart.admin.R;
import com.sparkflow.quickmart.admin.adapter.RiderAdapter;
import com.sparkflow.quickmart.admin.data.api.ApiClient;
import com.sparkflow.quickmart.admin.data.model.ApiResponse;
import com.sparkflow.quickmart.admin.data.model.RiderResponse;
import com.sparkflow.quickmart.admin.util.EmptyStateHelper;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class PendingRidersActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private SwipeRefreshLayout swipeRefresh;
    private RiderAdapter adapter;
    private List<RiderResponse> riderList = new ArrayList<>();
    private EmptyStateHelper emptyStateHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_pending_riders);

        Toolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());

        swipeRefresh = findViewById(R.id.swipeRefresh);
        recyclerView = findViewById(R.id.recyclerView);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new RiderAdapter(this, riderList);
        recyclerView.setAdapter(adapter);

        swipeRefresh.setColorSchemeResources(R.color.primary);
        swipeRefresh.setOnRefreshListener(this::loadPendingRiders);
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadPendingRiders();
    }

    private void loadPendingRiders() {
        swipeRefresh.setRefreshing(true);
        if (emptyStateHelper != null) emptyStateHelper.hide();

        ApiClient.getApiService().getPendingRiders().enqueue(new Callback<ApiResponse<List<RiderResponse>>>() {
            @Override
            public void onResponse(Call<ApiResponse<List<RiderResponse>>> call,
                                   Response<ApiResponse<List<RiderResponse>>> response) {
                swipeRefresh.setRefreshing(false);
                if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                    riderList.clear();
                    riderList.addAll(response.body().getData());
                    adapter.notifyDataSetChanged();

                    if (riderList.isEmpty()) {
                        recyclerView.setVisibility(View.GONE);
                        ensureEmptyState();
                        emptyStateHelper.show(
                                "No Pending Riders",
                                "All rider registrations have been\nreviewed. Great job! 🎉",
                                "Refresh",
                                v -> loadPendingRiders()
                        );
                    } else {
                        recyclerView.setVisibility(View.VISIBLE);
                        if (emptyStateHelper != null) emptyStateHelper.hide();
                    }
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<List<RiderResponse>>> call, Throwable t) {
                swipeRefresh.setRefreshing(false);
                if (riderList.isEmpty()) {
                    ensureEmptyState();
                    emptyStateHelper.show(
                            "Connection Error",
                            "Could not load pending riders.\nPlease check your connection.",
                            "Try Again",
                            v -> loadPendingRiders()
                    );
                } else {
                    Toast.makeText(PendingRidersActivity.this, "Failed to refresh", Toast.LENGTH_SHORT).show();
                }
            }
        });
    }

    private void ensureEmptyState() {
        if (emptyStateHelper == null) {
            View root = findViewById(android.R.id.content);
            emptyStateHelper = new EmptyStateHelper(root);
        }
    }
}