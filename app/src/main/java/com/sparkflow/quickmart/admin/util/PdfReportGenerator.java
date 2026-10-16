package com.sparkflow.quickmart.admin.util;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.graphics.pdf.PdfDocument;
import android.os.Environment;

import com.sparkflow.quickmart.admin.data.model.OrderResponse;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Utility class to generate professional PDF sales reports.
 * Uses Android's built-in PdfDocument API — no external libraries required.
 */
public class PdfReportGenerator {

    private static final int PAGE_WIDTH = 595;  // A4 width in points
    private static final int PAGE_HEIGHT = 842; // A4 height in points
    private static final int MARGIN_LEFT = 40;
    private static final int MARGIN_RIGHT = 40;
    private static final int MARGIN_TOP = 40;
    private static final int MARGIN_BOTTOM = 40;
    private static final int CONTENT_WIDTH = PAGE_WIDTH - MARGIN_LEFT - MARGIN_RIGHT;

    private final Paint titlePaint;
    private final Paint subtitlePaint;
    private final Paint headerPaint;
    private final Paint bodyPaint;
    private final Paint smallPaint;
    private final Paint linePaint;
    private final Paint headerBgPaint;
    private final Paint altRowPaint;
    private final Paint accentPaint;
    private final Paint valueHighlightPaint;

    private PdfDocument document;
    private PdfDocument.Page currentPage;
    private Canvas canvas;
    private int pageNumber = 0;
    private float yPosition;

    public PdfReportGenerator() {
        titlePaint = new Paint();
        titlePaint.setColor(Color.parseColor("#1B5E20"));
        titlePaint.setTextSize(22);
        titlePaint.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
        titlePaint.setAntiAlias(true);

        subtitlePaint = new Paint();
        subtitlePaint.setColor(Color.parseColor("#757575"));
        subtitlePaint.setTextSize(11);
        subtitlePaint.setAntiAlias(true);

        headerPaint = new Paint();
        headerPaint.setColor(Color.WHITE);
        headerPaint.setTextSize(10);
        headerPaint.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
        headerPaint.setAntiAlias(true);

        bodyPaint = new Paint();
        bodyPaint.setColor(Color.parseColor("#212121"));
        bodyPaint.setTextSize(10);
        bodyPaint.setAntiAlias(true);

        smallPaint = new Paint();
        smallPaint.setColor(Color.parseColor("#757575"));
        smallPaint.setTextSize(9);
        smallPaint.setAntiAlias(true);

        linePaint = new Paint();
        linePaint.setColor(Color.parseColor("#E0E0E0"));
        linePaint.setStrokeWidth(0.5f);

        headerBgPaint = new Paint();
        headerBgPaint.setColor(Color.parseColor("#2E7D32"));

        altRowPaint = new Paint();
        altRowPaint.setColor(Color.parseColor("#F5F5F5"));

        accentPaint = new Paint();
        accentPaint.setColor(Color.parseColor("#2E7D32"));
        accentPaint.setTextSize(12);
        accentPaint.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
        accentPaint.setAntiAlias(true);

        valueHighlightPaint = new Paint();
        valueHighlightPaint.setColor(Color.parseColor("#1B5E20"));
        valueHighlightPaint.setTextSize(14);
        valueHighlightPaint.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
        valueHighlightPaint.setAntiAlias(true);
    }

    /**
     * Generate a PDF report and save it to the device Downloads directory.
     *
     * @param context    Application context
     * @param orders     List of orders in the date range
     * @param startDate  Start date string (formatted)
     * @param endDate    End date string (formatted)
     * @return The File object of the saved PDF, or null on failure
     */
    public File generateReport(Context context, List<OrderResponse> orders,
                               String startDate, String endDate) throws IOException {
        document = new PdfDocument();
        pageNumber = 0;

        startNewPage();

        // ==================== HEADER ====================
        drawReportHeader(startDate, endDate);

        // ==================== SUMMARY STATS ====================
        drawSummarySection(orders);

        // ==================== ORDER STATUS BREAKDOWN ====================
        drawStatusBreakdown(orders);

        // ==================== PAYMENT METHOD BREAKDOWN ====================
        drawPaymentBreakdown(orders);

        // ==================== ORDER DETAILS TABLE ====================
        drawOrderTable(orders);

        // ==================== FOOTER ====================
        drawFooter();

        // Finish the current page
        document.finishPage(currentPage);

        // Save the document
        File file = saveDocument(context, startDate, endDate);
        document.close();
        return file;
    }

