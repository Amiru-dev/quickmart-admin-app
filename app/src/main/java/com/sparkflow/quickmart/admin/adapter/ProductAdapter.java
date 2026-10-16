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
import com.sparkflow.quickmart.admin.data.model.ProductResponse;
import com.sparkflow.quickmart.admin.ui.product.AddEditProductActivity;
import com.sparkflow.quickmart.admin.util.Constants;

import java.util.List;

public class ProductAdapter extends RecyclerView.Adapter<ProductAdapter.ViewHolder> {

    private final Context context;
    private final List<ProductResponse> products;

    public ProductAdapter(Context context, List<ProductResponse> products) {
        this.context = context;
        this.products = products;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_product, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        ProductResponse product = products.get(position);

        holder.tvName.setText(product.getName());
        holder.tvCategory.setText(product.getCategoryName());
        holder.tvPrice.setText("LKR " + (product.getPrice() != null ? product.getPrice().toPlainString() : "0"));
        holder.tvStock.setText("Stock: " + (product.getStockQuantity() != null ? product.getStockQuantity() : 0));

        if (product.getBarcode() != null && !product.getBarcode().trim().isEmpty()) {
            holder.tvBarcode.setVisibility(View.VISIBLE);
            holder.tvBarcode.setText("🏷️ " + product.getBarcode());
        } else {
            holder.tvBarcode.setVisibility(View.GONE);
        }

        Glide.with(context).load(product.getImageUrl())
                .placeholder(android.R.drawable.ic_menu_gallery)
                .into(holder.ivProduct);

        holder.card.setOnClickListener(v -> {
            Intent intent = new Intent(context, AddEditProductActivity.class);
            intent.putExtra(Constants.EXTRA_PRODUCT_ID, product.getId());
            context.startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return products.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        CardView card;
        ImageView ivProduct;
        TextView tvName, tvCategory, tvPrice, tvStock, tvBarcode;

        ViewHolder(View v) {
            super(v);
            card = v.findViewById(R.id.card);
            ivProduct = v.findViewById(R.id.ivProduct);
            tvName = v.findViewById(R.id.tvName);
            tvCategory = v.findViewById(R.id.tvCategory);
            tvPrice = v.findViewById(R.id.tvPrice);
            tvStock = v.findViewById(R.id.tvStock);
            tvBarcode = v.findViewById(R.id.tvBarcode);
        }
    }
}