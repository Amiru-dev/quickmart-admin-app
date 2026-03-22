package com.sparkflow.quickmart.admin.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.content.Intent;

import com.sparkflow.quickmart.admin.data.api.ApiClient;
import com.sparkflow.quickmart.admin.data.model.ApiResponse;
import com.sparkflow.quickmart.admin.util.Constants;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import com.sparkflow.quickmart.admin.R;
import com.sparkflow.quickmart.admin.data.model.NotificationResponse;

import java.util.List;

public class NotificationAdapter extends RecyclerView.Adapter<NotificationAdapter.ViewHolder> {

    private final Context context;
    private final List<NotificationResponse> notifications;

    public NotificationAdapter(Context context, List<NotificationResponse> notifications) {
        this.context = context;
        this.notifications = notifications;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new ViewHolder(LayoutInflater.from(context).inflate(R.layout.item_notification, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        NotificationResponse n = notifications.get(position);
        holder.tvTitle.setText(n.getTitle());
        holder.tvMessage.setText(n.getMessage());
        holder.tvTime.setText(formatTime(n.getCreatedAt()));

        boolean isRead = n.getIsRead() != null && n.getIsRead();
        holder.card.setAlpha(isRead ? 0.7f : 1.0f);
        holder.card.setCardElevation(isRead ? 1f : 4f);

        holder.card.setOnClickListener(v -> {
            // Mark as read
            ApiClient.getApiService().markNotificationRead(n.getId())
                    .enqueue(new retrofit2.Callback<ApiResponse<Void>>() {
                        @Override
                        public void onResponse(retrofit2.Call<ApiResponse<Void>> call,
                                               retrofit2.Response<ApiResponse<Void>> response) {
                        }

                        @Override
                        public void onFailure(retrofit2.Call<ApiResponse<Void>> call, Throwable t) {
                        }
                    });

            // Navigate to order if reference exists
            if (n.getReferenceId() != null && ("ORDER".equals(n.getType()) || "PAYMENT".equals(n.getType()))) {
                Intent intent = new Intent(context, com.sparkflow.quickmart.admin.ui.order.OrderDetailActivity.class);
                intent.putExtra(Constants.EXTRA_ORDER_ID, n.getReferenceId());
                context.startActivity(intent);
            }
        });
    }

    private String formatTime(String dateStr) {
        if (dateStr == null) return "";
        try {
            String[] parts = dateStr.split("T");
            if (parts.length >= 2) {
                return parts[0] + " " + parts[1].substring(0, 5);
            }
            return dateStr;
        } catch (Exception e) {
            return dateStr;
        }
    }

    @Override
    public int getItemCount() {
        return notifications.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        CardView card;
        TextView tvTitle, tvMessage, tvTime;

        ViewHolder(View v) {
            super(v);
            card = v.findViewById(R.id.card);
            tvTitle = v.findViewById(R.id.tvTitle);
            tvMessage = v.findViewById(R.id.tvMessage);
            tvTime = v.findViewById(R.id.tvTime);
        }
    }
}