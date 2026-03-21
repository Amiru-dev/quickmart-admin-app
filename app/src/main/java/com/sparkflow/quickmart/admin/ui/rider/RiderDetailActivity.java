package com.sparkflow.quickmart.admin.ui.rider;

import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.bumptech.glide.Glide;
import com.sparkflow.quickmart.admin.R;
import com.sparkflow.quickmart.admin.data.api.ApiClient;
import com.sparkflow.quickmart.admin.data.model.ApiResponse;
import com.sparkflow.quickmart.admin.data.model.RiderResponse;
import com.sparkflow.quickmart.admin.data.preferences.PreferenceManager;
import com.sparkflow.quickmart.admin.util.Constants;

import de.hdodenhof.circleimageview.CircleImageView;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class RiderDetailActivity extends AppCompatActivity {

    private long riderId;
    private CircleImageView ivProfile;
    private TextView tvName, tvPhone, tvStatus, tvNicNumber, tvDeliveries, tvRating;
    private ImageView ivNicFront, ivNicBack, ivLicenseFront, ivLicenseBack;
    private LinearLayout llActions;
    private ProgressBar progressBar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_rider_detail);

        Toolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());

        riderId = getIntent().getLongExtra(Constants.EXTRA_RIDER_ID, -1);
        initViews();
        setupListeners();
        if (riderId > 0) loadRider();
    }

    private void initViews() {
        ivProfile = findViewById(R.id.ivProfile);
        tvName = findViewById(R.id.tvName);
        tvPhone = findViewById(R.id.tvPhone);
        tvStatus = findViewById(R.id.tvStatus);
        tvNicNumber = findViewById(R.id.tvNicNumber);
        tvDeliveries = findViewById(R.id.tvDeliveries);
        tvRating = findViewById(R.id.tvRating);
        ivNicFront = findViewById(R.id.ivNicFront);
        ivNicBack = findViewById(R.id.ivNicBack);
        ivLicenseFront = findViewById(R.id.ivLicenseFront);
        ivLicenseBack = findViewById(R.id.ivLicenseBack);
        llActions = findViewById(R.id.llActions);
        progressBar = findViewById(R.id.progressBar);
    }

    private void setupListeners() {
        findViewById(R.id.btnApprove).setOnClickListener(v ->
                new AlertDialog.Builder(this)
                        .setTitle("Approve Rider")
                        .setMessage("Approve this rider?")
                        .setPositiveButton("Approve", (d, w) -> approveRider())
                        .setNegativeButton("Cancel", null).show());

        findViewById(R.id.btnReject).setOnClickListener(v ->
                new AlertDialog.Builder(this)
                        .setTitle("Reject Rider")
                        .setMessage("Reject this rider?")
                        .setPositiveButton("Reject", (d, w) -> rejectRider())
                        .setNegativeButton("Cancel", null).show());
    }

    private void loadRider() {
        ApiClient.getApiService().getRider(riderId).enqueue(new Callback<ApiResponse<RiderResponse>>() {
            @Override
            public void onResponse(Call<ApiResponse<RiderResponse>> call,
                                   Response<ApiResponse<RiderResponse>> response) {
                if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                    displayRider(response.body().getData());
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<RiderResponse>> call, Throwable t) {
                Toast.makeText(RiderDetailActivity.this, "Failed to load", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void displayRider(RiderResponse rider) {
        tvName.setText(rider.getFullName());
        tvPhone.setText(rider.getPhone());
        tvStatus.setText(rider.getStatus());
        tvNicNumber.setText("NIC: " + (rider.getNicNumber() != null ? rider.getNicNumber() : "N/A"));
        tvDeliveries.setText(String.valueOf(rider.getTotalDeliveries() != null ? rider.getTotalDeliveries() : 0));
        tvRating.setText(String.format("%.1f", rider.getAverageRating() != null ? rider.getAverageRating() : 0.0));

        // Status color
        if ("PENDING".equals(rider.getStatus())) {
            tvStatus.setTextColor(getColor(R.color.status_pending));
        } else if ("ACTIVE".equals(rider.getStatus())) {
            tvStatus.setTextColor(getColor(R.color.success));
            llActions.setVisibility(View.GONE);
        } else if ("REJECTED".equals(rider.getStatus())) {
            tvStatus.setTextColor(getColor(R.color.error));
            llActions.setVisibility(View.GONE);
        }

        loadImage(rider.getProfileImageUrl(), ivProfile);
        loadImage(rider.getNicFrontImageUrl(), ivNicFront);
        loadImage(rider.getNicBackImageUrl(), ivNicBack);
        loadImage(rider.getLicenseFrontImageUrl(), ivLicenseFront);
        loadImage(rider.getLicenseBackImageUrl(), ivLicenseBack);
    }

    private void loadImage(String url, ImageView iv) {
        if (url != null && !url.isEmpty()) {
            Glide.with(this).load(url)
                    .placeholder(android.R.drawable.ic_menu_gallery)
                    .into(iv);
        }
    }

    private void approveRider() {
        progressBar.setVisibility(View.VISIBLE);
        long adminId = PreferenceManager.getInstance().getUserId();
        ApiClient.getApiService().approveRider(riderId, adminId).enqueue(new Callback<ApiResponse<RiderResponse>>() {
            @Override
            public void onResponse(Call<ApiResponse<RiderResponse>> call,
                                   Response<ApiResponse<RiderResponse>> response) {
                progressBar.setVisibility(View.GONE);
                if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                    Toast.makeText(RiderDetailActivity.this, "Rider approved!", Toast.LENGTH_SHORT).show();
                    loadRider();
                } else {
                    Toast.makeText(RiderDetailActivity.this, "Failed", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<RiderResponse>> call, Throwable t) {
                progressBar.setVisibility(View.GONE);
                Toast.makeText(RiderDetailActivity.this, "Error", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void rejectRider() {
        progressBar.setVisibility(View.VISIBLE);
        ApiClient.getApiService().rejectRider(riderId).enqueue(new Callback<ApiResponse<RiderResponse>>() {
            @Override
            public void onResponse(Call<ApiResponse<RiderResponse>> call,
                                   Response<ApiResponse<RiderResponse>> response) {
                progressBar.setVisibility(View.GONE);
                if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                    Toast.makeText(RiderDetailActivity.this, "Rider rejected", Toast.LENGTH_SHORT).show();
                    loadRider();
                } else {
                    Toast.makeText(RiderDetailActivity.this, "Failed", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<RiderResponse>> call, Throwable t) {
                progressBar.setVisibility(View.GONE);
                Toast.makeText(RiderDetailActivity.this, "Error", Toast.LENGTH_SHORT).show();
            }
        });
    }
}