package com.sparkflow.quickmart.admin.ui.category;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.sparkflow.quickmart.admin.R;
import com.sparkflow.quickmart.admin.adapter.CategoryAdapter;
import com.sparkflow.quickmart.admin.data.api.ApiClient;
import com.sparkflow.quickmart.admin.data.model.ApiResponse;
import com.sparkflow.quickmart.admin.data.model.CategoryResponse;
import com.sparkflow.quickmart.admin.util.EmptyStateHelper;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class CategoriesActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private SwipeRefreshLayout swipeRefresh;
    private TextView tvEmpty;
    private CategoryAdapter adapter;
    private List<CategoryResponse> categoryList = new ArrayList<>();
    private EmptyStateHelper emptyStateHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_categories);

        Toolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());

        swipeRefresh = findViewById(R.id.swipeRefresh);
        recyclerView = findViewById(R.id.recyclerView);
        tvEmpty = findViewById(R.id.tvEmpty);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new CategoryAdapter(this, categoryList);
        adapter.setOnDeleteListener(this::confirmDelete);
        recyclerView.setAdapter(adapter);

        swipeRefresh.setColorSchemeResources(R.color.primary);
        swipeRefresh.setOnRefreshListener(this::loadCategories);

        findViewById(R.id.fab).setOnClickListener(v ->
                startActivity(new Intent(this, AddEditCategoryActivity.class)));

        emptyStateHelper = new EmptyStateHelper(findViewById(android.R.id.content));

        loadCategories();
    }

    private void loadCategories() {
        swipeRefresh.setRefreshing(true);
        if (emptyStateHelper != null) emptyStateHelper.hide();

        ApiClient.getApiService().getAllCategories().enqueue(new Callback<ApiResponse<List<CategoryResponse>>>() {
            @Override
            public void onResponse(Call<ApiResponse<List<CategoryResponse>>> call,
                                   Response<ApiResponse<List<CategoryResponse>>> response) {
                swipeRefresh.setRefreshing(false);
                if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                    categoryList.clear();
                    categoryList.addAll(response.body().getData());
                    adapter.notifyDataSetChanged();

                    if (categoryList.isEmpty()) {
                        recyclerView.setVisibility(View.GONE);
                        emptyStateHelper.show(
                                "No Categories",
                                "Create categories to organize\nyour products.",
                                "Add Category",
                                v -> startActivity(new Intent(CategoriesActivity.this, AddEditCategoryActivity.class))
                        );
                    } else {
                        recyclerView.setVisibility(View.VISIBLE);
                        emptyStateHelper.hide();
                    }
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<List<CategoryResponse>>> call, Throwable t) {
                swipeRefresh.setRefreshing(false);
                if (categoryList.isEmpty()) {
                    emptyStateHelper.show(
                            "Connection Error",
                            "Could not load categories.\nPlease check your connection.",
                            "Try Again",
                            v -> loadCategories()
                    );
                } else {
                    Toast.makeText(CategoriesActivity.this, "Failed to load", Toast.LENGTH_SHORT).show();
                }
            }
        });
    }

    private void confirmDelete(CategoryResponse category, int position) {
        new AlertDialog.Builder(this)
                .setTitle("Delete Category")
                .setMessage("Delete \"" + category.getName() + "\"?")
                .setPositiveButton("Delete", (d, w) -> deleteCategory(category.getId(), position))
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void deleteCategory(long id, int position) {
        ApiClient.getApiService().deleteCategory(id).enqueue(new Callback<ApiResponse<Void>>() {
            @Override
            public void onResponse(Call<ApiResponse<Void>> call, Response<ApiResponse<Void>> response) {
                if (response.isSuccessful()) {
                    categoryList.remove(position);
                    adapter.notifyItemRemoved(position);
                    Toast.makeText(CategoriesActivity.this, "Deleted", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<Void>> call, Throwable t) {
                Toast.makeText(CategoriesActivity.this, "Failed", Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadCategories();
    }
}