package com.example.petadoption;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.petadoption.dal.ApiClient;
import com.example.petadoption.dal.ApiService;
import com.example.petadoption.Product;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MainActivity extends AppCompatActivity implements ProductAdapter.OnProductClickListener {
    private static final String TAG = "MainActivity";

    private RecyclerView productView;
    private Spinner spCategory, spMaterial;
    private EditText etSearch;
    private Button btnSearch, btnLogout;
    private ApiService api;

    private List<Product> allProducts = new ArrayList<>();
    private ProductAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        initViews();
        setupSpinners();
        setupRecyclerView();
        bindingAction();
        loadProductsFromAPI();
    }

    private void initViews() {
        productView = findViewById(R.id.productView);
        spCategory = findViewById(R.id.spCategory);
        spMaterial = findViewById(R.id.spMaterial);
        etSearch = findViewById(R.id.etSearch);
        btnSearch = findViewById(R.id.btnSearch);
        btnLogout = findViewById(R.id.btnLogout);

        api = ApiClient.getClient().create(ApiService.class);
    }

    private void bindingAction() {
        btnSearch.setOnClickListener(this::searchView);
        btnLogout.setOnClickListener(this::onLogout);
    }

    private void setupSpinners() {
        // Category Spinner - sẽ cập nhật sau khi load data
        ArrayAdapter<String> categoryAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                new String[]{"All"}
        );
        categoryAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spCategory.setAdapter(categoryAdapter);

        // Material Spinner - sẽ cập nhật sau khi load data
        ArrayAdapter<String> materialAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                new String[]{"All"}
        );
        materialAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spMaterial.setAdapter(materialAdapter);
    }

    private void updateSpinnersFromData() {
        Set<String> categories = new HashSet<>();
        Set<String> materials = new HashSet<>();

        categories.add("All");
        materials.add("All");

        for (Product product : allProducts) {
            if (product.getCategoryName() != null && !product.getCategoryName().isEmpty()) {
                categories.add(product.getCategoryName());
            }
            if (product.getMaterial() != null && !product.getMaterial().isEmpty()) {
                materials.add(product.getMaterial());
            }
        }

        // Update Category Spinner
        ArrayAdapter<String> categoryAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                new ArrayList<>(categories)
        );
        categoryAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spCategory.setAdapter(categoryAdapter);

        // Update Material Spinner
        ArrayAdapter<String> materialAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                new ArrayList<>(materials)
        );
        materialAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spMaterial.setAdapter(materialAdapter);
    }

    private void setupRecyclerView() {
        adapter = new ProductAdapter(allProducts, this);
        productView.setAdapter(adapter);
        productView.setLayoutManager(new LinearLayoutManager(this));
    }

    private void searchView(View view) {
        String searchName = etSearch.getText().toString().trim().toLowerCase();
        String searchCategory = spCategory.getSelectedItem().toString().toLowerCase();
        String searchMaterial = spMaterial.getSelectedItem().toString().toLowerCase();

        List<Product> filteredList = new ArrayList<>();

        for (Product product : allProducts) {
            boolean match = true;

            // Tìm theo tên
            if (!searchName.isEmpty() && !product.getName().toLowerCase().contains(searchName)) {
                match = false;
            }

            // Lọc theo danh mục
            if (!searchCategory.equals("all") &&
                    (product.getCategoryName() == null || !product.getCategoryName().toLowerCase().equals(searchCategory))) {
                match = false;
            }

            // Lọc theo chất liệu
            if (!searchMaterial.equals("all") &&
                    (product.getMaterial() == null || !product.getMaterial().toLowerCase().equals(searchMaterial))) {
                match = false;
            }

            if (match) {
                filteredList.add(product);
            }
        }

        adapter.updateData(filteredList);
        Log.i(TAG, "Filtered: " + filteredList.size() + " products");

        if (filteredList.isEmpty()) {
            Toast.makeText(this, "Không tìm thấy sản phẩm phù hợp", Toast.LENGTH_SHORT).show();
        }
    }

    private void onLogout(View view) {
        Intent intent = new Intent(this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    private void loadProductsFromAPI() {
        api.getAllProducts().enqueue(new Callback<List<Product>>() {
            @Override
            public void onResponse(Call<List<Product>> call, Response<List<Product>> response) {
                Log.i(TAG, "Response code: " + response.code()); // ← Thêm
                Log.i(TAG, "Response successful: " + response.isSuccessful()); // ← Thêm
                Log.i(TAG, "Response body null: " + (response.body() == null)); // ← Thêm
                if (response.isSuccessful() && response.body() != null) {
                    allProducts.clear();
                    allProducts.addAll(response.body());
                    Log.i(TAG, "response " + allProducts.size() + " products from API");

                    adapter.updateData(allProducts);
                    updateSpinnersFromData();
                    Log.i(TAG, "Loaded " + allProducts.size() + " products from API");
                    Toast.makeText(MainActivity.this, "Tải " + allProducts.size() + " sản phẩm thành công!", Toast.LENGTH_SHORT).show();
                } else {
                    Log.e(TAG, "API Response Error: " + response.code());
                    Toast.makeText(MainActivity.this, "Lỗi tải dữ liệu: " + response.code(), Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<List<Product>> call, Throwable t) {
                Log.e(TAG, "API Call Failed", t);
                Toast.makeText(MainActivity.this, "Lỗi kết nối: " + t.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    @Override
    public void onProductClick(Product product) {
        Intent intent = new Intent(this, ProductDetailActivity.class);
        intent.putExtra("productId", product.getProductId());
        startActivity(intent);
    }
}