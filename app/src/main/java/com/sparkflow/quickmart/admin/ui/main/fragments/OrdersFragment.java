package com.sparkflow.quickmart.admin.ui.main.fragments;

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
import com.sparkflow.quickmart.admin.adapter.OrderAdapter;
import com.sparkflow.quickmart.admin.data.api.ApiClient;
import com.sparkflow.quickmart.admin.data.model.ApiResponse;
import com.sparkflow.quickmart.admin.data.model.OrderResponse;
import com.sparkflow.quickmart.admin.util.EmptyStateHelper;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class OrdersFragment extends Fragment {

    private RecyclerView recyclerView;
    private SwipeRefreshLayout swipeRefresh;
    private OrderAdapter adapter;
    private List<OrderResponse> orderList = new ArrayList<>();
    private EmptyStateHelper emptyStateHelper;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_list, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        swipeRefresh = view.findViewById(R.id.swipeRefresh);
        recyclerView = view.findViewById(R.id.recyclerView);

        TextView tvTitle = view.findViewById(R.id.tvTitle);
        tvTitle.setText(R.string.orders);

        emptyStateHelper = new EmptyStateHelper(view);

        recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        adapter = new OrderAdapter(requireContext(), orderList);
        recyclerView.setAdapter(adapter);

        swipeRefresh.setColorSchemeResources(R.color.primary);
        swipeRefresh.setOnRefreshListener(this::loadOrders);

        loadOrders();
    }

    private void loadOrders() {
        swipeRefresh.setRefreshing(true);
        emptyStateHelper.hide();

        ApiClient.getApiService().getAllOrders().enqueue(new Callback<ApiResponse<List<OrderResponse>>>() {
            @Override
            public void onResponse(Call<ApiResponse<List<OrderResponse>>> call,
                                   Response<ApiResponse<List<OrderResponse>>> response) {
                swipeRefresh.setRefreshing(false);
                if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                    orderList.clear();
                    orderList.addAll(response.body().getData());
                    adapter.notifyDataSetChanged();

                    if (orderList.isEmpty()) {
                        recyclerView.setVisibility(View.GONE);
                        emptyStateHelper.show(
                                "No Orders Yet",
                                "When customers place orders,\nthey will appear here.",
                                "Refresh",
                                v -> loadOrders()
                        );
                    } else {
                        recyclerView.setVisibility(View.VISIBLE);
                        emptyStateHelper.hide();
                    }
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<List<OrderResponse>>> call, Throwable t) {
                swipeRefresh.setRefreshing(false);
                if (orderList.isEmpty()) {
                    emptyStateHelper.show(
                            "Connection Error",
                            "Could not load orders.\nPlease check your internet connection.",
                            "Try Again",
                            v -> loadOrders()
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
        loadOrders();
    }
}