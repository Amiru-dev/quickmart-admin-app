package com.sparkflow.quickmart.admin.ui.rider;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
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

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class PendingRidersActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private SwipeRefreshLayout swipeRefresh;
    private TextView tvEmpty;
    private RiderAdapter adapter;
    private List<RiderResponse> riderList = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_pending_riders);

        Toolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());

        swipeRefresh = findViewById(R.id.swipeRefresh);
        recyclerView = findViewById(R.id.recyclerView);
        tvEmpty = findViewById(R.id.tvEmpty);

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
        ApiClient.getApiService().getPendingRiders().enqueue(new Callback<ApiResponse<List<RiderResponse>>>() {
            @Override
            public void onResponse(Call<ApiResponse<List<RiderResponse>>> call,
                                   Response<ApiResponse<List<RiderResponse>>> response) {
                swipeRefresh.setRefreshing(false);
                if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                    riderList.clear();
                    riderList.addAll(response.body().getData());
                    adapter.notifyDataSetChanged();
                    tvEmpty.setVisibility(riderList.isEmpty() ? View.VISIBLE : View.GONE);
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<List<RiderResponse>>> call, Throwable t) {
                swipeRefresh.setRefreshing(false);
                Toast.makeText(PendingRidersActivity.this, "Failed to load", Toast.LENGTH_SHORT).show();
            }
        });
    }
}