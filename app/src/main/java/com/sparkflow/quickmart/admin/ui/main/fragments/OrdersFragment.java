package com.sparkflow.quickmart.admin.ui.main.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.google.android.material.chip.Chip;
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
    private String currentFilter = "ALL";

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

        setupFilterChips(view);
        loadOrders();
    }

    private void setupFilterChips(View view) {
        android.widget.HorizontalScrollView scrollView = new android.widget.HorizontalScrollView(requireContext());
        scrollView.setHorizontalScrollBarEnabled(false);
        scrollView.setClipToPadding(false);
        scrollView.setClipChildren(false);

        scrollView.setPadding(
                dpToPx(16),
                dpToPx(8),
                dpToPx(16),
                dpToPx(12)
        );

        LinearLayout chipContainer = new LinearLayout(requireContext());
        chipContainer.setOrientation(LinearLayout.HORIZONTAL);
        chipContainer.setClipToPadding(false);
        chipContainer.setClipChildren(false);

        String[] filters = {"ALL", "PENDING", "CONFIRMED", "PACKED", "DELIVERED", "CANCELLED"};
        String[] labels = {"All", "Pending", "Confirmed", "Packed", "Delivered", "Cancelled"};

        for (int i = 0; i < filters.length; i++) {
            String filter = filters[i];
            Chip chip = new Chip(requireContext());
            chip.setText(labels[i]);
            chip.setCheckable(true);
            chip.setChecked("ALL".equals(filter));
            chip.setChipBackgroundColorResource(R.color.surface_light);
            chip.setTextColor(getResources().getColor(R.color.text_primary_light, null));
            chip.setCheckedIconVisible(false);

            chip.setChipStrokeColorResource(R.color.divider_light);
            chip.setChipStrokeWidth(dpToPx(1));

            if ("ALL".equals(filter)) {
                chip.setChipBackgroundColorResource(R.color.primary);
                chip.setTextColor(getResources().getColor(android.R.color.white, null));
            }

            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
            );
            params.setMarginEnd(dpToPx(8));
            params.bottomMargin = dpToPx(4);
            chip.setLayoutParams(params);

            chip.setOnClickListener(v -> {
                currentFilter = filter;
                // Update all chips appearance
                for (int j = 0; j < chipContainer.getChildCount(); j++) {
                    Chip c = (Chip) chipContainer.getChildAt(j);
                    c.setChecked(false);
                    c.setChipBackgroundColorResource(R.color.surface_light);
                    c.setTextColor(getResources().getColor(R.color.text_primary_light, null));
                }
                chip.setChecked(true);
                chip.setChipBackgroundColorResource(R.color.primary);
                chip.setTextColor(getResources().getColor(android.R.color.white, null));
                loadOrders();
            });

            chipContainer.addView(chip);
        }

        scrollView.addView(chipContainer);

        LinearLayout scrollWrapper = new LinearLayout(requireContext());
        scrollWrapper.setOrientation(LinearLayout.VERTICAL);
        scrollWrapper.setClipToPadding(false);
        scrollWrapper.setClipChildren(false);

        LinearLayout.LayoutParams wrapperParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        scrollWrapper.setLayoutParams(wrapperParams);
        scrollWrapper.addView(scrollView);

        // Insert after title
        TextView tvTitle = view.findViewById(R.id.tvTitle);
        ViewGroup parent = (ViewGroup) tvTitle.getParent();
        int titleIndex = -1;
        for (int i = 0; i < parent.getChildCount(); i++) {
            if (parent.getChildAt(i) == tvTitle) {
                titleIndex = i;
                break;
            }
        }
        if (titleIndex >= 0) {
            parent.addView(scrollWrapper, titleIndex + 1);
        }
    }

    private int dpToPx(int dp) {
        return (int) (dp * getResources().getDisplayMetrics().density);
    }

    private void loadOrders() {
        swipeRefresh.setRefreshing(true);
        emptyStateHelper.hide();
        recyclerView.setVisibility(View.VISIBLE);

        Callback<ApiResponse<List<OrderResponse>>> callback = new Callback<ApiResponse<List<OrderResponse>>>() {
            @Override
            public void onResponse(Call<ApiResponse<List<OrderResponse>>> call,
                                   Response<ApiResponse<List<OrderResponse>>> response) {
                if (!isAdded()) return;
                swipeRefresh.setRefreshing(false);

                if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                    orderList.clear();
                    List<OrderResponse> data = response.body().getData();
                    if (data != null) {
                        orderList.addAll(data);
                    }
                    adapter.notifyDataSetChanged();

                    if (orderList.isEmpty()) {
                        recyclerView.setVisibility(View.GONE);
                        String emptyTitle;
                        String emptyMsg;

                        if ("ALL".equals(currentFilter)) {
                            emptyTitle = "No Orders Yet";
                            emptyMsg = "When customers place orders,\nthey will appear here.";
                        } else {
                            emptyTitle = "No " + currentFilter.replace("_", " ") + " Orders";
                            emptyMsg = "There are no orders with\n" +
                                    currentFilter.replace("_", " ").toLowerCase() + " status.";
                        }

                        emptyStateHelper.show(emptyTitle, emptyMsg, "Refresh", v -> loadOrders());
                    } else {
                        recyclerView.setVisibility(View.VISIBLE);
                        emptyStateHelper.hide();
                    }
                } else {
                    handleLoadError();
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<List<OrderResponse>>> call, Throwable t) {
                if (!isAdded()) return;
                swipeRefresh.setRefreshing(false);
                handleLoadError();
            }
        };

        if ("ALL".equals(currentFilter)) {
            ApiClient.getApiService().getAllOrders().enqueue(callback);
        } else {
            ApiClient.getApiService().getOrdersByStatus(currentFilter).enqueue(callback);
        }
    }

    private void handleLoadError() {
        if (orderList.isEmpty()) {
            recyclerView.setVisibility(View.GONE);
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

    @Override
    public void onResume() {
        super.onResume();
        loadOrders();
    }
}