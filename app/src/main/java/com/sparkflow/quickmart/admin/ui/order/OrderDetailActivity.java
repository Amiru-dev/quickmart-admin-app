package com.sparkflow.quickmart.admin.ui.order;

import android.content.Intent;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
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
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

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

    private SwipeRefreshLayout swipeRefresh;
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
        setupSwipeRefresh();
    }

    private void initViews() {
        swipeRefresh = findViewById(R.id.swipeRefresh);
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

    private void setupSwipeRefresh() {
        swipeRefresh.setColorSchemeResources(R.color.primary);
        swipeRefresh.setOnRefreshListener(() -> {
            loadOrder();
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (orderId > 0) loadOrder();
    }

    private void loadOrder() {
        swipeRefresh.setRefreshing(true);

        ApiClient.getApiService().getOrder(orderId).enqueue(new Callback<ApiResponse<OrderResponse>>() {
            @Override
            public void onResponse(Call<ApiResponse<OrderResponse>> call,
                                   Response<ApiResponse<OrderResponse>> response) {
                swipeRefresh.setRefreshing(false);
                if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                    currentOrder = response.body().getData();
                    displayOrder(currentOrder);
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<OrderResponse>> call, Throwable t) {
                swipeRefresh.setRefreshing(false);
                Toast.makeText(OrderDetailActivity.this, "Failed to load order", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void displayOrder(OrderResponse order) {
        tvOrderNumber.setText("#" + order.getOrderNumber());

        // Status with colored badge
        String statusText = order.getOrderStatus() != null ?
                order.getOrderStatus().replace("_", " ") : "";
        tvStatus.setText(statusText);
        applyStatusBadge(order.getOrderStatus());

        // Formatted date
        tvOrderDate.setText("📅 " + formatDate(order.getOrderedAt()));

        // Customer info
        tvCustomerName.setText(order.getCustomerName());
        tvCustomerPhone.setText("📞 " + order.getCustomerPhone());
        tvDeliveryAddress.setText("📍 " + order.getDeliveryAddress());

        // Make phone clickable to call
        tvCustomerPhone.setOnClickListener(v -> {
            Intent callIntent = new Intent(Intent.ACTION_DIAL);
            callIntent.setData(Uri.parse("tel:" + order.getCustomerPhone()));
            startActivity(callIntent);
        });
        tvCustomerPhone.setTextColor(getColor(R.color.primary));

        // Rider info
        if (order.getRiderId() != null) {
            cardRider.setVisibility(View.VISIBLE);
            tvRiderName.setText(order.getRiderName());
            tvRiderPhone.setText("📞 " + order.getRiderPhone());

            // Make rider phone clickable
            tvRiderPhone.setOnClickListener(v -> {
                Intent callIntent = new Intent(Intent.ACTION_DIAL);
                callIntent.setData(Uri.parse("tel:" + order.getRiderPhone()));
                startActivity(callIntent);
            });
            tvRiderPhone.setTextColor(getColor(R.color.primary));
        } else {
            cardRider.setVisibility(View.GONE);
        }

        // Pricing
        tvSubtotal.setText("LKR " + safeAmount(order.getSubtotal()));
        tvDeliveryCharge.setText("LKR " + safeAmount(order.getDeliveryCharge()));
        tvDiscount.setText("- LKR " + safeAmount(order.getDiscountAmount()));
        tvTotal.setText("LKR " + safeAmount(order.getTotalAmount()));

        // Payment with icons
        String paymentIcon = "COD".equals(order.getPaymentMethod()) ? "💵" : "💳";
        String paymentStatusIcon = "PAID".equals(order.getPaymentStatus()) ? " ✅" : " ⏳";
        tvPayment.setText(paymentIcon + " " + order.getPaymentMethod() +
                " (" + order.getPaymentStatus() + ")" + paymentStatusIcon);

        // Order items
        llOrderItems.removeAllViews();
        if (order.getItems() != null) {
            for (OrderItemResponse item : order.getItems()) {
                addOrderItemView(item);
            }
        }

        // Show/hide buttons based on status
        String status = order.getOrderStatus();
        if ("DELIVERED".equals(status) || "CANCELLED".equals(status)) {
            btnUpdateStatus.setVisibility(View.GONE);
            btnAssignRider.setVisibility(View.GONE);
        } else {
            btnUpdateStatus.setVisibility(View.VISIBLE);
            btnAssignRider.setVisibility(View.VISIBLE);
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
        String[] statuses = {"CONFIRMED", "PACKED", "ASSIGNED", "PICKED_UP",
                "OUT_FOR_DELIVERY", "DELIVERED", "CANCELLED"};
        String[] displayNames = {"✅ Confirmed", "📦 Packed", "🏍️ Assigned",
                "📤 Picked Up", "🚚 Out for Delivery", "✔️ Delivered", "❌ Cancelled"};

        new AlertDialog.Builder(this)
                .setTitle("Update Order Status")
                .setItems(displayNames, (d, which) -> {
                    if ("CANCELLED".equals(statuses[which])) {
                        confirmCancel(statuses[which]);
                    } else {
                        updateStatus(statuses[which]);
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void confirmCancel(String status) {
        new AlertDialog.Builder(this)
                .setTitle("Cancel Order")
                .setMessage("Are you sure you want to cancel this order? This cannot be undone.")
                .setPositiveButton("Yes, Cancel", (d, w) -> updateStatus(status))
                .setNegativeButton("No", null)
                .show();
    }

    private void updateStatus(String status) {
        Map<String, Object> body = new HashMap<>();
        body.put("status", status);
        body.put("updatedBy", PreferenceManager.getInstance().getUserId());

        btnUpdateStatus.setEnabled(false);
        btnUpdateStatus.setText("Updating...");

        ApiClient.getApiService().updateOrderStatus(orderId, body).enqueue(new Callback<ApiResponse<OrderResponse>>() {
            @Override
            public void onResponse(Call<ApiResponse<OrderResponse>> call,
                                   Response<ApiResponse<OrderResponse>> response) {
                btnUpdateStatus.setEnabled(true);
                btnUpdateStatus.setText(R.string.update_status);

                if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                    Toast.makeText(OrderDetailActivity.this, "Status updated to " +
                            status.replace("_", " "), Toast.LENGTH_SHORT).show();
                    loadOrder();
                } else {
                    Toast.makeText(OrderDetailActivity.this, "Failed to update status", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<OrderResponse>> call, Throwable t) {
                btnUpdateStatus.setEnabled(true);
                btnUpdateStatus.setText(R.string.update_status);
                Toast.makeText(OrderDetailActivity.this, "Connection error", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void applyStatusBadge(String status) {
        int color;
        switch (status != null ? status : "") {
            case "PENDING":
                color = R.color.status_pending;
                break;
            case "CONFIRMED":
                color = R.color.status_confirmed;
                break;
            case "PACKED":
                color = R.color.status_packed;
                break;
            case "ASSIGNED":
                color = R.color.status_assigned;
                break;
            case "PICKED_UP":
                color = R.color.status_picked_up;
                break;
            case "OUT_FOR_DELIVERY":
                color = R.color.status_out_for_delivery;
                break;
            case "DELIVERED":
                color = R.color.status_delivered;
                break;
            case "CANCELLED":
                color = R.color.status_cancelled;
                break;
            default:
                color = R.color.text_secondary_light;
        }

        int resolvedColor = getColor(color);
        tvStatus.setTextColor(resolvedColor);

        // Create pill-shaped badge background
        GradientDrawable badge = new GradientDrawable();
        badge.setCornerRadius(50f);
        // Semi-transparent background of the status color
        badge.setColor((resolvedColor & 0x00FFFFFF) | 0x20000000);
        badge.setStroke(3, resolvedColor);
        tvStatus.setBackground(badge);
        tvStatus.setPadding(32, 10, 32, 10);
    }

    private String safeAmount(java.math.BigDecimal val) {
        if (val == null) return "0.00";
        return String.format("%,.2f", val);
    }

    private String formatDate(String dateStr) {
        if (dateStr == null) return "";
        try {
            // Input: 2026-03-21T14:30:00
            String[] parts = dateStr.split("T");
            if (parts.length >= 2) {
                String date = parts[0]; // 2026-03-21
                String time = parts[1].length() >= 5 ? parts[1].substring(0, 5) : parts[1]; // 14:30
                return date + " at " + time;
            }
            return dateStr;
        } catch (Exception e) {
            return dateStr;
        }
    }
}