package com.example.petadoption;

import android.content.Context;
import android.graphics.Paint;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.engine.DiskCacheStrategy;
import com.example.petadoption.Product;

public class ProductViewHolder extends RecyclerView.ViewHolder {

    private ImageView imgProduct;
    private TextView tvName, tvPrice, tvOriginalPrice, tvDiscount, tvMaterial, tvCategory, tvStock, tvStatus;
    private Button btnAddToCart;
    private Context context;
    private ProductAdapter.OnProductClickListener listener;

    private void bindingView(View v) {
        imgProduct = v.findViewById(R.id.imgProduct);
        tvName = v.findViewById(R.id.tvName);
        tvPrice = v.findViewById(R.id.tvPrice);
        tvOriginalPrice = v.findViewById(R.id.tvOriginalPrice);
        tvDiscount = v.findViewById(R.id.tvDiscount);
        tvMaterial = v.findViewById(R.id.tvMaterial);
        tvCategory = v.findViewById(R.id.tvCategory);
        tvStock = v.findViewById(R.id.tvStock);
        tvStatus = v.findViewById(R.id.tvStatus);
        btnAddToCart = v.findViewById(R.id.btnAddToCart);
        context = v.getContext();
    }

    private void loadImage(String imageUrl, ImageView imageView) {
        if (imageUrl == null || imageUrl.isEmpty()) {
            imageView.setImageResource(R.drawable.ic_launcher_background);
            return;
        }

        String fullUrl = imageUrl;
        // Nếu link bắt đầu bằng "/" thì là ảnh local trên server → nối baseUrl
        if (imageUrl.startsWith("/")) {
            String baseUrl = "http://10.0.2.2:5002"; // hoặc 10.0.2.2:5000 nếu chạy emulator
            fullUrl = baseUrl + imageUrl;
            Log.d("img", "loadImage: " + fullUrl);
        }

        Glide.with(imageView.getContext())
                .load(fullUrl)
                .placeholder(R.drawable.ic_launcher_background)
                .error(R.drawable.ic_launcher_foreground)
                .diskCacheStrategy(DiskCacheStrategy.ALL)
                .into(imageView);
    }


    public ProductViewHolder(@NonNull View itemView, ProductAdapter.OnProductClickListener listener) {
        super(itemView);
        this.listener = listener;
        bindingView(itemView);
    }

    public void setProduct(Product product) {
        tvName.setText(product.getName());
        tvMaterial.setText("Chất liệu: " + product.getMaterial());
        tvCategory.setText("Danh mục: " + product.getCategoryName());
        tvStock.setText("Kho: " + product.getStockQuantity());
        tvStatus.setText(product.getStatus());

        // Hiển thị giá
        if (product.getDiscount() != null && product.getDiscount() > 0) {
            tvPrice.setText(product.getFormattedFinalPrice());
            tvOriginalPrice.setText(product.getFormattedPrice());
            tvOriginalPrice.setPaintFlags(tvOriginalPrice.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
            tvOriginalPrice.setVisibility(View.VISIBLE);
            tvDiscount.setText("-" + product.getDiscount().intValue() + "%");
            tvDiscount.setVisibility(View.VISIBLE);
        } else {
            tvPrice.setText(product.getFormattedPrice());
            tvOriginalPrice.setVisibility(View.GONE);
            tvDiscount.setVisibility(View.GONE);
        }

        // Load ảnh
        loadImage(product.getImageUrl(), imgProduct);


        // Ẩn/hiện nút
        if (!product.isActive() || !product.isInStock()) {
            btnAddToCart.setEnabled(false);
            btnAddToCart.setText("Hết hàng");
        } else {
            btnAddToCart.setEnabled(true);
            btnAddToCart.setText("Xem chi tiết");
        }

        // Click vào toàn bộ item → chuyển sang detail
        itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onProductClick(product);
            }
        });

        // Click vào button cũng chuyển sang detail
        btnAddToCart.setOnClickListener(v -> {
            if (listener != null) {
                listener.onProductClick(product);
            }
        });
    }
}