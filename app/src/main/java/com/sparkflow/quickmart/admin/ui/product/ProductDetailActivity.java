package com.sparkflow.quickmart.admin.ui.product;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.bumptech.glide.Glide;
import com.sparkflow.quickmart.admin.R;
import com.sparkflow.quickmart.admin.data.api.ApiClient;
import com.sparkflow.quickmart.admin.data.model.ApiResponse;
import com.sparkflow.quickmart.admin.data.model.ProductResponse;
import com.sparkflow.quickmart.admin.util.Constants;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ProductDetailActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_product_detail);

        Toolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());

        long productId = getIntent().getLongExtra(Constants.EXTRA_PRODUCT_ID, -1);
        if (productId > 0) loadProduct(productId);

        findViewById(R.id.btnEdit).setOnClickListener(v -> {
            Intent intent = new Intent(this, AddEditProductActivity.class);
            intent.putExtra(Constants.EXTRA_PRODUCT_ID, productId);
            startActivity(intent);
        });
    }

    private void loadProduct(long id) {
        ApiClient.getApiService().getProduct(id, null).enqueue(new Callback<ApiResponse<ProductResponse>>() {
            @Override
            public void onResponse(Call<ApiResponse<ProductResponse>> call,
                                   Response<ApiResponse<ProductResponse>> response) {
                if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                    displayProduct(response.body().getData());
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<ProductResponse>> call, Throwable t) {
            }
        });
    }

    private void displayProduct(ProductResponse p) {
        ((Toolbar) findViewById(R.id.toolbar)).setTitle(p.getName());
        ((TextView) findViewById(R.id.tvName)).setText(p.getName());
        ((TextView) findViewById(R.id.tvCategory)).setText(p.getCategoryName());
        ((TextView) findViewById(R.id.tvPrice)).setText("LKR " + (p.getPrice() != null ? p.getPrice().toPlainString() : "0"));
        ((TextView) findViewById(R.id.tvDescription)).setText(p.getDescription());
        ((TextView) findViewById(R.id.tvStock)).setText("Stock: " + p.getStockQuantity());
        ((TextView) findViewById(R.id.tvBarcode)).setText("Barcode: " + (p.getBarcode() != null ? p.getBarcode() : "N/A"));

        Glide.with(this).load(p.getImageUrl())
                .placeholder(android.R.drawable.ic_menu_gallery)
                .into((ImageView) findViewById(R.id.ivProduct));
    }
}