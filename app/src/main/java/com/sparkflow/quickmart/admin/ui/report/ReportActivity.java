package com.sparkflow.quickmart.admin.ui.report;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;

import com.github.mikephil.charting.charts.BarChart;
import com.github.mikephil.charting.charts.PieChart;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.data.BarData;
import com.github.mikephil.charting.data.BarDataSet;
import com.github.mikephil.charting.data.BarEntry;
import com.github.mikephil.charting.data.PieData;
import com.github.mikephil.charting.data.PieDataSet;
import com.github.mikephil.charting.data.PieEntry;
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.chip.Chip;
import com.google.android.material.datepicker.MaterialDatePicker;
import com.sparkflow.quickmart.admin.R;
import com.sparkflow.quickmart.admin.data.api.ApiClient;
import com.sparkflow.quickmart.admin.data.model.ApiResponse;
import com.sparkflow.quickmart.admin.data.model.OrderResponse;
import com.sparkflow.quickmart.admin.util.PdfReportGenerator;

import java.io.File;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.NumberFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ReportActivity extends AppCompatActivity {

    private static final int RC_STORAGE = 200;

    private MaterialButton btnStartDate, btnEndDate, btnGenerateReport, btnExportPdf;
    private Chip chipToday, chipWeek, chipMonth;
    private ProgressBar progressBar;
    private LinearLayout reportContent, llOrderRows;
    private TextView tvReportTitle, tvReportDateRange;
    private TextView tvReportRevenue, tvReportOrders, tvReportAvgOrder, tvReportDelivered;
    private TextView tvReportDiscount, tvReportCancelled;
    private PieChart reportPieChart, paymentPieChart;
    private BarChart reportBarChart;

    private Date startDate, endDate;
    private List<OrderResponse> filteredOrders = new ArrayList<>();
    private final SimpleDateFormat displayFormat = new SimpleDateFormat("dd MMM yyyy", Locale.getDefault());
    private final SimpleDateFormat fileFormat = new SimpleDateFormat("dd-MMM-yyyy", Locale.getDefault());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_report);

        Toolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());

        initViews();
        setupListeners();
        setDefaultDateRange(); // Default: This month
    }

    private void initViews() {
        btnStartDate = findViewById(R.id.btnStartDate);
        btnEndDate = findViewById(R.id.btnEndDate);
        btnGenerateReport = findViewById(R.id.btnGenerateReport);
        btnExportPdf = findViewById(R.id.btnExportPdf);
        chipToday = findViewById(R.id.chipToday);
        chipWeek = findViewById(R.id.chipWeek);
        chipMonth = findViewById(R.id.chipMonth);
        progressBar = findViewById(R.id.progressBar);
        reportContent = findViewById(R.id.reportContent);
        llOrderRows = findViewById(R.id.llOrderRows);
        tvReportTitle = findViewById(R.id.tvReportTitle);
        tvReportDateRange = findViewById(R.id.tvReportDateRange);
        tvReportRevenue = findViewById(R.id.tvReportRevenue);
        tvReportOrders = findViewById(R.id.tvReportOrders);
        tvReportAvgOrder = findViewById(R.id.tvReportAvgOrder);
        tvReportDelivered = findViewById(R.id.tvReportDelivered);
        tvReportDiscount = findViewById(R.id.tvReportDiscount);
        tvReportCancelled = findViewById(R.id.tvReportCancelled);
        reportPieChart = findViewById(R.id.reportPieChart);
        paymentPieChart = findViewById(R.id.paymentPieChart);
        reportBarChart = findViewById(R.id.reportBarChart);
    }

    private void setupListeners() {
        btnStartDate.setOnClickListener(v -> showDatePicker(true));
        btnEndDate.setOnClickListener(v -> showDatePicker(false));
        btnGenerateReport.setOnClickListener(v -> generateReport());
        btnExportPdf.setOnClickListener(v -> exportPdf());

        chipToday.setOnClickListener(v -> {
            Calendar cal = Calendar.getInstance();
            setDateToStartOfDay(cal);
            startDate = cal.getTime();
            setDateToEndOfDay(cal);
            endDate = cal.getTime();
            updateDateButtons();
        });

        chipWeek.setOnClickListener(v -> {
            Calendar cal = Calendar.getInstance();
            cal.set(Calendar.DAY_OF_WEEK, cal.getFirstDayOfWeek());
            setDateToStartOfDay(cal);
            startDate = cal.getTime();
            cal = Calendar.getInstance();
            setDateToEndOfDay(cal);
            endDate = cal.getTime();
            updateDateButtons();
        });

        chipMonth.setOnClickListener(v -> {
            setDefaultDateRange();
        });
    }

    private void setDefaultDateRange() {
        Calendar cal = Calendar.getInstance();
        cal.set(Calendar.DAY_OF_MONTH, 1);
        setDateToStartOfDay(cal);
        startDate = cal.getTime();

        cal = Calendar.getInstance();
        setDateToEndOfDay(cal);
        endDate = cal.getTime();

        updateDateButtons();
    }

    private void setDateToStartOfDay(Calendar cal) {
        cal.set(Calendar.HOUR_OF_DAY, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
    }

    private void setDateToEndOfDay(Calendar cal) {
        cal.set(Calendar.HOUR_OF_DAY, 23);
        cal.set(Calendar.MINUTE, 59);
        cal.set(Calendar.SECOND, 59);
        cal.set(Calendar.MILLISECOND, 999);
    }

    private void updateDateButtons() {
        if (startDate != null) {
            btnStartDate.setText(displayFormat.format(startDate));
        }
        if (endDate != null) {
            btnEndDate.setText(displayFormat.format(endDate));
        }
    }

    private void showDatePicker(boolean isStartDate) {
        MaterialDatePicker<Long> picker = MaterialDatePicker.Builder.datePicker()
                .setTitleText(isStartDate ? getString(R.string.select_start_date) : getString(R.string.select_end_date))
                .setSelection(isStartDate ?
                        (startDate != null ? startDate.getTime() : MaterialDatePicker.todayInUtcMilliseconds()) :
                        (endDate != null ? endDate.getTime() : MaterialDatePicker.todayInUtcMilliseconds()))
                .build();

        picker.addOnPositiveButtonClickListener(selection -> {
            Calendar cal = Calendar.getInstance();
            cal.setTimeInMillis(selection);
            if (isStartDate) {
                setDateToStartOfDay(cal);
                startDate = cal.getTime();
            } else {
                setDateToEndOfDay(cal);
                endDate = cal.getTime();
            }
            updateDateButtons();
        });

        picker.show(getSupportFragmentManager(), "DATE_PICKER");
    }

    private void generateReport() {
        if (startDate == null || endDate == null) {
            Toast.makeText(this, R.string.select_both_dates, Toast.LENGTH_SHORT).show();
            return;
        }

        if (startDate.after(endDate)) {
            Toast.makeText(this, R.string.start_before_end, Toast.LENGTH_SHORT).show();
            return;
        }

        reportContent.setVisibility(View.GONE);
        progressBar.setVisibility(View.VISIBLE);
        btnGenerateReport.setEnabled(false);

        // Fetch all orders and filter client-side by date range
        ApiClient.getApiService().getAllOrders().enqueue(new Callback<ApiResponse<List<OrderResponse>>>() {
            @Override
            public void onResponse(Call<ApiResponse<List<OrderResponse>>> call,
                                   Response<ApiResponse<List<OrderResponse>>> response) {
                progressBar.setVisibility(View.GONE);
                btnGenerateReport.setEnabled(true);

                if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                    List<OrderResponse> allOrders = response.body().getData();
                    filterAndDisplay(allOrders);
                } else {
                    Toast.makeText(ReportActivity.this, R.string.report_load_failed, Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<List<OrderResponse>>> call, Throwable t) {
                progressBar.setVisibility(View.GONE);
                btnGenerateReport.setEnabled(true);
                Toast.makeText(ReportActivity.this, R.string.connection_error, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void filterAndDisplay(List<OrderResponse> allOrders) {
        filteredOrders.clear();

        for (OrderResponse order : allOrders) {
            Date orderDate = parseOrderDate(order.getOrderedAt());
            if (orderDate != null && !orderDate.before(startDate) && !orderDate.after(endDate)) {
                filteredOrders.add(order);
            }
        }

        if (filteredOrders.isEmpty()) {
            Toast.makeText(this, R.string.no_orders_in_range, Toast.LENGTH_SHORT).show();
            reportContent.setVisibility(View.GONE);
            return;
        }

        reportContent.setVisibility(View.VISIBLE);

        // Update header
        tvReportTitle.setText(getString(R.string.report_summary));
        tvReportDateRange.setText(displayFormat.format(startDate) + " — " + displayFormat.format(endDate));

        // Calculate metrics
        BigDecimal totalRevenue = BigDecimal.ZERO;
        BigDecimal totalDiscount = BigDecimal.ZERO;
        int deliveredCount = 0;
        int cancelledCount = 0;
        Map<String, Integer> statusCounts = new LinkedHashMap<>();
        Map<String, Integer> paymentCounts = new LinkedHashMap<>();

        for (OrderResponse order : filteredOrders) {
            if (order.getTotalAmount() != null) {
                totalRevenue = totalRevenue.add(order.getTotalAmount());
            }
            if (order.getDiscountAmount() != null) {
                totalDiscount = totalDiscount.add(order.getDiscountAmount());
            }

            String status = order.getOrderStatus() != null ? order.getOrderStatus() : "UNKNOWN";
            statusCounts.put(status, statusCounts.getOrDefault(status, 0) + 1);
            if ("DELIVERED".equalsIgnoreCase(status)) deliveredCount++;
            if ("CANCELLED".equalsIgnoreCase(status)) cancelledCount++;

            String payment = order.getPaymentMethod() != null ? order.getPaymentMethod() : "Unknown";
            paymentCounts.put(payment, paymentCounts.getOrDefault(payment, 0) + 1);
        }

        BigDecimal avgOrder = filteredOrders.isEmpty() ? BigDecimal.ZERO :
                totalRevenue.divide(BigDecimal.valueOf(filteredOrders.size()), 2, RoundingMode.HALF_UP);

        // Update summary cards
        tvReportRevenue.setText("LKR " + formatCurrency(totalRevenue));
        tvReportOrders.setText(String.valueOf(filteredOrders.size()));
        tvReportAvgOrder.setText("LKR " + formatCurrency(avgOrder));
        tvReportDelivered.setText(String.valueOf(deliveredCount));
        tvReportDiscount.setText("LKR " + formatCurrency(totalDiscount));
        tvReportCancelled.setText(String.valueOf(cancelledCount));

        // Charts
        setupStatusPieChart(statusCounts);
        setupPaymentPieChart(paymentCounts);
        setupDailyRevenueChart();

        // Order list
        populateOrderRows();
    }

    private void setupStatusPieChart(Map<String, Integer> statusCounts) {
        List<PieEntry> entries = new ArrayList<>();
        List<Integer> colors = new ArrayList<>();

        for (Map.Entry<String, Integer> entry : statusCounts.entrySet()) {
            entries.add(new PieEntry(entry.getValue(), entry.getKey()));
            colors.add(getStatusColor(entry.getKey()));
        }

        if (entries.isEmpty()) return;

        PieDataSet dataSet = new PieDataSet(entries, "");
        dataSet.setColors(colors);
        dataSet.setValueTextSize(11f);
        dataSet.setValueTextColor(Color.WHITE);
        dataSet.setSliceSpace(2f);

        reportPieChart.setData(new PieData(dataSet));
        reportPieChart.getDescription().setEnabled(false);
        reportPieChart.setCenterText("Orders\n" + filteredOrders.size());
        reportPieChart.setCenterTextSize(14f);
        reportPieChart.setHoleRadius(45f);
        reportPieChart.setTransparentCircleRadius(50f);
        reportPieChart.setEntryLabelTextSize(10f);
        reportPieChart.setEntryLabelColor(Color.WHITE);
        reportPieChart.getLegend().setEnabled(true);
        reportPieChart.getLegend().setTextSize(11f);
        reportPieChart.animateXY(800, 800);
        reportPieChart.invalidate();
    }

    private void setupPaymentPieChart(Map<String, Integer> paymentCounts) {
        List<PieEntry> entries = new ArrayList<>();
        List<Integer> colors = new ArrayList<>();
        int[] palette = {
                Color.parseColor("#2196F3"),
                Color.parseColor("#4CAF50"),
                Color.parseColor("#FF9800"),
                Color.parseColor("#9C27B0"),
                Color.parseColor("#00BCD4")
        };

        int colorIdx = 0;
        for (Map.Entry<String, Integer> entry : paymentCounts.entrySet()) {
            entries.add(new PieEntry(entry.getValue(), entry.getKey()));
            colors.add(palette[colorIdx % palette.length]);
            colorIdx++;
        }

        if (entries.isEmpty()) return;

        PieDataSet dataSet = new PieDataSet(entries, "");
        dataSet.setColors(colors);
        dataSet.setValueTextSize(11f);
        dataSet.setValueTextColor(Color.WHITE);
        dataSet.setSliceSpace(2f);

        paymentPieChart.setData(new PieData(dataSet));
        paymentPieChart.getDescription().setEnabled(false);
        paymentPieChart.setCenterText("Payment\nMethods");
        paymentPieChart.setCenterTextSize(12f);
        paymentPieChart.setHoleRadius(45f);
        paymentPieChart.setTransparentCircleRadius(50f);
        paymentPieChart.setEntryLabelTextSize(10f);
        paymentPieChart.setEntryLabelColor(Color.WHITE);
        paymentPieChart.getLegend().setEnabled(true);
        paymentPieChart.getLegend().setTextSize(11f);
        paymentPieChart.animateXY(800, 800);
        paymentPieChart.invalidate();
    }

    private void setupDailyRevenueChart() {
        // Aggregate revenue per day
        SimpleDateFormat dayFormat = new SimpleDateFormat("dd MMM", Locale.getDefault());
        SimpleDateFormat dayKeyFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        TreeMap<String, BigDecimal> dailyRevenue = new TreeMap<>();

        for (OrderResponse order : filteredOrders) {
            Date orderDate = parseOrderDate(order.getOrderedAt());
            if (orderDate != null && order.getTotalAmount() != null) {
                String dayKey = dayKeyFormat.format(orderDate);
                dailyRevenue.put(dayKey, dailyRevenue.getOrDefault(dayKey, BigDecimal.ZERO).add(order.getTotalAmount()));
            }
        }

        if (dailyRevenue.isEmpty()) {
            reportBarChart.setVisibility(View.GONE);
            return;
        }
        reportBarChart.setVisibility(View.VISIBLE);

        List<BarEntry> entries = new ArrayList<>();
        List<String> labels = new ArrayList<>();
        int idx = 0;
        for (Map.Entry<String, BigDecimal> entry : dailyRevenue.entrySet()) {
            entries.add(new BarEntry(idx, entry.getValue().floatValue()));
            // Format the label nicely
            try {
                Date d = dayKeyFormat.parse(entry.getKey());
                labels.add(d != null ? dayFormat.format(d) : entry.getKey());
            } catch (ParseException e) {
                labels.add(entry.getKey());
            }
            idx++;
        }

        BarDataSet dataSet = new BarDataSet(entries, "Revenue (LKR)");
        dataSet.setColor(Color.parseColor("#4CAF50"));
        dataSet.setValueTextSize(8f);
        dataSet.setValueTextColor(Color.DKGRAY);

        BarData barData = new BarData(dataSet);
        barData.setBarWidth(0.6f);

        reportBarChart.setData(barData);
        reportBarChart.setFitBars(true);
        reportBarChart.getDescription().setEnabled(false);
        reportBarChart.getLegend().setEnabled(false);
        reportBarChart.setTouchEnabled(true);
        reportBarChart.setDragEnabled(true);
        reportBarChart.setScaleEnabled(false);
        reportBarChart.animateY(800);

        XAxis xAxis = reportBarChart.getXAxis();
        xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);
        xAxis.setGranularity(1f);
        xAxis.setValueFormatter(new IndexAxisValueFormatter(labels));
        xAxis.setDrawGridLines(false);
        xAxis.setLabelRotationAngle(-45f);
        xAxis.setTextSize(8f);

        reportBarChart.getAxisLeft().setDrawGridLines(false);
        reportBarChart.getAxisRight().setEnabled(false);
        reportBarChart.invalidate();
    }

    private void populateOrderRows() {
        llOrderRows.removeAllViews();

        LayoutInflater inflater = LayoutInflater.from(this);

        for (int i = 0; i < filteredOrders.size(); i++) {
            OrderResponse order = filteredOrders.get(i);
            View row = inflater.inflate(R.layout.item_report_order_row, llOrderRows, false);

            TextView tvOrderNum = row.findViewById(R.id.tvRowOrderNumber);
            TextView tvStatus = row.findViewById(R.id.tvRowStatus);
            TextView tvAmount = row.findViewById(R.id.tvRowAmount);

            String orderNum = order.getOrderNumber() != null ? order.getOrderNumber() : "-";
            tvOrderNum.setText(orderNum);

            String status = order.getOrderStatus() != null ? order.getOrderStatus() : "-";
            tvStatus.setText(status);
            tvStatus.setTextColor(getStatusColor(status));

            String amount = order.getTotalAmount() != null ? "LKR " + formatCurrency(order.getTotalAmount()) : "-";
            tvAmount.setText(amount);

            // Alternate row background
            if (i % 2 == 1) {
                row.setBackgroundColor(Color.parseColor("#F5F5F5"));
            }

            // Add divider
            View divider = new View(this);
            divider.setLayoutParams(new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, 1));
            divider.setBackgroundColor(Color.parseColor("#E0E0E0"));

            llOrderRows.addView(row);
            llOrderRows.addView(divider);
        }
    }

    private void exportPdf() {
        if (filteredOrders.isEmpty()) {
            Toast.makeText(this, R.string.generate_report_first, Toast.LENGTH_SHORT).show();
            return;
        }

        // Check storage permission for Android < 10
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.WRITE_EXTERNAL_STORAGE)
                    != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this,
                        new String[]{Manifest.permission.WRITE_EXTERNAL_STORAGE}, RC_STORAGE);
                return;
            }
        }

        performPdfExport();
    }

    private void performPdfExport() {
        try {
            PdfReportGenerator generator = new PdfReportGenerator();
            String start = displayFormat.format(startDate);
            String end = displayFormat.format(endDate);
            File pdfFile = generator.generateReport(this, filteredOrders, start, end);

            if (pdfFile != null && pdfFile.exists()) {
                Toast.makeText(this, getString(R.string.pdf_saved, pdfFile.getName()),
                        Toast.LENGTH_LONG).show();

                // Open the PDF
                openPdf(pdfFile);
            } else {
                Toast.makeText(this, R.string.pdf_export_failed, Toast.LENGTH_SHORT).show();
            }
        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, getString(R.string.pdf_export_error, e.getMessage()),
                    Toast.LENGTH_LONG).show();
        }
    }

    private void openPdf(File file) {
        try {
            Uri uri = FileProvider.getUriForFile(this,
                    getApplicationContext().getPackageName() + ".fileprovider", file);
            Intent intent = new Intent(Intent.ACTION_VIEW);
            intent.setDataAndType(uri, "application/pdf");
            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            startActivity(intent);
        } catch (Exception e) {
            // No PDF viewer installed, just show the saved message
            Toast.makeText(this, R.string.no_pdf_viewer, Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == RC_STORAGE && grantResults.length > 0 &&
                grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            performPdfExport();
        } else if (requestCode == RC_STORAGE) {
            Toast.makeText(this, R.string.storage_permission_needed, Toast.LENGTH_SHORT).show();
        }
    }

    // ==================== UTILITY METHODS ====================

    private Date parseOrderDate(String dateStr) {
        if (dateStr == null || dateStr.isEmpty()) return null;

        // Try multiple formats
        String[] patterns = {
                "yyyy-MM-dd'T'HH:mm:ss.SSSXXX",
                "yyyy-MM-dd'T'HH:mm:ss.SSS",
                "yyyy-MM-dd'T'HH:mm:ss",
                "yyyy-MM-dd HH:mm:ss",
                "yyyy-MM-dd"
        };

        for (String pattern : patterns) {
            try {
                SimpleDateFormat sdf = new SimpleDateFormat(pattern, Locale.getDefault());
                Date result = sdf.parse(dateStr);
                if (result != null) return result;
            } catch (ParseException ignored) {
            }
        }

        return null;
    }

    private String formatCurrency(BigDecimal value) {
        if (value == null) return "0.00";
        NumberFormat nf = NumberFormat.getNumberInstance(Locale.US);
        nf.setMinimumFractionDigits(2);
        nf.setMaximumFractionDigits(2);
        return nf.format(value);
    }

    private int getStatusColor(String status) {
        if (status == null) return Color.GRAY;
        switch (status.toUpperCase()) {
            case "PENDING":
                return Color.parseColor("#FF9800");
            case "CONFIRMED":
                return Color.parseColor("#2196F3");
            case "PACKED":
                return Color.parseColor("#9C27B0");
            case "ASSIGNED":
                return Color.parseColor("#00BCD4");
            case "PICKED_UP":
                return Color.parseColor("#3F51B5");
            case "OUT_FOR_DELIVERY":
                return Color.parseColor("#FF5722");
            case "DELIVERED":
                return Color.parseColor("#4CAF50");
            case "CANCELLED":
                return Color.parseColor("#F44336");
            default:
                return Color.GRAY;
        }
    }
}
