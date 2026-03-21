package com.sparkflow.quickmart.admin.ui.order;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.cardview.widget.CardView;

import com.bumptech.glide.Glide;
import com.google.android.material.button.MaterialButton;
import com.sparkflow.quickmart.admin.R;
import com.sparkflow.quickmart.admin.data.api.ApiClient;
import com.sparkflow.quickmart.admin.data.model.ApiResponse;
import com.sparkflow.quickmart.admin.data.model.OrderItemResponse;
import com.sparkflow.quickmart.admin.data.model.OrderResponse;
import com.sparkflow.quickmart.admin.data.preferences.PreferenceManager;
import com.sparkflow.quickmart.admin.util.Constants;

import java.util.HashMap;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class OrderDetailActivity extends AppCompatActivity {

    private long orderId;
    private OrderResponse currentOrder;

    private TextView tvOrderNumber, tvStatus, tvOrderDate;
    private TextView tvCustomerName, tvCustomerPhone, tvDeliveryAddress;
    private CardView cardRider;
    private TextView tvRiderName, tvRiderPhone;
    private LinearLayout llOrderItems;
    private TextView tvSubtotal, tvDeliveryCharge, tvDiscount, tvTotal, tvPayment;
    private MaterialButton btnUpdateStatus, btnAssignRider;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_order_detail);

        Toolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());

        orderId = getIntent().getLongExtra(Constants.EXTRA_ORDER_ID, -1);
        initViews();
        setupListeners();
    }

    private void initViews() {
        tvOrderNumber = findViewById(R.id.tvOrderNumber);
        tvStatus = findViewById(R.id.tvStatus);
        tvOrderDate = findViewById(R.id.tvOrderDate);
        tvCustomerName = findViewById(R.id.tvCustomerName);
        tvCustomerPhone = findViewById(R.id.tvCustomerPhone);
        tvDeliveryAddress = findViewById(R.id.tvDeliveryAddress);
        cardRider = findViewById(R.id.cardRider);
        tvRiderName = findViewById(R.id.tvRiderName);
        tvRiderPhone = findViewById(R.id.tvRiderPhone);
        llOrderItems = findViewById(R.id.llOrderItems);
        tvSubtotal = findViewById(R.id.tvSubtotal);
        tvDeliveryCharge = findViewById(R.id.tvDeliveryCharge);
        tvDiscount = findViewById(R.id.tvDiscount);
        tvTotal = findViewById(R.id.tvTotal);
        tvPayment = findViewById(R.id.tvPayment);
        btnUpdateStatus = findViewById(R.id.btnUpdateStatus);
        btnAssignRider = findViewById(R.id.btnAssignRider);
    }

    private void setupListeners() {
        btnUpdateStatus.setOnClickListener(v -> showStatusDialog());
        btnAssignRider.setOnClickListener(v -> {
            Intent intent = new Intent(this, AssignRiderActivity.class);
            intent.putExtra(Constants.EXTRA_ORDER_ID, orderId);
            startActivity(intent);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (orderId > 0) loadOrder();
    }

    private void loadOrder() {
        ApiClient.getApiService().getOrder(orderId).enqueue(new Callback<ApiResponse<OrderResponse>>() {
            @Override
            public void onResponse(Call<ApiResponse<OrderResponse>> call,
                                   Response<ApiResponse<OrderResponse>> response) {
                if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                    currentOrder = response.body().getData();
                    displayOrder(currentOrder);
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<OrderResponse>> call, Throwable t) {
                Toast.makeText(OrderDetailActivity.this, "Failed to load order", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void displayOrder(OrderResponse order) {
        tvOrderNumber.setText("#" + order.getOrderNumber());
        tvStatus.setText(order.getOrderStatus());
        tvOrderDate.setText(order.getOrderedAt() != null ? order.getOrderedAt() : "");

        tvCustomerName.setText(order.getCustomerName());
        tvCustomerPhone.setText(order.getCustomerPhone());
        tvDeliveryAddress.setText("📍 " + order.getDeliveryAddress());

        if (order.getRiderId() != null) {
            cardRider.setVisibility(View.VISIBLE);
            tvRiderName.setText(order.getRiderName());
            tvRiderPhone.setText(order.getRiderPhone());
        } else {
            cardRider.setVisibility(View.GONE);
        }

        tvSubtotal.setText("LKR " + safeAmount(order.getSubtotal()));
        tvDeliveryCharge.setText("LKR " + safeAmount(order.getDeliveryCharge()));
        tvDiscount.setText("- LKR " + safeAmount(order.getDiscountAmount()));
        tvTotal.setText("LKR " + safeAmount(order.getTotalAmount()));
        tvPayment.setText(order.getPaymentMethod() + " (" + order.getPaymentStatus() + ")");

        // Order items
        llOrderItems.removeAllViews();
        if (order.getItems() != null) {
            for (OrderItemResponse item : order.getItems()) {
                addOrderItemView(item);
            }
        }

        // Hide assign rider if already delivered/cancelled
        String status = order.getOrderStatus();
        if ("DELIVERED".equals(status) || "CANCELLED".equals(status)) {
            btnUpdateStatus.setVisibility(View.GONE);
            btnAssignRider.setVisibility(View.GONE);
        }
    }

    private void addOrderItemView(OrderItemResponse item) {
        View view = LayoutInflater.from(this).inflate(R.layout.item_order_product, llOrderItems, false);

        ImageView iv = view.findViewById(R.id.ivProduct);
        TextView tvName = view.findViewById(R.id.tvName);
        TextView tvQty = view.findViewById(R.id.tvQty);
        TextView tvPrice = view.findViewById(R.id.tvPrice);

        tvName.setText(item.getProductName());
        tvQty.setText("x" + item.getQuantity());
        tvPrice.setText("LKR " + safeAmount(item.getSubtotal()));

        Glide.with(this).load(item.getProductImageUrl())
                .placeholder(android.R.drawable.ic_menu_gallery)
                .into(iv);

        llOrderItems.addView(view);
    }

    private void showStatusDialog() {
        String[] statuses = {"CONFIRMED", "PACKED", "ASSIGNED", "PICKED_UP", "OUT_FOR_DELIVERY", "DELIVERED", "CANCELLED"};

        new AlertDialog.Builder(this)
                .setTitle("Update Status")
                .setItems(statuses, (d, which) -> updateStatus(statuses[which]))
                .show();
    }

    private void updateStatus(String status) {
        Map<String, Object> body = new HashMap<>();
        body.put("status", status);
        body.put("updatedBy", PreferenceManager.getInstance().getUserId());

        ApiClient.getApiService().updateOrderStatus(orderId, body).enqueue(new Callback<ApiResponse<OrderResponse>>() {
            @Override
            public void onResponse(Call<ApiResponse<OrderResponse>> call,
                                   Response<ApiResponse<OrderResponse>> response) {
                if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                    Toast.makeText(OrderDetailActivity.this, "Status updated", Toast.LENGTH_SHORT).show();
                    loadOrder();
                } else {
                    Toast.makeText(OrderDetailActivity.this, "Failed to update", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<OrderResponse>> call, Throwable t) {
                Toast.makeText(OrderDetailActivity.this, "Error", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private String safeAmount(java.math.BigDecimal val) {
        return val != null ? val.toPlainString() : "0.00";
    }
}