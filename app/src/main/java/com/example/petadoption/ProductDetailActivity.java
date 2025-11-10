package com.example.petadoption;

import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Button;
import android.widget.Toast;
import android.util.Log;

import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.example.petadoption.dal.ApiClient;
import com.example.petadoption.dal.ApiService;
import com.example.petadoption.Product;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ProductDetailActivity extends AppCompatActivity {
    private static final String TAG = "ProductDetailActivity";

    private ImageView imgProduct;
    private TextView tvName, tvPrice, tvOriginalPrice, tvDiscount, tvDescription, tvMaterial, tvCategory, tvStock;
    private Button btnAddToCart;

    private int productId;
    private ApiService api;
    private Product currentProduct;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_product_detail);

        api = ApiClient.getClient().create(ApiService.class);
        initViews();
        loadProductDetail();
    }

    private void initViews() {
        // Image & Back button
        imgProduct = findViewById(R.id.imgProductDetail);

        // Product info
        tvName = findViewById(R.id.tvNameDetail);
        tvPrice = findViewById(R.id.tvPriceDetail);
        tvCategory = findViewById(R.id.tvCategoryDetail);
        tvMaterial = findViewById(R.id.tvMaterialDetail);
        tvStock = findViewById(R.id.tvStockDetail);
        tvDescription = findViewById(R.id.tvDescription);

        // Add to cart button
        btnAddToCart = findViewById(R.id.btnAddToCartDetail);

        productId = getIntent().getIntExtra("productId", -1);

        btnAddToCart.setOnClickListener(v -> addToCart());
    }

    private void loadProductDetail() {
        if (productId == -1) {
            Toast.makeText(this, "Lỗi: Không tìm thấy sản phẩm", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        api.getProductById(productId).enqueue(new Callback<Product>() {
            @Override
            public void onResponse(Call<Product> call, Response<Product> response) {
                if (response.isSuccessful() && response.body() != null) {
                    currentProduct = response.body();
                    displayProductDetail(currentProduct);
                } else {
                    Log.e(TAG, "API Error: " + response.code());
                    Toast.makeText(ProductDetailActivity.this, "Lỗi tải sản phẩm", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<Product> call, Throwable t) {
                Log.e(TAG, "API Failed", t);
                Toast.makeText(ProductDetailActivity.this, "Lỗi kết nối: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void displayProductDetail(Product product) {
        // Tên sản phẩm
        tvName.setText(product.getName());

        // Giá
        if (product.getDiscount() != null && product.getDiscount() > 0) {
            tvPrice.setText(product.getFormattedFinalPrice());
//            tvOriginalPrice.setText(product.getFormattedPrice());
//            tvOriginalPrice.setVisibility(View.VISIBLE);
//            tvDiscount.setText("-" + product.getDiscount().intValue() + "%");
//            tvDiscount.setVisibility(View.VISIBLE);
        } else {
            tvPrice.setText(product.getFormattedPrice());
//            tvOriginalPrice.setVisibility(View.GONE);
//            tvDiscount.setVisibility(View.GONE);
        }

        // Thông tin chi tiết
        tvDescription.setText(product.getDescription());
        tvCategory.setText("Danh mục: " + product.getCategoryName());
        tvMaterial.setText("Chất liệu: " + product.getMaterial());
        tvStock.setText("Còn hàng: " + product.getStockQuantity());

        // Load ảnh chính
        if (product.getImageUrl() != null && !product.getImageUrl().isEmpty()) {
            Glide.with(this)
                    .load(product.getImageUrl())
                    .placeholder(R.drawable.ic_launcher_background)
                    .error(R.drawable.ic_launcher_foreground)
                    .into(imgProduct);
        }
        // Button
        if (!product.isActive() || !product.isInStock()) {
            btnAddToCart.setEnabled(false);
            btnAddToCart.setText("Hết hàng");
        }
    }

    private void addToCart() {
        if (currentProduct != null) {
            Toast.makeText(this, "Đã thêm " + currentProduct.getName() + " vào giỏ hàng!", Toast.LENGTH_SHORT).show();
            // TODO: Implement add to cart logic
        }
    }
}