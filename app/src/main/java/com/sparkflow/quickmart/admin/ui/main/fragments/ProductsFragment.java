package com.sparkflow.quickmart.admin.ui.main.fragments;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.sparkflow.quickmart.admin.R;
import com.sparkflow.quickmart.admin.adapter.ProductAdapter;
import com.sparkflow.quickmart.admin.data.api.ApiClient;
import com.sparkflow.quickmart.admin.data.model.ApiResponse;
import com.sparkflow.quickmart.admin.data.model.ProductResponse;
import com.sparkflow.quickmart.admin.ui.product.AddEditProductActivity;
import com.sparkflow.quickmart.admin.util.BarcodeScanReceiver;
import com.sparkflow.quickmart.admin.util.Constants;
import com.sparkflow.quickmart.admin.util.EmptyStateHelper;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ProductsFragment extends Fragment implements BarcodeScanReceiver {

    private RecyclerView recyclerView;
    private SwipeRefreshLayout swipeRefresh;
    private ProductAdapter adapter;
    private final List<ProductResponse> allProductList = new ArrayList<>();
    private final List<ProductResponse> displayedProductList = new ArrayList<>();
    private EmptyStateHelper emptyStateHelper;

    private EditText etSearch;
    private ImageView ivClearSearch;
    private View btnScanBadge;
    private TextView tvProductCount;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_products, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        initViews(view);
        setupRecyclerView();
        setupSearch();
        setupSwipeRefresh();

        view.findViewById(R.id.fab).setOnClickListener(v ->
                startActivity(new Intent(requireContext(), AddEditProductActivity.class)));
    }

    private void initViews(View view) {
        swipeRefresh = view.findViewById(R.id.swipeRefresh);
        recyclerView = view.findViewById(R.id.recyclerView);
        tvProductCount = view.findViewById(R.id.tvProductCount);
        etSearch = view.findViewById(R.id.etSearch);
        ivClearSearch = view.findViewById(R.id.ivClearSearch);
        btnScanBadge = view.findViewById(R.id.btnScanBadge);

        TextView tvTitle = view.findViewById(R.id.tvTitle);
        tvTitle.setText(R.string.products);

        emptyStateHelper = new EmptyStateHelper(view);
    }

    private void setupRecyclerView() {
        recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        adapter = new ProductAdapter(requireContext(), displayedProductList);
        recyclerView.setAdapter(adapter);
    }

    private void setupSwipeRefresh() {
        swipeRefresh.setColorSchemeResources(R.color.primary);
        swipeRefresh.setOnRefreshListener(this::loadProducts);
    }

    private void setupSearch() {
        // Real-time text watcher (handles soft keyboard and scanner typing)
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                ivClearSearch.setVisibility(s.length() > 0 ? View.VISIBLE : View.GONE);
                filterProducts(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        // Clear search button
        ivClearSearch.setOnClickListener(v -> {
            etSearch.setText("");
            hideKeyboard();
        });

        // Scan badge / status button
        btnScanBadge.setOnClickListener(v -> {
            etSearch.requestFocus();
            showKeyboard();
            Toast.makeText(requireContext(), "Scan a barcode or type to search", Toast.LENGTH_SHORT).show();
        });

        // Submit action (triggered by Enter key on physical scanner or soft keyboard search button)
        etSearch.setOnEditorActionListener((v, actionId, event) -> {
            boolean isEnterKey = event != null && event.getKeyCode() == KeyEvent.KEYCODE_ENTER
                    && event.getAction() == KeyEvent.ACTION_DOWN;

            if (actionId == EditorInfo.IME_ACTION_SEARCH || actionId == EditorInfo.IME_ACTION_DONE || isEnterKey) {
                String query = etSearch.getText().toString().trim();
                if (!query.isEmpty()) {
                    handleSearchSubmit(query);
                }
                return true;
            }
            return false;
        });
    }

    private void handleSearchSubmit(String query) {
        hideKeyboard();

        String trimmedQuery = query.trim();

        // 1. Check for an exact barcode match first
        ProductResponse exactMatch = null;
        for (ProductResponse p : displayedProductList) {
            if (p.getBarcode() != null && p.getBarcode().trim().equalsIgnoreCase(trimmedQuery)) {
                exactMatch = p;
                break;
            }
        }

        // 2. If no exact barcode match, but exactly 1 product is filtered, use that
        if (exactMatch == null && displayedProductList.size() == 1) {
            exactMatch = displayedProductList.get(0);
        }

        if (exactMatch != null) {
            Toast.makeText(requireContext(), "Found: " + exactMatch.getName(), Toast.LENGTH_SHORT).show();
            Intent intent = new Intent(requireContext(), AddEditProductActivity.class);
            intent.putExtra(Constants.EXTRA_PRODUCT_ID, exactMatch.getId());
            startActivity(intent);
        } else if (displayedProductList.isEmpty()) {
            Toast.makeText(requireContext(), "No product found for \"" + query + "\"", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onBarcodeScanned(String barcode) {
        if (!isAdded() || etSearch == null) return;

        etSearch.setText(barcode);
        etSearch.setSelection(barcode.length());
        handleSearchSubmit(barcode);
    }

    private void filterProducts(String rawQuery) {
        String q = rawQuery.toLowerCase().trim();
        displayedProductList.clear();

        if (q.isEmpty()) {
            displayedProductList.addAll(allProductList);
            if (allProductList.isEmpty()) {
                recyclerView.setVisibility(View.GONE);
                emptyStateHelper.show(
                        "No Products",
                        "Add your first product to\nstart selling.",
                        "Add Product",
                        v -> startActivity(new Intent(requireContext(), AddEditProductActivity.class))
                );
            } else {
                recyclerView.setVisibility(View.VISIBLE);
                emptyStateHelper.hide();
            }
        } else {
            for (ProductResponse p : allProductList) {
                boolean nameMatches = p.getName() != null
                        && p.getName().toLowerCase().contains(q);

                boolean barcodeMatches = p.getBarcode() != null
                        && p.getBarcode().toLowerCase().contains(q);

                boolean categoryMatches = p.getCategoryName() != null
                        && p.getCategoryName().toLowerCase().contains(q);

                if (nameMatches || barcodeMatches || categoryMatches) {
                    displayedProductList.add(p);
                }
            }

            if (displayedProductList.isEmpty()) {
                recyclerView.setVisibility(View.GONE);
                emptyStateHelper.show(
                        "No Products Found",
                        "No product matches \"" + rawQuery + "\".\nTap below to add it as a new product.",
                        "Add New Product",
                        v -> {
                            Intent intent = new Intent(requireContext(), AddEditProductActivity.class);
                            intent.putExtra(Constants.EXTRA_BARCODE, rawQuery.trim());
                            startActivity(intent);
                        }
                );
            } else {
                recyclerView.setVisibility(View.VISIBLE);
                emptyStateHelper.hide();
            }
        }

        adapter.notifyDataSetChanged();
        updateCountBadge();
    }

    private void updateCountBadge() {
        if (tvProductCount == null) return;
        String currentQuery = etSearch != null ? etSearch.getText().toString().trim() : "";
        if (currentQuery.isEmpty()) {
            int count = allProductList.size();
            tvProductCount.setText(count + (count == 1 ? " product" : " products"));
        } else {
            int count = displayedProductList.size();
            tvProductCount.setText(count + (count == 1 ? " result" : " results"));
        }
    }

    private void showKeyboard() {
        if (getContext() == null || etSearch == null) return;
        InputMethodManager imm = (InputMethodManager) requireContext().getSystemService(Context.INPUT_METHOD_SERVICE);
        if (imm != null) {
            imm.showSoftInput(etSearch, InputMethodManager.SHOW_IMPLICIT);
        }
    }

    private void hideKeyboard() {
        if (getContext() == null || etSearch == null) return;
        InputMethodManager imm = (InputMethodManager) requireContext().getSystemService(Context.INPUT_METHOD_SERVICE);
        if (imm != null) {
            imm.hideSoftInputFromWindow(etSearch.getWindowToken(), 0);
        }
    }

    private void loadProducts() {
        swipeRefresh.setRefreshing(true);
        emptyStateHelper.hide();

        ApiClient.getApiService().getAllProducts().enqueue(new Callback<ApiResponse<List<ProductResponse>>>() {
            @Override
            public void onResponse(Call<ApiResponse<List<ProductResponse>>> call,
                                   Response<ApiResponse<List<ProductResponse>>> response) {
                if (!isAdded()) return;
                swipeRefresh.setRefreshing(false);
                if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                    allProductList.clear();
                    allProductList.addAll(response.body().getData());

                    String query = etSearch != null ? etSearch.getText().toString() : "";
                    filterProducts(query);
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<List<ProductResponse>>> call, Throwable t) {
                if (!isAdded()) return;
                swipeRefresh.setRefreshing(false);
                if (allProductList.isEmpty()) {
                    recyclerView.setVisibility(View.GONE);
                    emptyStateHelper.show(
                            "Connection Error",
                            "Could not load products.\nPlease check your connection.",
                            "Try Again",
                            v -> loadProducts()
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
        loadProducts();
    }
}