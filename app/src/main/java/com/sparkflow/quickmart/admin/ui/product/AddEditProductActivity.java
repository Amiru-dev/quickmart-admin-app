package com.sparkflow.quickmart.admin.ui.product;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.text.TextUtils;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;

import com.bumptech.glide.Glide;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.switchmaterial.SwitchMaterial;
import com.google.android.material.textfield.TextInputEditText;
import com.sparkflow.quickmart.admin.R;
import com.sparkflow.quickmart.admin.data.api.ApiClient;
import com.sparkflow.quickmart.admin.data.model.*;
import com.sparkflow.quickmart.admin.util.Constants;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AddEditProductActivity extends AppCompatActivity {

    private TextInputEditText etName, etDescription, etPrice, etDiscountPrice, etStock, etUnit, etBarcode;
    private Spinner spinnerCategory;
    private SwitchMaterial switchFeatured;
    private ImageView ivProductImage;
    private MaterialButton btnSave, btnDelete;
    private ProgressBar progressUpload, progressSave;
    private Toolbar toolbar;

    private long productId = -1;
    private String uploadedImageUrl = null;
    private Uri photoUri;
    private String currentPhotoPath;
    private List<CategoryResponse> categoryList = new ArrayList<>();
    private List<String> categoryNames = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_edit_product);

        initViews();
        setupToolbar();
        loadCategories();

        productId = getIntent().getLongExtra(Constants.EXTRA_PRODUCT_ID, -1);
        if (productId > 0) {
            toolbar.setTitle(R.string.edit_product);
            btnDelete.setVisibility(View.VISIBLE);
        } else {
            toolbar.setTitle(R.string.add_product);
            String initialBarcode = getIntent().getStringExtra(Constants.EXTRA_BARCODE);
            if (initialBarcode != null && !initialBarcode.trim().isEmpty()) {
                etBarcode.setText(initialBarcode.trim());
            }
        }

        findViewById(R.id.imageContainer).setOnClickListener(v -> showImagePicker());
        btnSave.setOnClickListener(v -> saveProduct());
        btnDelete.setOnClickListener(v -> confirmDelete());
    }

    private void initViews() {
        toolbar = findViewById(R.id.toolbar);
        etName = findViewById(R.id.etName);
        etDescription = findViewById(R.id.etDescription);
        etPrice = findViewById(R.id.etPrice);
        etDiscountPrice = findViewById(R.id.etDiscountPrice);
        etStock = findViewById(R.id.etStock);
        etUnit = findViewById(R.id.etUnit);
        etBarcode = findViewById(R.id.etBarcode);
        spinnerCategory = findViewById(R.id.spinnerCategory);
        switchFeatured = findViewById(R.id.switchFeatured);
        ivProductImage = findViewById(R.id.ivProductImage);
        btnSave = findViewById(R.id.btnSave);
        btnDelete = findViewById(R.id.btnDelete);
        progressUpload = findViewById(R.id.progressUpload);
        progressSave = findViewById(R.id.progressSave);
    }

    private void setupToolbar() {
        toolbar.setNavigationOnClickListener(v -> finish());
    }

    private void loadCategories() {
        ApiClient.getApiService().getAllCategories().enqueue(new Callback<ApiResponse<List<CategoryResponse>>>() {
            @Override
            public void onResponse(Call<ApiResponse<List<CategoryResponse>>> call,
                                   Response<ApiResponse<List<CategoryResponse>>> response) {
                if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                    categoryList.clear();
                    categoryNames.clear();
                    categoryList.addAll(response.body().getData());
                    for (CategoryResponse c : categoryList) {
                        categoryNames.add(c.getName());
                    }
                    ArrayAdapter<String> adapter = new ArrayAdapter<>(AddEditProductActivity.this,
                            android.R.layout.simple_spinner_dropdown_item, categoryNames);
                    spinnerCategory.setAdapter(adapter);

                    if (productId > 0) loadProduct();
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<List<CategoryResponse>>> call, Throwable t) {
                Toast.makeText(AddEditProductActivity.this, "Failed to load categories", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void loadProduct() {
        ApiClient.getApiService().getProduct(productId, null).enqueue(new Callback<ApiResponse<ProductResponse>>() {
            @Override
            public void onResponse(Call<ApiResponse<ProductResponse>> call,
                                   Response<ApiResponse<ProductResponse>> response) {
                if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                    ProductResponse p = response.body().getData();
                    etName.setText(p.getName());
                    etDescription.setText(p.getDescription());
                    etPrice.setText(p.getPrice() != null ? p.getPrice().toPlainString() : "");
                    etDiscountPrice.setText(p.getDiscountPrice() != null ? p.getDiscountPrice().toPlainString() : "");
                    etStock.setText(p.getStockQuantity() != null ? String.valueOf(p.getStockQuantity()) : "0");
                    etUnit.setText(p.getUnit());
                    etBarcode.setText(p.getBarcode());
                    switchFeatured.setChecked(p.getIsFeatured() != null && p.getIsFeatured());
                    uploadedImageUrl = p.getImageUrl();

                    if (p.getImageUrl() != null) {
                        Glide.with(AddEditProductActivity.this).load(p.getImageUrl()).into(ivProductImage);
                    }

                    // Select correct category in spinner
                    for (int i = 0; i < categoryList.size(); i++) {
                        if (categoryList.get(i).getId().equals(p.getCategoryId())) {
                            spinnerCategory.setSelection(i);
                            break;
                        }
                    }
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<ProductResponse>> call, Throwable t) {
            }
        });
    }

    private void showImagePicker() {
        String[] options = {"Take Photo", "Choose from Gallery"};
        new AlertDialog.Builder(this)
                .setTitle("Product Image")
                .setItems(options, (d, which) -> {
                    if (which == 0) openCamera();
                    else openGallery();
                })
                .show();
    }

    private void openCamera() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.CAMERA}, Constants.RC_CAMERA);
            return;
        }
        Intent intent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        File photoFile = createImageFile();
        if (photoFile != null) {
            photoUri = FileProvider.getUriForFile(this, getPackageName() + ".fileprovider", photoFile);
            intent.putExtra(MediaStore.EXTRA_OUTPUT, photoUri);
            startActivityForResult(intent, Constants.RC_CAMERA);
        }
    }

    private void openGallery() {
        Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        startActivityForResult(intent, Constants.RC_GALLERY);
    }

    private File createImageFile() {
        try {
            String timeStamp = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(new Date());
            File storageDir = getExternalFilesDir(Environment.DIRECTORY_PICTURES);
            File image = File.createTempFile("PROD_" + timeStamp, ".jpg", storageDir);
            currentPhotoPath = image.getAbsolutePath();
            return image;
        } catch (IOException e) {
            return null;
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode != RESULT_OK) return;

        Uri imageUri = null;
        if (requestCode == Constants.RC_CAMERA) imageUri = photoUri;
        else if (requestCode == Constants.RC_GALLERY && data != null) imageUri = data.getData();

        if (imageUri != null) {
            ivProductImage.setImageURI(imageUri);
            uploadImage(imageUri);
        }
    }

    private void uploadImage(Uri uri) {
        progressUpload.setVisibility(View.VISIBLE);
        try {
            File file;
            if (currentPhotoPath != null && new File(currentPhotoPath).exists()) {
                file = new File(currentPhotoPath);
            } else {
                file = createTempFromUri(uri);
            }

            RequestBody reqBody = RequestBody.create(MediaType.parse("image/*"), file);
            MultipartBody.Part part = MultipartBody.Part.createFormData("file", file.getName(), reqBody);

            ApiClient.getApiService().uploadProductImage(part).enqueue(new Callback<ApiResponse<Map<String, String>>>() {
                @Override
                public void onResponse(Call<ApiResponse<Map<String, String>>> call,
                                       Response<ApiResponse<Map<String, String>>> response) {
                    progressUpload.setVisibility(View.GONE);
                    currentPhotoPath = null;
                    if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                        uploadedImageUrl = response.body().getData().get("imageUrl");
                        Toast.makeText(AddEditProductActivity.this, "Image uploaded", Toast.LENGTH_SHORT).show();
                    }
                }

                @Override
                public void onFailure(Call<ApiResponse<Map<String, String>>> call, Throwable t) {
                    progressUpload.setVisibility(View.GONE);
                    currentPhotoPath = null;
                }
            });
        } catch (Exception e) {
            progressUpload.setVisibility(View.GONE);
        }
    }

    private File createTempFromUri(Uri uri) throws IOException {
        File temp = File.createTempFile("upload", ".jpg", getCacheDir());
        InputStream is = getContentResolver().openInputStream(uri);
        OutputStream os = new FileOutputStream(temp);
        byte[] buf = new byte[4096];
        int len;
        while ((len = is.read(buf)) > 0) os.write(buf, 0, len);
        os.close();
        is.close();
        return temp;
    }

    private void saveProduct() {
        String name = getText(etName);
        String desc = getText(etDescription);
        String priceStr = getText(etPrice);
        String discountStr = getText(etDiscountPrice);
        String stockStr = getText(etStock);
        String unit = getText(etUnit);
        String barcode = getText(etBarcode);

        if (TextUtils.isEmpty(name)) {
            etName.setError("Required");
            return;
        }
        if (TextUtils.isEmpty(priceStr)) {
            etPrice.setError("Required");
            return;
        }
        if (categoryList.isEmpty()) {
            Toast.makeText(this, "No categories", Toast.LENGTH_SHORT).show();
            return;
        }

        progressSave.setVisibility(View.VISIBLE);
        btnSave.setEnabled(false);

        CreateProductRequest request = new CreateProductRequest();
        request.setCategoryId(categoryList.get(spinnerCategory.getSelectedItemPosition()).getId());
        request.setName(name);
        request.setDescription(desc);
        request.setPrice(new BigDecimal(priceStr));
        if (!TextUtils.isEmpty(discountStr)) request.setDiscountPrice(new BigDecimal(discountStr));
        request.setStockQuantity(TextUtils.isEmpty(stockStr) ? 0 : Integer.parseInt(stockStr));
        request.setUnit(TextUtils.isEmpty(unit) ? "piece" : unit);
        request.setBarcode(barcode);
        request.setImageUrl(uploadedImageUrl);
        request.setIsFeatured(switchFeatured.isChecked());

        Callback<ApiResponse<ProductResponse>> callback = new Callback<ApiResponse<ProductResponse>>() {
            @Override
            public void onResponse(Call<ApiResponse<ProductResponse>> call,
                                   Response<ApiResponse<ProductResponse>> response) {
                progressSave.setVisibility(View.GONE);
                btnSave.setEnabled(true);
                if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                    Toast.makeText(AddEditProductActivity.this, "Saved!", Toast.LENGTH_SHORT).show();
                    finish();
                } else {
                    String msg = response.body() != null ? response.body().getMessage() : "Failed";
                    Toast.makeText(AddEditProductActivity.this, msg, Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<ProductResponse>> call, Throwable t) {
                progressSave.setVisibility(View.GONE);
                btnSave.setEnabled(true);
                Toast.makeText(AddEditProductActivity.this, "Error", Toast.LENGTH_SHORT).show();
            }
        };

        if (productId > 0) {
            ApiClient.getApiService().updateProduct(productId, request).enqueue(callback);
        } else {
            ApiClient.getApiService().createProduct(request).enqueue(callback);
        }
    }

    private void confirmDelete() {
        new AlertDialog.Builder(this)
                .setTitle("Delete Product")
                .setMessage("Are you sure you want to delete this product?")
                .setPositiveButton("Delete", (d, w) -> deleteProduct())
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void deleteProduct() {
        ApiClient.getApiService().deleteProduct(productId).enqueue(new Callback<ApiResponse<Void>>() {
            @Override
            public void onResponse(Call<ApiResponse<Void>> call, Response<ApiResponse<Void>> response) {
                if (response.isSuccessful()) {
                    Toast.makeText(AddEditProductActivity.this, "Deleted", Toast.LENGTH_SHORT).show();
                    finish();
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<Void>> call, Throwable t) {
                Toast.makeText(AddEditProductActivity.this, "Failed", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private String getText(TextInputEditText et) {
        return et.getText() != null ? et.getText().toString().trim() : "";
    }
}