    private void startNewPage() {
        if (currentPage != null) {
            drawPageNumber();
            document.finishPage(currentPage);
        }
        pageNumber++;
        PdfDocument.PageInfo pageInfo = new PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNumber).create();
        currentPage = document.startPage(pageInfo);
        canvas = currentPage.getCanvas();
        yPosition = MARGIN_TOP;
    }

    private void checkPageBreak(float requiredSpace) {
        if (yPosition + requiredSpace > PAGE_HEIGHT - MARGIN_BOTTOM - 20) {
            startNewPage();
        }
    }

    private void drawReportHeader(String startDate, String endDate) {
        // Green accent line at top
        Paint topLine = new Paint();
        topLine.setColor(Color.parseColor("#2E7D32"));
        topLine.setStrokeWidth(4);
        canvas.drawLine(MARGIN_LEFT, yPosition, PAGE_WIDTH - MARGIN_RIGHT, yPosition, topLine);
        yPosition += 20;

        // Title
        canvas.drawText("QuickMart Admin", MARGIN_LEFT, yPosition, titlePaint);
        yPosition += 18;

        // Subtitle - Sales Report
        Paint reportTitle = new Paint();
        reportTitle.setColor(Color.parseColor("#2E7D32"));
        reportTitle.setTextSize(16);
        reportTitle.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
        reportTitle.setAntiAlias(true);
        canvas.drawText("Sales Report", MARGIN_LEFT, yPosition, reportTitle);
        yPosition += 18;

        // Date range
        canvas.drawText("Period: " + startDate + " — " + endDate, MARGIN_LEFT, yPosition, subtitlePaint);
        yPosition += 14;

        // Generated date
        SimpleDateFormat sdf = new SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault());
        canvas.drawText("Generated: " + sdf.format(new Date()), MARGIN_LEFT, yPosition, smallPaint);
        yPosition += 10;

        // Separator line
        canvas.drawLine(MARGIN_LEFT, yPosition, PAGE_WIDTH - MARGIN_RIGHT, yPosition, linePaint);
        yPosition += 16;
    }

    private void drawSummarySection(List<OrderResponse> orders) {
        checkPageBreak(110);

        // Section title
        drawSectionTitle("Summary Overview");

        BigDecimal totalRevenue = BigDecimal.ZERO;
        BigDecimal totalDiscount = BigDecimal.ZERO;
        BigDecimal totalDelivery = BigDecimal.ZERO;
        int deliveredCount = 0;
        int cancelledCount = 0;

        for (OrderResponse order : orders) {
            if (order.getTotalAmount() != null) {
                totalRevenue = totalRevenue.add(order.getTotalAmount());
            }
            if (order.getDiscountAmount() != null) {
                totalDiscount = totalDiscount.add(order.getDiscountAmount());
            }
            if (order.getDeliveryCharge() != null) {
                totalDelivery = totalDelivery.add(order.getDeliveryCharge());
            }
            if ("DELIVERED".equalsIgnoreCase(order.getOrderStatus())) {
                deliveredCount++;
            }
            if ("CANCELLED".equalsIgnoreCase(order.getOrderStatus())) {
                cancelledCount++;
            }
        }

        BigDecimal avgOrder = orders.isEmpty() ? BigDecimal.ZERO :
                totalRevenue.divide(BigDecimal.valueOf(orders.size()), 2, RoundingMode.HALF_UP);

        // Draw summary box
        Paint boxPaint = new Paint();
        boxPaint.setColor(Color.parseColor("#E8F5E9"));
        canvas.drawRect(MARGIN_LEFT, yPosition, PAGE_WIDTH - MARGIN_RIGHT, yPosition + 80, boxPaint);

        float col1X = MARGIN_LEFT + 10;
        float col2X = MARGIN_LEFT + CONTENT_WIDTH / 3f + 10;
        float col3X = MARGIN_LEFT + 2 * CONTENT_WIDTH / 3f + 10;

        // Row 1
        float rowY = yPosition + 18;
        drawStatItem(col1X, rowY, "Total Revenue", "LKR " + formatCurrency(totalRevenue));
        drawStatItem(col2X, rowY, "Total Orders", String.valueOf(orders.size()));
        drawStatItem(col3X, rowY, "Avg. Order", "LKR " + formatCurrency(avgOrder));

        // Row 2
        rowY += 40;
        drawStatItem(col1X, rowY, "Delivered", String.valueOf(deliveredCount));
        drawStatItem(col2X, rowY, "Cancelled", String.valueOf(cancelledCount));
        drawStatItem(col3X, rowY, "Discounts", "LKR " + formatCurrency(totalDiscount));

        yPosition += 95;
    }

    private void drawStatItem(float x, float y, String label, String value) {
        canvas.drawText(value, x, y, valueHighlightPaint);
        canvas.drawText(label, x, y + 14, smallPaint);
    }

    private void drawStatusBreakdown(List<OrderResponse> orders) {
        checkPageBreak(100);
        drawSectionTitle("Order Status Breakdown");

        Map<String, Integer> statusCounts = new HashMap<>();
        for (OrderResponse order : orders) {
            String status = order.getOrderStatus() != null ? order.getOrderStatus() : "UNKNOWN";
            statusCounts.put(status, statusCounts.getOrDefault(status, 0) + 1);
        }

        // Draw table header
        Paint statusHeaderBg = new Paint();
        statusHeaderBg.setColor(Color.parseColor("#2E7D32"));
        canvas.drawRect(MARGIN_LEFT, yPosition, PAGE_WIDTH - MARGIN_RIGHT, yPosition + 22, statusHeaderBg);

        canvas.drawText("Status", MARGIN_LEFT + 10, yPosition + 15, headerPaint);
        canvas.drawText("Count", MARGIN_LEFT + CONTENT_WIDTH / 2f, yPosition + 15, headerPaint);
        canvas.drawText("Percentage", MARGIN_LEFT + CONTENT_WIDTH * 3 / 4f, yPosition + 15, headerPaint);
        yPosition += 22;

        int rowIndex = 0;
        for (Map.Entry<String, Integer> entry : statusCounts.entrySet()) {
            checkPageBreak(20);
            if (rowIndex % 2 == 1) {
                canvas.drawRect(MARGIN_LEFT, yPosition, PAGE_WIDTH - MARGIN_RIGHT, yPosition + 20, altRowPaint);
            }

            String percentage = orders.isEmpty() ? "0%" :
                    String.format(Locale.US, "%.1f%%", (entry.getValue() * 100.0) / orders.size());

            Paint statusTextPaint = new Paint(bodyPaint);
            statusTextPaint.setColor(getStatusColor(entry.getKey()));

            canvas.drawText(entry.getKey(), MARGIN_LEFT + 10, yPosition + 14, statusTextPaint);
            canvas.drawText(String.valueOf(entry.getValue()), MARGIN_LEFT + CONTENT_WIDTH / 2f, yPosition + 14, bodyPaint);
            canvas.drawText(percentage, MARGIN_LEFT + CONTENT_WIDTH * 3 / 4f, yPosition + 14, bodyPaint);
            yPosition += 20;
            rowIndex++;
        }
        yPosition += 10;
    }

    private void drawPaymentBreakdown(List<OrderResponse> orders) {
        checkPageBreak(80);
        drawSectionTitle("Payment Method Breakdown");

        Map<String, Integer> paymentCounts = new HashMap<>();
        Map<String, BigDecimal> paymentTotals = new HashMap<>();
        for (OrderResponse order : orders) {
            String method = order.getPaymentMethod() != null ? order.getPaymentMethod() : "Unknown";
            paymentCounts.put(method, paymentCounts.getOrDefault(method, 0) + 1);
            BigDecimal current = paymentTotals.getOrDefault(method, BigDecimal.ZERO);
            if (order.getTotalAmount() != null) {
                paymentTotals.put(method, current.add(order.getTotalAmount()));
            }
        }

        // Draw table header
        canvas.drawRect(MARGIN_LEFT, yPosition, PAGE_WIDTH - MARGIN_RIGHT, yPosition + 22, headerBgPaint);
        canvas.drawText("Payment Method", MARGIN_LEFT + 10, yPosition + 15, headerPaint);
        canvas.drawText("Orders", MARGIN_LEFT + CONTENT_WIDTH / 3f, yPosition + 15, headerPaint);
        canvas.drawText("Revenue", MARGIN_LEFT + 2 * CONTENT_WIDTH / 3f, yPosition + 15, headerPaint);
        yPosition += 22;

        int rowIndex = 0;
        for (Map.Entry<String, Integer> entry : paymentCounts.entrySet()) {
            checkPageBreak(20);
            if (rowIndex % 2 == 1) {
                canvas.drawRect(MARGIN_LEFT, yPosition, PAGE_WIDTH - MARGIN_RIGHT, yPosition + 20, altRowPaint);
            }
            BigDecimal revenue = paymentTotals.getOrDefault(entry.getKey(), BigDecimal.ZERO);
            canvas.drawText(entry.getKey(), MARGIN_LEFT + 10, yPosition + 14, bodyPaint);
            canvas.drawText(String.valueOf(entry.getValue()), MARGIN_LEFT + CONTENT_WIDTH / 3f, yPosition + 14, bodyPaint);
            canvas.drawText("LKR " + formatCurrency(revenue), MARGIN_LEFT + 2 * CONTENT_WIDTH / 3f, yPosition + 14, bodyPaint);
            yPosition += 20;
            rowIndex++;
        }
        yPosition += 10;
    }

    private void drawOrderTable(List<OrderResponse> orders) {
        checkPageBreak(60);
        drawSectionTitle("Order Details");

        // Table Header
        canvas.drawRect(MARGIN_LEFT, yPosition, PAGE_WIDTH - MARGIN_RIGHT, yPosition + 22, headerBgPaint);

        float col1 = MARGIN_LEFT + 6;
        float col2 = MARGIN_LEFT + 80;
        float col3 = MARGIN_LEFT + 200;
        float col4 = MARGIN_LEFT + 300;
        float col5 = MARGIN_LEFT + 410;

        canvas.drawText("Order #", col1, yPosition + 15, headerPaint);
        canvas.drawText("Customer", col2, yPosition + 15, headerPaint);
        canvas.drawText("Status", col3, yPosition + 15, headerPaint);
        canvas.drawText("Date", col4, yPosition + 15, headerPaint);
        canvas.drawText("Amount", col5, yPosition + 15, headerPaint);
        yPosition += 22;

        // Table rows
        for (int i = 0; i < orders.size(); i++) {
            checkPageBreak(22);

            OrderResponse order = orders.get(i);

            if (i % 2 == 1) {
                canvas.drawRect(MARGIN_LEFT, yPosition, PAGE_WIDTH - MARGIN_RIGHT, yPosition + 20, altRowPaint);
            }

            String orderNum = order.getOrderNumber() != null ? order.getOrderNumber() : "-";
            if (orderNum.length() > 10) {
                orderNum = orderNum.substring(0, 10) + "..";
            }
            String customer = order.getCustomerName() != null ? order.getCustomerName() : "-";
            if (customer.length() > 14) {
                customer = customer.substring(0, 14) + "..";
            }
            String status = order.getOrderStatus() != null ? order.getOrderStatus() : "-";
            String date = formatOrderDate(order.getOrderedAt());
            String amount = order.getTotalAmount() != null ? "LKR " + formatCurrency(order.getTotalAmount()) : "-";

            canvas.drawText(orderNum, col1, yPosition + 14, bodyPaint);
            canvas.drawText(customer, col2, yPosition + 14, bodyPaint);

            Paint statusPaint = new Paint(bodyPaint);
            statusPaint.setColor(getStatusColor(status));
            statusPaint.setTextSize(9);
            statusPaint.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
            canvas.drawText(status, col3, yPosition + 14, statusPaint);

            canvas.drawText(date, col4, yPosition + 14, smallPaint);
            canvas.drawText(amount, col5, yPosition + 14, bodyPaint);

            yPosition += 20;

            // Subtle divider
            canvas.drawLine(MARGIN_LEFT, yPosition, PAGE_WIDTH - MARGIN_RIGHT, yPosition, linePaint);
        }

        yPosition += 10;
    }

    private void drawFooter() {
        checkPageBreak(30);
        yPosition += 10;
        canvas.drawLine(MARGIN_LEFT, yPosition, PAGE_WIDTH - MARGIN_RIGHT, yPosition, linePaint);
        yPosition += 14;
        canvas.drawText("This report was auto-generated by QuickMart Admin App.", MARGIN_LEFT, yPosition, smallPaint);
        yPosition += 12;
        canvas.drawText("© " + java.util.Calendar.getInstance().get(java.util.Calendar.YEAR) + " QuickMart — Confidential",
                MARGIN_LEFT, yPosition, smallPaint);
    }

    private void drawPageNumber() {
        Paint pagePaint = new Paint(smallPaint);
        pagePaint.setTextAlign(Paint.Align.CENTER);
        canvas.drawText("Page " + pageNumber, PAGE_WIDTH / 2f, PAGE_HEIGHT - 20, pagePaint);
    }

    private void drawSectionTitle(String title) {
        checkPageBreak(30);
        yPosition += 6;

        // Green left accent bar
        Paint barPaint = new Paint();
        barPaint.setColor(Color.parseColor("#2E7D32"));
        canvas.drawRect(MARGIN_LEFT, yPosition, MARGIN_LEFT + 4, yPosition + 16, barPaint);

        canvas.drawText(title, MARGIN_LEFT + 10, yPosition + 13, accentPaint);
        yPosition += 24;
    }

    private File saveDocument(Context context, String startDate, String endDate) throws IOException {
        // Save to Downloads directory
        File downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS);
        if (!downloadsDir.exists()) {
            downloadsDir.mkdirs();
        }

        String safeStart = startDate.replace("/", "-").replace(" ", "_");
        String safeEnd = endDate.replace("/", "-").replace(" ", "_");
        String fileName = "QuickMart_Report_" + safeStart + "_to_" + safeEnd + ".pdf";

        File file = new File(downloadsDir, fileName);

        // If file exists, add a timestamp suffix
        if (file.exists()) {
            String timestamp = new SimpleDateFormat("HHmmss", Locale.getDefault()).format(new Date());
            fileName = "QuickMart_Report_" + safeStart + "_to_" + safeEnd + "_" + timestamp + ".pdf";
            file = new File(downloadsDir, fileName);
        }

        FileOutputStream fos = new FileOutputStream(file);
        document.writeTo(fos);
        fos.flush();
        fos.close();

        return file;
    }

    private String formatCurrency(BigDecimal value) {
        if (value == null) return "0.00";
        NumberFormat nf = NumberFormat.getNumberInstance(Locale.US);
        nf.setMinimumFractionDigits(2);
        nf.setMaximumFractionDigits(2);
        return nf.format(value);
    }

    private String formatOrderDate(String dateStr) {
        if (dateStr == null || dateStr.isEmpty()) return "-";
        try {
            // Try ISO format first
            SimpleDateFormat isoFormat = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.getDefault());
            Date date = isoFormat.parse(dateStr);
            if (date != null) {
                SimpleDateFormat outputFormat = new SimpleDateFormat("dd/MM/yy", Locale.getDefault());
                return outputFormat.format(date);
            }
        } catch (Exception e) {
            // Try without time
            try {
                SimpleDateFormat simpleFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
                Date date = simpleFormat.parse(dateStr);
                if (date != null) {
                    SimpleDateFormat outputFormat = new SimpleDateFormat("dd/MM/yy", Locale.getDefault());
                    return outputFormat.format(date);
                }
            } catch (Exception e2) {
                // Return truncated original string
                return dateStr.length() > 10 ? dateStr.substring(0, 10) : dateStr;
            }
        }
        return dateStr.length() > 10 ? dateStr.substring(0, 10) : dateStr;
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
