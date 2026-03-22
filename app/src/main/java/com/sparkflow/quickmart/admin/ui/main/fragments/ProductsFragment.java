package com.sparkflow.quickmart.admin.ui.main.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.sparkflow.quickmart.admin.R;
import com.sparkflow.quickmart.admin.adapter.ProductAdapter;
import com.sparkflow.quickmart.admin.data.api.ApiClient;
import com.sparkflow.quickmart.admin.data.model.ApiResponse;
import com.sparkflow.quickmart.admin.data.model.ProductResponse;
import com.sparkflow.quickmart.admin.ui.product.AddEditProductActivity;
import com.sparkflow.quickmart.admin.util.EmptyStateHelper;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ProductsFragment extends Fragment {

    private RecyclerView recyclerView;
    private SwipeRefreshLayout swipeRefresh;
    private ProductAdapter adapter;
    private List<ProductResponse> productList = new ArrayList<>();
    private EmptyStateHelper emptyStateHelper;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_list_fab, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        swipeRefresh = view.findViewById(R.id.swipeRefresh);
        recyclerView = view.findViewById(R.id.recyclerView);

        TextView tvTitle = view.findViewById(R.id.tvTitle);
        tvTitle.setText(R.string.products);

        emptyStateHelper = new EmptyStateHelper(view);

        view.findViewById(R.id.fab).setOnClickListener(v ->
                startActivity(new Intent(requireContext(), AddEditProductActivity.class)));

        recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        adapter = new ProductAdapter(requireContext(), productList);
        recyclerView.setAdapter(adapter);

        swipeRefresh.setColorSchemeResources(R.color.primary);
        swipeRefresh.setOnRefreshListener(this::loadProducts);

        loadProducts();
    }

    private void loadProducts() {
        swipeRefresh.setRefreshing(true);
        emptyStateHelper.hide();

        ApiClient.getApiService().getAllProducts().enqueue(new Callback<ApiResponse<List<ProductResponse>>>() {
            @Override
            public void onResponse(Call<ApiResponse<List<ProductResponse>>> call,
                                   Response<ApiResponse<List<ProductResponse>>> response) {
                swipeRefresh.setRefreshing(false);
                if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                    productList.clear();
                    productList.addAll(response.body().getData());
                    adapter.notifyDataSetChanged();

                    if (productList.isEmpty()) {
                        recyclerView.setVisibility(View.GONE);
                        emptyStateHelper.show(
                                "No Products",
                                "Add your first product to\nstart selling.",
                                "Add Product",
                                v -> startActivity(new Intent(requireContext(), AddEditProductActivity.class))
                        );
                    } else {
                        recyclerView.setVisibility(View.VISIBLE);
                        emptyStateHelper.hide();
                    }
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<List<ProductResponse>>> call, Throwable t) {
                swipeRefresh.setRefreshing(false);
                if (productList.isEmpty()) {
                    emptyStateHelper.show(
                            "Connection Error",
                            "Could not load products.\nPlease check your connection.",
                            "Try Again",
                            v -> loadProducts()
                    );
                } else {
                    Toast.makeText(requireContext(), "Failed to refresh", Toast.LENGTH_SHORT).show();
                }
            }
        });
    }

    @Override
    public void onResume() {
        super.onResume();
        loadProducts();
    }
}