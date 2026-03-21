package com.sparkflow.quickmart.admin.ui.category;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.text.TextUtils;
import android.view.View;
import android.widget.ImageView;
import android.widget.ProgressBar;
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
import com.google.android.material.textfield.TextInputEditText;
import com.sparkflow.quickmart.admin.R;
import com.sparkflow.quickmart.admin.data.api.ApiClient;
import com.sparkflow.quickmart.admin.data.model.ApiResponse;
import com.sparkflow.quickmart.admin.data.model.CategoryResponse;
import com.sparkflow.quickmart.admin.data.model.CreateCategoryRequest;
import com.sparkflow.quickmart.admin.util.Constants;

import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.Map;

import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AddEditCategoryActivity extends AppCompatActivity {

    private TextInputEditText etName, etDescription, etDisplayOrder;
    private ImageView ivCategoryImage;
    private MaterialButton btnSave;
    private ProgressBar progressUpload, progressSave;
    private Toolbar toolbar;

    private long categoryId = -1;
    private String uploadedImageUrl = null;
    private Uri photoUri;
    private String currentPhotoPath;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_edit_category);

        initViews();
        setupToolbar();

        categoryId = getIntent().getLongExtra(Constants.EXTRA_CATEGORY_ID, -1);
        if (categoryId > 0) {
            toolbar.setTitle(R.string.edit_category);
            loadCategory();
        } else {
            toolbar.setTitle(R.string.add_category);
        }

        findViewById(R.id.imageContainer).setOnClickListener(v -> showImagePicker());
        btnSave.setOnClickListener(v -> saveCategory());
    }

    private void initViews() {
        toolbar = findViewById(R.id.toolbar);
        etName = findViewById(R.id.etName);
        etDescription = findViewById(R.id.etDescription);
        etDisplayOrder = findViewById(R.id.etDisplayOrder);
        ivCategoryImage = findViewById(R.id.ivCategoryImage);
        btnSave = findViewById(R.id.btnSave);
        progressUpload = findViewById(R.id.progressUpload);
        progressSave = findViewById(R.id.progressSave);
    }

    private void setupToolbar() {
        toolbar.setNavigationOnClickListener(v -> finish());
    }

    private void loadCategory() {
        ApiClient.getApiService().getCategory(categoryId).enqueue(new Callback<ApiResponse<CategoryResponse>>() {
            @Override
            public void onResponse(Call<ApiResponse<CategoryResponse>> call,
                                   Response<ApiResponse<CategoryResponse>> response) {
                if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                    CategoryResponse cat = response.body().getData();
                    etName.setText(cat.getName());
                    etDescription.setText(cat.getDescription());
                    etDisplayOrder.setText(cat.getDisplayOrder() != null ? String.valueOf(cat.getDisplayOrder()) : "0");
                    uploadedImageUrl = cat.getImageUrl();

                    if (cat.getImageUrl() != null) {
                        Glide.with(AddEditCategoryActivity.this).load(cat.getImageUrl()).into(ivCategoryImage);
                    }
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<CategoryResponse>> call, Throwable t) {
                Toast.makeText(AddEditCategoryActivity.this, "Failed to load", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void showImagePicker() {
        String[] options = {"Take Photo", "Choose from Gallery"};
        new AlertDialog.Builder(this)
                .setTitle("Upload Image")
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
            File image = File.createTempFile("CAT_" + timeStamp, ".jpg", storageDir);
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
        if (requestCode == Constants.RC_CAMERA) {
            imageUri = photoUri;
        } else if (requestCode == Constants.RC_GALLERY && data != null) {
            imageUri = data.getData();
        }

        if (imageUri != null) {
            ivCategoryImage.setImageURI(imageUri);
            uploadImage(imageUri);
        }
    }

    private void uploadImage(Uri uri) {
        progressUpload.setVisibility(View.VISIBLE);

        try {
            File file = new File(getFilePathFromUri(uri));
            if (!file.exists()) {
                // Fallback for content URIs
                file = createTempFileFromUri(uri);
            }

            RequestBody reqBody = RequestBody.create(MediaType.parse("image/*"), file);
            MultipartBody.Part part = MultipartBody.Part.createFormData("file", file.getName(), reqBody);

            ApiClient.getApiService().uploadCategoryImage(part).enqueue(new Callback<ApiResponse<Map<String, String>>>() {
                @Override
                public void onResponse(Call<ApiResponse<Map<String, String>>> call,
                                       Response<ApiResponse<Map<String, String>>> response) {
                    progressUpload.setVisibility(View.GONE);
                    if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                        uploadedImageUrl = response.body().getData().get("imageUrl");
                        Toast.makeText(AddEditCategoryActivity.this, "Image uploaded", Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(AddEditCategoryActivity.this, "Upload failed", Toast.LENGTH_SHORT).show();
                    }
                }

                @Override
                public void onFailure(Call<ApiResponse<Map<String, String>>> call, Throwable t) {
                    progressUpload.setVisibility(View.GONE);
                    Toast.makeText(AddEditCategoryActivity.this, "Upload error", Toast.LENGTH_SHORT).show();
                }
            });
        } catch (Exception e) {
            progressUpload.setVisibility(View.GONE);
            Toast.makeText(this, "File error", Toast.LENGTH_SHORT).show();
        }
    }

    private File createTempFileFromUri(Uri uri) throws IOException {
        File tempFile = File.createTempFile("upload", ".jpg", getCacheDir());
        java.io.InputStream is = getContentResolver().openInputStream(uri);
        java.io.OutputStream os = new java.io.FileOutputStream(tempFile);
        byte[] buf = new byte[4096];
        int len;
        while ((len = is.read(buf)) > 0) os.write(buf, 0, len);
        os.close();
        is.close();
        return tempFile;
    }

    private String getFilePathFromUri(Uri uri) {
        if (currentPhotoPath != null) return currentPhotoPath;
        return uri.getPath() != null ? uri.getPath() : "";
    }

    private void saveCategory() {
        String name = etName.getText() != null ? etName.getText().toString().trim() : "";
        String desc = etDescription.getText() != null ? etDescription.getText().toString().trim() : "";
        String orderStr = etDisplayOrder.getText() != null ? etDisplayOrder.getText().toString().trim() : "0";

        if (TextUtils.isEmpty(name)) {
            etName.setError("Required");
            return;
        }

        int displayOrder = 0;
        try {
            displayOrder = Integer.parseInt(orderStr);
        } catch (Exception ignored) {
        }

        progressSave.setVisibility(View.VISIBLE);
        btnSave.setEnabled(false);

        CreateCategoryRequest request = new CreateCategoryRequest(name, desc, uploadedImageUrl, displayOrder);

        Callback<ApiResponse<CategoryResponse>> callback = new Callback<ApiResponse<CategoryResponse>>() {
            @Override
            public void onResponse(Call<ApiResponse<CategoryResponse>> call,
                                   Response<ApiResponse<CategoryResponse>> response) {
                progressSave.setVisibility(View.GONE);
                btnSave.setEnabled(true);
                if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                    Toast.makeText(AddEditCategoryActivity.this, "Saved!", Toast.LENGTH_SHORT).show();
                    finish();
                } else {
                    String msg = response.body() != null ? response.body().getMessage() : "Save failed";
                    Toast.makeText(AddEditCategoryActivity.this, msg, Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<CategoryResponse>> call, Throwable t) {
                progressSave.setVisibility(View.GONE);
                btnSave.setEnabled(true);
                Toast.makeText(AddEditCategoryActivity.this, "Error saving", Toast.LENGTH_SHORT).show();
            }
        };

        if (categoryId > 0) {
            ApiClient.getApiService().updateCategory(categoryId, request).enqueue(callback);
        } else {
            ApiClient.getApiService().createCategory(request).enqueue(callback);
        }
    }
}