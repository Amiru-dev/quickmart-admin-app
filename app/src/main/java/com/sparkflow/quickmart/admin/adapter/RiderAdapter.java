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
import com.sparkflow.quickmart.admin.data.model.RiderResponse;
import com.sparkflow.quickmart.admin.ui.rider.RiderDetailActivity;
import com.sparkflow.quickmart.admin.util.Constants;

import java.util.List;

public class RiderAdapter extends RecyclerView.Adapter<RiderAdapter.ViewHolder> {

    private final Context context;
    private final List<RiderResponse> riders;

    public RiderAdapter(Context context, List<RiderResponse> riders) {
        this.context = context;
        this.riders = riders;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_rider, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        RiderResponse rider = riders.get(position);

        holder.tvName.setText(rider.getFullName());
        holder.tvPhone.setText(rider.getPhone());
        holder.tvStatus.setText(rider.getStatus());

        boolean online = rider.getIsOnline() != null && rider.getIsOnline();
        holder.tvOnline.setText(online ? "🟢 Online" : "🔴 Offline");

        holder.card.setOnClickListener(v -> {
            Intent intent = new Intent(context, RiderDetailActivity.class);
            intent.putExtra(Constants.EXTRA_RIDER_ID, rider.getId());
            context.startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return riders.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        CardView card;
        TextView tvName, tvPhone, tvStatus, tvOnline;

        ViewHolder(View v) {
            super(v);
            card = v.findViewById(R.id.card);
            tvName = v.findViewById(R.id.tvName);
            tvPhone = v.findViewById(R.id.tvPhone);
            tvStatus = v.findViewById(R.id.tvStatus);
            tvOnline = v.findViewById(R.id.tvOnline);
        }
    }
}