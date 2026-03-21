package com.sparkflow.quickmart.admin.adapter;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.sparkflow.quickmart.admin.R;
import com.sparkflow.quickmart.admin.data.model.CategoryResponse;
import com.sparkflow.quickmart.admin.ui.category.AddEditCategoryActivity;
import com.sparkflow.quickmart.admin.util.Constants;

import java.util.List;

public class CategoryAdapter extends RecyclerView.Adapter<CategoryAdapter.ViewHolder> {

    public interface OnDeleteListener {
        void onDelete(CategoryResponse category, int position);
    }

    private final Context context;
    private final List<CategoryResponse> categories;
    private OnDeleteListener deleteListener;

    public CategoryAdapter(Context context, List<CategoryResponse> categories) {
        this.context = context;
        this.categories = categories;
    }

    public void setOnDeleteListener(OnDeleteListener listener) {
        this.deleteListener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_category_admin, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        CategoryResponse cat = categories.get(position);

        holder.tvName.setText(cat.getName());
        holder.tvDescription.setText(cat.getDescription() != null ? cat.getDescription() : "");
        holder.tvProductCount.setText(cat.getProductCount() + " products");
        holder.tvOrder.setText("Order: " + (cat.getDisplayOrder() != null ? cat.getDisplayOrder() : 0));

        Glide.with(context).load(cat.getImageUrl())
                .placeholder(android.R.drawable.ic_menu_gallery)
                .centerCrop()
                .into(holder.ivCategory);

        holder.card.setOnClickListener(v -> {
            Intent intent = new Intent(context, AddEditCategoryActivity.class);
            intent.putExtra(Constants.EXTRA_CATEGORY_ID, cat.getId());
            context.startActivity(intent);
        });

        holder.ivDelete.setOnClickListener(v -> {
            if (deleteListener != null) {
                deleteListener.onDelete(cat, position);
            }
        });
    }

    @Override
    public int getItemCount() {
        return categories.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        CardView card;
        ImageView ivCategory, ivDelete;
        TextView tvName, tvDescription, tvProductCount, tvOrder;

        ViewHolder(View v) {
            super(v);
            card = v.findViewById(R.id.card);
            ivCategory = v.findViewById(R.id.ivCategory);
            ivDelete = v.findViewById(R.id.ivDelete);
            tvName = v.findViewById(R.id.tvName);
            tvDescription = v.findViewById(R.id.tvDescription);
            tvProductCount = v.findViewById(R.id.tvProductCount);
            tvOrder = v.findViewById(R.id.tvOrder);
        }
    }
}