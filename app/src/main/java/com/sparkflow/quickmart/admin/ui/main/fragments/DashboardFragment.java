package com.sparkflow.quickmart.admin.ui.main.fragments;

import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.hardware.Sensor;
import android.hardware.SensorManager;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.github.mikephil.charting.charts.BarChart;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.data.BarData;
import com.github.mikephil.charting.data.BarDataSet;
import com.github.mikephil.charting.data.BarEntry;
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter;
import com.sparkflow.quickmart.admin.R;
import com.sparkflow.quickmart.admin.data.api.ApiClient;
import com.sparkflow.quickmart.admin.data.model.ApiResponse;
import com.sparkflow.quickmart.admin.data.model.DashboardResponse;
import com.sparkflow.quickmart.admin.data.preferences.PreferenceManager;
import com.sparkflow.quickmart.admin.sensor.ShakeDetector;
import com.sparkflow.quickmart.admin.ui.analytics.AnalyticsActivity;
import com.sparkflow.quickmart.admin.ui.report.ReportActivity;
import com.sparkflow.quickmart.admin.ui.category.CategoriesActivity;
import com.sparkflow.quickmart.admin.ui.main.MainActivity;
import com.sparkflow.quickmart.admin.ui.notifications.NotificationsActivity;
import com.sparkflow.quickmart.admin.ui.rider.PendingRidersActivity;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class DashboardFragment extends Fragment {

    private SwipeRefreshLayout swipeRefresh;
    private TextView tvGreeting, tvAdminName, tvDate;
    private TextView tvTotalRevenue, tvTotalOrders, tvTotalCustomers, tvActiveRiders;
    private TextView tvPendingOrders, tvTodayOrders, tvDeliveredOrders, tvTotalProducts;
    private BarChart revenueChart;
    private SensorManager sensorManager;
    private Sensor accelerometer;
    private ShakeDetector shakeDetector;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_dashboard, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        initViews(view);
        setupHeader();
        setupQuickActions(view);
        setupSwipeRefresh();
        setupShakeDetector();
        loadDashboard();
        loadUnreadCount(view);
    }

    private void initViews(View view) {
        swipeRefresh = view.findViewById(R.id.swipeRefresh);
        tvGreeting = view.findViewById(R.id.tvGreeting);
        tvAdminName = view.findViewById(R.id.tvAdminName);
        tvDate = view.findViewById(R.id.tvDate);
        tvTotalRevenue = view.findViewById(R.id.tvTotalRevenue);
        tvTotalOrders = view.findViewById(R.id.tvTotalOrders);
        tvTotalCustomers = view.findViewById(R.id.tvTotalCustomers);
        tvActiveRiders = view.findViewById(R.id.tvActiveRiders);
        tvPendingOrders = view.findViewById(R.id.tvPendingOrders);
        tvTodayOrders = view.findViewById(R.id.tvTodayOrders);
        tvDeliveredOrders = view.findViewById(R.id.tvDeliveredOrders);
        tvTotalProducts = view.findViewById(R.id.tvTotalProducts);
        revenueChart = view.findViewById(R.id.revenueChart);

        view.findViewById(R.id.ivNotification).setOnClickListener(v ->
                startActivity(new Intent(requireContext(), NotificationsActivity.class)));
    }

    private void setupHeader() {
        int hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY);
        String greeting;
        if (hour < 12) greeting = "Good Morning ☀️";
        else if (hour < 17) greeting = "Good Afternoon 🌤️";
        else greeting = "Good Evening 🌙";

        tvGreeting.setText(greeting);
        tvAdminName.setText(PreferenceManager.getInstance().getFullName());

        SimpleDateFormat sdf = new SimpleDateFormat("EEEE, MMMM dd, yyyy", Locale.getDefault());
        tvDate.setText("📅 " + sdf.format(new Date()));
    }

    private void setupQuickActions(View view) {
        view.findViewById(R.id.actionCategories).setOnClickListener(v ->
                startActivity(new Intent(requireContext(), CategoriesActivity.class)));

        view.findViewById(R.id.actionOrders).setOnClickListener(v -> {
            if (getActivity() instanceof MainActivity) {
                ((MainActivity) getActivity()).navigateToOrders();
            }
        });

        view.findViewById(R.id.actionRiders).setOnClickListener(v ->
                startActivity(new Intent(requireContext(), PendingRidersActivity.class)));

        view.findViewById(R.id.actionAnalytics).setOnClickListener(v ->
                startActivity(new Intent(requireContext(), AnalyticsActivity.class)));

        View actionReports = view.findViewById(R.id.actionReports);
        if (actionReports != null) {
            actionReports.setOnClickListener(v ->
                    startActivity(new Intent(requireContext(), ReportActivity.class)));
        }
    }

    private void setupSwipeRefresh() {
        swipeRefresh.setColorSchemeResources(R.color.primary, R.color.secondary);
        swipeRefresh.setOnRefreshListener(this::loadDashboard);
    }

    private void setupShakeDetector() {
        sensorManager = (SensorManager) requireContext().getSystemService(Context.SENSOR_SERVICE);
        if (sensorManager != null) {
            accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER);
            shakeDetector = new ShakeDetector();
            shakeDetector.setOnShakeListener(() -> {
                if (isAdded()) {
                    Toast.makeText(requireContext(), "🔄 Refreshing...", Toast.LENGTH_SHORT).show();
                    loadDashboard();
                }
            });
        }
    }

    private void loadDashboard() {
        swipeRefresh.setRefreshing(true);

        ApiClient.getApiService().getDashboard().enqueue(new Callback<ApiResponse<DashboardResponse>>() {
            @Override
            public void onResponse(Call<ApiResponse<DashboardResponse>> call,
                                   Response<ApiResponse<DashboardResponse>> response) {
                if (!isAdded()) return;
                swipeRefresh.setRefreshing(false);

                if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                    updateUI(response.body().getData());
                } else {
                    Toast.makeText(requireContext(), "Failed to load dashboard", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<DashboardResponse>> call, Throwable t) {
                if (!isAdded()) return;
                swipeRefresh.setRefreshing(false);
                Toast.makeText(requireContext(), "Connection error", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void updateUI(DashboardResponse data) {
        if (!isAdded()) return;

        NumberFormat nf = NumberFormat.getInstance(Locale.US);

        tvTotalRevenue.setText("LKR " + formatCurrency(data.getTotalRevenue()));
        tvTotalOrders.setText(nf.format(data.getTotalOrders()));
        tvTotalCustomers.setText(nf.format(data.getTotalCustomers()));
        tvActiveRiders.setText(nf.format(data.getActiveRiders()));

        tvPendingOrders.setText(String.valueOf(data.getPendingOrders()));
        tvTodayOrders.setText(String.valueOf(data.getTodayOrders()));
        tvDeliveredOrders.setText(String.valueOf(data.getDeliveredOrders()));
        tvTotalProducts.setText(String.valueOf(data.getTotalProducts()));

        setupRevenueChart(data);
    }

    private void setupRevenueChart(DashboardResponse data) {
        List<BarEntry> entries = new ArrayList<>();
        entries.add(new BarEntry(0, safeFloat(data.getTodayRevenue())));
        entries.add(new BarEntry(1, safeFloat(data.getWeeklyRevenue())));
        entries.add(new BarEntry(2, safeFloat(data.getMonthlyRevenue())));
        entries.add(new BarEntry(3, safeFloat(data.getTotalRevenue())));

        BarDataSet dataSet = new BarDataSet(entries, "Revenue (LKR)");
        dataSet.setColors(
                Color.parseColor("#4CAF50"),
                Color.parseColor("#2196F3"),
                Color.parseColor("#FF9800"),
                Color.parseColor("#9C27B0")
        );
        dataSet.setValueTextSize(10f);
        dataSet.setValueTextColor(Color.DKGRAY);

        BarData barData = new BarData(dataSet);
        barData.setBarWidth(0.6f);

        revenueChart.setData(barData);
        revenueChart.setFitBars(true);
        revenueChart.getDescription().setEnabled(false);
        revenueChart.getLegend().setEnabled(false);
        revenueChart.setTouchEnabled(true);
        revenueChart.setDragEnabled(false);
        revenueChart.setScaleEnabled(false);
        revenueChart.animateY(1000);

        XAxis xAxis = revenueChart.getXAxis();
        xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);
        xAxis.setGranularity(1f);
        xAxis.setValueFormatter(new IndexAxisValueFormatter(
                new String[]{"Today", "Week", "Month", "Total"}));
        xAxis.setDrawGridLines(false);

        revenueChart.getAxisLeft().setDrawGridLines(false);
        revenueChart.getAxisRight().setEnabled(false);
        revenueChart.invalidate();
    }

    private void loadUnreadCount(View view) {
        long userId = PreferenceManager.getInstance().getUserId();
        ApiClient.getApiService().getUnreadCount(userId).enqueue(
                new Callback<ApiResponse<Map<String, Long>>>() {
                    @Override
                    public void onResponse(Call<ApiResponse<Map<String, Long>>> call,
                                           Response<ApiResponse<Map<String, Long>>> response) {
                        if (!isAdded()) return;
                        if (response.isSuccessful() && response.body() != null
                                && response.body().isSuccess()) {
                            Map<String, Long> data = response.body().getData();
                            Long count = data != null ? data.get("count") : null;
                            updateNotificationBadge(view, count != null ? count : 0);
                        }
                    }

                    @Override
                    public void onFailure(Call<ApiResponse<Map<String, Long>>> call, Throwable t) {
                    }
                });
    }

    private void updateNotificationBadge(View view, long count) {
        TextView badge = view.findViewById(R.id.tvBadge);
        if (badge != null) {
            if (count > 0) {
                badge.setVisibility(View.VISIBLE);
                badge.setText(count > 99 ? "99+" : String.valueOf(count));
            } else {
                badge.setVisibility(View.GONE);
            }
        }
    }

    private String formatCurrency(BigDecimal value) {
        if (value == null) return "0.00";
        NumberFormat nf = NumberFormat.getNumberInstance(Locale.US);
        nf.setMinimumFractionDigits(2);
        nf.setMaximumFractionDigits(2);
        return nf.format(value);
    }

    private float safeFloat(BigDecimal value) {
        return value != null ? value.floatValue() : 0f;
    }

    @Override
    public void onResume() {
        super.onResume();
        loadDashboard();
        if (sensorManager != null && accelerometer != null && shakeDetector != null) {
            sensorManager.registerListener(shakeDetector, accelerometer,
                    SensorManager.SENSOR_DELAY_UI);
        }
    }

    @Override
    public void onPause() {
        super.onPause();
        if (sensorManager != null && shakeDetector != null) {
            sensorManager.unregisterListener(shakeDetector);
        }
    }
}