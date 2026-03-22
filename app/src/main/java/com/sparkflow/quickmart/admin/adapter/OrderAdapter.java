package com.sparkflow.quickmart.admin.adapter;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import com.sparkflow.quickmart.admin.R;
import com.sparkflow.quickmart.admin.data.model.OrderResponse;
import com.sparkflow.quickmart.admin.ui.order.OrderDetailActivity;
import com.sparkflow.quickmart.admin.util.Constants;

import java.util.List;

public class OrderAdapter extends RecyclerView.Adapter<OrderAdapter.ViewHolder> {

    private final Context context;
    private final List<OrderResponse> orders;

    public OrderAdapter(Context context, List<OrderResponse> orders) {
        this.context = context;
        this.orders = orders;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_order, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        OrderResponse order = orders.get(position);

        holder.tvOrderNumber.setText("#" + order.getOrderNumber());
        holder.tvCustomerName.setText(order.getCustomerName() +
                " • " + (order.getItems() != null ? order.getItems().size() : 0) + " items");
        holder.tvAmount.setText("LKR " + (order.getTotalAmount() != null ? order.getTotalAmount().toPlainString() : "0"));
        holder.tvStatus.setText(formatStatus(order.getOrderStatus()));
        holder.tvPayment.setText(formatPayment(order.getPaymentMethod()) + " • " + formatDate(order.getOrderedAt()));

        int statusColor = getStatusColor(order.getOrderStatus());
        holder.tvStatus.setTextColor(context.getColor(statusColor));

        holder.card.setOnClickListener(v -> {
            Intent intent = new Intent(context, OrderDetailActivity.class);
            intent.putExtra(Constants.EXTRA_ORDER_ID, order.getId());
            context.startActivity(intent);
        });
    }

    private String formatStatus(String status) {
        if (status == null) return "";
        return status.replace("_", " ");
    }

    private String formatPayment(String method) {
        if ("COD".equals(method)) return "💵 COD";
        if ("PAYHERE".equals(method)) return "💳 PayHere";
        return method != null ? method : "";
    }

    private String formatDate(String dateStr) {
        if (dateStr == null) return "";
        try {
            String[] parts = dateStr.split("T");
            return parts[0];
        } catch (Exception e) {
            return dateStr.length() > 10 ? dateStr.substring(0, 10) : dateStr;
        }
    }

    @Override
    public int getItemCount() {
        return orders.size();
    }

    private int getStatusColor(String status) {
        if (status == null) return R.color.text_secondary_light;
        switch (status) {
            case "PENDING":
                return R.color.status_pending;
            case "CONFIRMED":
                return R.color.status_confirmed;
            case "PACKED":
                return R.color.status_packed;
            case "ASSIGNED":
                return R.color.status_assigned;
            case "OUT_FOR_DELIVERY":
                return R.color.status_out_for_delivery;
            case "DELIVERED":
                return R.color.status_delivered;
            case "CANCELLED":
                return R.color.status_cancelled;
            default:
                return R.color.text_secondary_light;
        }
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        CardView card;
        TextView tvOrderNumber, tvCustomerName, tvAmount, tvStatus, tvPayment;

        ViewHolder(View v) {
            super(v);
            card = v.findViewById(R.id.card);
            tvOrderNumber = v.findViewById(R.id.tvOrderNumber);
            tvCustomerName = v.findViewById(R.id.tvCustomerName);
            tvAmount = v.findViewById(R.id.tvAmount);
            tvStatus = v.findViewById(R.id.tvStatus);
            tvPayment = v.findViewById(R.id.tvPayment);
        }
    }
}