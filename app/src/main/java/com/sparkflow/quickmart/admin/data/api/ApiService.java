package com.sparkflow.quickmart.admin.data.api;

import com.sparkflow.quickmart.admin.data.model.*;

import java.util.List;
import java.util.Map;

import okhttp3.MultipartBody;
import retrofit2.Call;
import retrofit2.http.*;

public interface ApiService {

    // ==================== AUTH ====================
    @POST("auth/admin/login")
    Call<ApiResponse<AuthResponse>> adminLogin(@Body AdminLoginRequest request);

    // ==================== DASHBOARD ====================
    @GET("dashboard/admin")
    Call<ApiResponse<DashboardResponse>> getDashboard();

    // ==================== CATEGORIES ====================
    @GET("categories/all")
    Call<ApiResponse<List<CategoryResponse>>> getAllCategories();

    @GET("categories/{id}")
    Call<ApiResponse<CategoryResponse>> getCategory(@Path("id") long id);

    @POST("categories")
    Call<ApiResponse<CategoryResponse>> createCategory(@Body CreateCategoryRequest request);

    @PUT("categories/{id}")
    Call<ApiResponse<CategoryResponse>> updateCategory(@Path("id") long id, @Body CreateCategoryRequest request);

    @DELETE("categories/{id}")
    Call<ApiResponse<Void>> deleteCategory(@Path("id") long id);

    // ==================== PRODUCTS ====================
    @GET("products")
    Call<ApiResponse<List<ProductResponse>>> getAllProducts();

    @GET("products/category/{categoryId}")
    Call<ApiResponse<List<ProductResponse>>> getProductsByCategory(@Path("categoryId") long categoryId);

    @GET("products/{id}")
    Call<ApiResponse<ProductResponse>> getProduct(@Path("id") long id, @Query("userId") Long userId);

    @POST("products")
    Call<ApiResponse<ProductResponse>> createProduct(@Body CreateProductRequest request);

    @PUT("products/{id}")
    Call<ApiResponse<ProductResponse>> updateProduct(@Path("id") long id, @Body CreateProductRequest request);

    @DELETE("products/{id}")
    Call<ApiResponse<Void>> deleteProduct(@Path("id") long id);

    // ==================== ORDERS ====================
    @GET("orders")
    Call<ApiResponse<List<OrderResponse>>> getAllOrders();

    @GET("orders/{id}")
    Call<ApiResponse<OrderResponse>> getOrder(@Path("id") long id);

    @GET("orders/status/{status}")
    Call<ApiResponse<List<OrderResponse>>> getOrdersByStatus(@Path("status") String status);

    @PUT("orders/{id}/status")
    Call<ApiResponse<OrderResponse>> updateOrderStatus(@Path("id") long id, @Body Map<String, Object> body);

    @PUT("orders/{id}/assign-rider")
    Call<ApiResponse<OrderResponse>> assignRider(@Path("id") long id, @Body AssignRiderRequest request);

    // ==================== RIDERS ====================
    @GET("riders/pending")
    Call<ApiResponse<List<RiderResponse>>> getPendingRiders();

    @GET("riders/approved")
    Call<ApiResponse<List<RiderResponse>>> getApprovedRiders();

    @GET("riders/available")
    Call<ApiResponse<List<RiderResponse>>> getAvailableRiders();

    @GET("riders/{id}")
    Call<ApiResponse<RiderResponse>> getRider(@Path("id") long id);

    @PUT("riders/{id}/approve")
    Call<ApiResponse<RiderResponse>> approveRider(@Path("id") long id, @Query("adminId") long adminId);

    @PUT("riders/{id}/reject")
    Call<ApiResponse<RiderResponse>> rejectRider(@Path("id") long id);

    // ==================== NOTIFICATIONS ====================
    @GET("notifications/{userId}")
    Call<ApiResponse<List<NotificationResponse>>> getNotifications(@Path("userId") long userId);

    @GET("notifications/{userId}/unread-count")
    Call<ApiResponse<Map<String, Long>>> getUnreadCount(@Path("userId") long userId);

    @PUT("notifications/read/{notificationId}")
    Call<ApiResponse<Void>> markNotificationRead(@Path("notificationId") long notificationId);

    @PUT("notifications/{userId}/read-all")
    Call<ApiResponse<Void>> markAllRead(@Path("userId") long userId);

    // ==================== SETTINGS ====================
    @GET("settings")
    Call<ApiResponse<Map<String, String>>> getSettings();

    @GET("settings/{key}")
    Call<ApiResponse<Map<String, String>>> getSetting(@Path("key") String key);

    @PUT("settings")
    Call<ApiResponse<Void>> updateSetting(@Body UpdateSettingRequest request);

    // ==================== USER ====================
    @GET("users/{id}")
    Call<ApiResponse<UserResponse>> getUser(@Path("id") long id);

    @PUT("users/{userId}/device-token")
    Call<ApiResponse<Void>> updateDeviceToken(@Path("userId") long userId, @Body Map<String, String> body);

    // ==================== FILE UPLOAD ====================
    @Multipart
    @POST("upload/product")
    Call<ApiResponse<Map<String, String>>> uploadProductImage(@Part MultipartBody.Part file);

    @Multipart
    @POST("upload/category")
    Call<ApiResponse<Map<String, String>>> uploadCategoryImage(@Part MultipartBody.Part file);

    @Multipart
    @POST("upload/banner")
    Call<ApiResponse<Map<String, String>>> uploadBannerImage(@Part MultipartBody.Part file);
}