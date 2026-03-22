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
import com.sparkflow.quickmart.admin.adapter.RiderAdapter;
import com.sparkflow.quickmart.admin.data.api.ApiClient;
import com.sparkflow.quickmart.admin.data.model.ApiResponse;
import com.sparkflow.quickmart.admin.data.model.RiderResponse;
import com.sparkflow.quickmart.admin.ui.rider.PendingRidersActivity;
import com.sparkflow.quickmart.admin.util.EmptyStateHelper;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class UsersFragment extends Fragment {

    private RecyclerView recyclerView;
    private SwipeRefreshLayout swipeRefresh;
    private RiderAdapter adapter;
    private List<RiderResponse> riderList = new ArrayList<>();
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
        tvTitle.setText(R.string.riders);

        emptyStateHelper = new EmptyStateHelper(view);

        view.findViewById(R.id.fab).setOnClickListener(v ->
                startActivity(new Intent(requireContext(), PendingRidersActivity.class)));

        recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        adapter = new RiderAdapter(requireContext(), riderList);
        recyclerView.setAdapter(adapter);

        swipeRefresh.setColorSchemeResources(R.color.primary);
        swipeRefresh.setOnRefreshListener(this::loadRiders);

        loadRiders();
    }

    private void loadRiders() {
        swipeRefresh.setRefreshing(true);
        emptyStateHelper.hide();

        ApiClient.getApiService().getApprovedRiders().enqueue(new Callback<ApiResponse<List<RiderResponse>>>() {
            @Override
            public void onResponse(Call<ApiResponse<List<RiderResponse>>> call,
                                   Response<ApiResponse<List<RiderResponse>>> response) {
                swipeRefresh.setRefreshing(false);
                if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                    riderList.clear();
                    riderList.addAll(response.body().getData());
                    adapter.notifyDataSetChanged();

                    if (riderList.isEmpty()) {
                        recyclerView.setVisibility(View.GONE);
                        emptyStateHelper.show(
                                "No Riders",
                                "No riders have registered yet.\nThey will appear here after approval.",
                                "View Pending",
                                v -> startActivity(new Intent(requireContext(), PendingRidersActivity.class))
                        );
                    } else {
                        recyclerView.setVisibility(View.VISIBLE);
                        emptyStateHelper.hide();
                    }
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<List<RiderResponse>>> call, Throwable t) {
                swipeRefresh.setRefreshing(false);
                if (riderList.isEmpty()) {
                    emptyStateHelper.show(
                            "Connection Error",
                            "Could not load riders.\nPlease check your connection.",
                            "Try Again",
                            v -> loadRiders()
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
        loadRiders();
    }
}