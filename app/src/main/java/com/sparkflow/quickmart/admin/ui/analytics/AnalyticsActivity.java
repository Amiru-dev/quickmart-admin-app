package com.sparkflow.quickmart.admin.ui.analytics;

import android.graphics.Color;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.github.mikephil.charting.charts.BarChart;
import com.github.mikephil.charting.charts.PieChart;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.data.*;
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter;
import com.github.mikephil.charting.utils.ColorTemplate;
import com.sparkflow.quickmart.admin.R;
import com.sparkflow.quickmart.admin.data.api.ApiClient;
import com.sparkflow.quickmart.admin.data.model.ApiResponse;
import com.sparkflow.quickmart.admin.data.model.DashboardResponse;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AnalyticsActivity extends AppCompatActivity {

    private BarChart barChart;
    private PieChart pieChart;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_analytics);

        Toolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());

        barChart = findViewById(R.id.barChart);
        pieChart = findViewById(R.id.pieChart);

        loadData();
    }

    private void loadData() {
        ApiClient.getApiService().getDashboard().enqueue(new Callback<ApiResponse<DashboardResponse>>() {
            @Override
            public void onResponse(Call<ApiResponse<DashboardResponse>> call,
                                   Response<ApiResponse<DashboardResponse>> response) {
                if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                    DashboardResponse d = response.body().getData();
                    setupBarChart(d);
                    setupPieChart(d);
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<DashboardResponse>> call, Throwable t) {
                Toast.makeText(AnalyticsActivity.this, "Failed", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void setupBarChart(DashboardResponse d) {
        List<BarEntry> entries = new ArrayList<>();
        entries.add(new BarEntry(0, d.getTodayRevenue() != null ? d.getTodayRevenue().floatValue() : 0));
        entries.add(new BarEntry(1, d.getWeeklyRevenue() != null ? d.getWeeklyRevenue().floatValue() : 0));
        entries.add(new BarEntry(2, d.getMonthlyRevenue() != null ? d.getMonthlyRevenue().floatValue() : 0));

        BarDataSet dataSet = new BarDataSet(entries, "Revenue (LKR)");
        dataSet.setColors(ColorTemplate.MATERIAL_COLORS);
        dataSet.setValueTextSize(11f);

        barChart.setData(new BarData(dataSet));
        barChart.getDescription().setEnabled(false);
        barChart.animateY(1000);

        XAxis x = barChart.getXAxis();
        x.setPosition(XAxis.XAxisPosition.BOTTOM);
        x.setValueFormatter(new IndexAxisValueFormatter(new String[]{"Today", "Week", "Month"}));
        x.setDrawGridLines(false);
        x.setGranularity(1f);
        barChart.getAxisRight().setEnabled(false);
        barChart.invalidate();
    }

    private void setupPieChart(DashboardResponse d) {
        List<PieEntry> entries = new ArrayList<>();
        entries.add(new PieEntry(d.getPendingOrders(), "Pending"));
        entries.add(new PieEntry(d.getDeliveredOrders(), "Delivered"));
        entries.add(new PieEntry(d.getTodayOrders(), "Today"));

        PieDataSet dataSet = new PieDataSet(entries, "Orders");
        dataSet.setColors(
                Color.parseColor("#FF9800"),
                Color.parseColor("#4CAF50"),
                Color.parseColor("#2196F3")
        );
        dataSet.setValueTextSize(12f);
        dataSet.setValueTextColor(Color.WHITE);

        pieChart.setData(new PieData(dataSet));
        pieChart.getDescription().setEnabled(false);
        pieChart.setCenterText("Orders");
        pieChart.setHoleRadius(45f);
        pieChart.animateXY(1000, 1000);
        pieChart.invalidate();
    }
}