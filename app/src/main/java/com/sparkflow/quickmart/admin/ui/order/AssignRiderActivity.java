package com.sparkflow.quickmart.admin.ui.order;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.sparkflow.quickmart.admin.R;
import com.sparkflow.quickmart.admin.data.api.ApiClient;
import com.sparkflow.quickmart.admin.data.model.ApiResponse;
import com.sparkflow.quickmart.admin.data.model.AssignRiderRequest;
import com.sparkflow.quickmart.admin.data.model.OrderResponse;
import com.sparkflow.quickmart.admin.data.model.RiderResponse;
import com.sparkflow.quickmart.admin.util.Constants;
import com.sparkflow.quickmart.admin.util.EmptyStateHelper;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AssignRiderActivity extends AppCompatActivity {

    private long orderId;
    private RecyclerView recyclerView;
    private ProgressBar progressBar;
    private TextView tvEmpty;
    private List<RiderResponse> riderList = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_assign_rider);

        Toolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());

        orderId = getIntent().getLongExtra(Constants.EXTRA_ORDER_ID, -1);
        recyclerView = findViewById(R.id.recyclerView);
        progressBar = findViewById(R.id.progressBar);
        tvEmpty = findViewById(R.id.tvEmpty);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        loadAvailableRiders();
    }

    private EmptyStateHelper emptyStateHelper;

    private void loadAvailableRiders() {
        progressBar.setVisibility(View.VISIBLE);
        if (emptyStateHelper != null) emptyStateHelper.hide();

        ApiClient.getApiService().getAvailableRiders().enqueue(new Callback<ApiResponse<List<RiderResponse>>>() {
            @Override
            public void onResponse(Call<ApiResponse<List<RiderResponse>>> call,
                                   Response<ApiResponse<List<RiderResponse>>> response) {
                progressBar.setVisibility(View.GONE);
                if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                    riderList.clear();
                    riderList.addAll(response.body().getData());
                    recyclerView.setAdapter(new AssignAdapter());

                    if (riderList.isEmpty()) {
                        recyclerView.setVisibility(View.GONE);
                        ensureEmptyState();
                        emptyStateHelper.show(
                                "No Riders Available",
                                "No riders are currently online.\nPlease wait for riders to come online.",
                                "Refresh",
                                v -> loadAvailableRiders()
                        );
                    } else {
                        recyclerView.setVisibility(View.VISIBLE);
                        if (emptyStateHelper != null) emptyStateHelper.hide();
                    }
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<List<RiderResponse>>> call, Throwable t) {
                progressBar.setVisibility(View.GONE);
                ensureEmptyState();
                emptyStateHelper.show(
                        "Connection Error",
                        "Could not load riders.\nPlease check your connection.",
                        "Try Again",
                        v -> loadAvailableRiders()
                );
            }
        });
    }

    private void ensureEmptyState() {
        if (emptyStateHelper == null) {
            emptyStateHelper = new EmptyStateHelper(findViewById(android.R.id.content));
        }
    }

    private void confirmAssign(RiderResponse rider) {
        new AlertDialog.Builder(this)
                .setTitle("Assign Rider")
                .setMessage("Assign " + rider.getFullName() + " to this order?")
                .setPositiveButton("Assign", (d, w) -> assignRider(rider.getId()))
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void assignRider(long riderId) {
        progressBar.setVisibility(View.VISIBLE);
        ApiClient.getApiService().assignRider(orderId, new AssignRiderRequest(riderId))
                .enqueue(new Callback<ApiResponse<OrderResponse>>() {
                    @Override
                    public void onResponse(Call<ApiResponse<OrderResponse>> call,
                                           Response<ApiResponse<OrderResponse>> response) {
                        progressBar.setVisibility(View.GONE);
                        if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                            Toast.makeText(AssignRiderActivity.this, "Rider assigned!", Toast.LENGTH_SHORT).show();
                            finish();
                        } else {
                            Toast.makeText(AssignRiderActivity.this, "Failed", Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onFailure(Call<ApiResponse<OrderResponse>> call, Throwable t) {
                        progressBar.setVisibility(View.GONE);
                        Toast.makeText(AssignRiderActivity.this, "Error", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private class AssignAdapter extends RecyclerView.Adapter<AssignAdapter.VH> {

        @NonNull
        @Override
        public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            return new VH(LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_assign_rider, parent, false));
        }

        @Override
        public void onBindViewHolder(@NonNull VH holder, int position) {
            RiderResponse rider = riderList.get(position);
            holder.tvName.setText(rider.getFullName());
            holder.tvPhone.setText(rider.getPhone());
            holder.tvDeliveries.setText("Total deliveries: " +
                    (rider.getTotalDeliveries() != null ? rider.getTotalDeliveries() : 0));
            holder.btnAssign.setOnClickListener(v -> confirmAssign(rider));
        }

        @Override
        public int getItemCount() {
            return riderList.size();
        }

        class VH extends RecyclerView.ViewHolder {
            TextView tvName, tvPhone, tvDeliveries;
            MaterialButton btnAssign;

            VH(View v) {
                super(v);
                tvName = v.findViewById(R.id.tvName);
                tvPhone = v.findViewById(R.id.tvPhone);
                tvDeliveries = v.findViewById(R.id.tvDeliveries);
                btnAssign = v.findViewById(R.id.btnAssign);
            }
        }
    }
}