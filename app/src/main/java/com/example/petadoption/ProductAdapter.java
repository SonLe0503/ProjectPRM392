package com.example.petadoption;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.petadoption.Product;

import java.util.ArrayList;
import java.util.List;

public class ProductAdapter extends RecyclerView.Adapter<ProductViewHolder> {
    private static final String TAG = "ProductAdapter"; // ← THÊM
    private List<Product> data;
    private OnProductClickListener listener;

    public interface OnProductClickListener {
        void onProductClick(Product product);
    }

    public ProductAdapter(List<Product> data) {
        this.data = data != null ? data : new ArrayList<>();
    }

    public ProductAdapter(List<Product> data, OnProductClickListener listener) {
        this.data = new ArrayList<>(); // ← Tạo list MỚI
        if (data != null) {
            this.data.addAll(data); // ← Copy items vào list mới
        }
        this.listener = listener;
        Log.i(TAG, "ProductAdapter created with " + this.data.size() + " items");
    }
    @NonNull
    @Override
    public ProductViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        Log.i(TAG, "onCreateViewHolder called"); // ← THÊM
        LayoutInflater inflater = LayoutInflater.from(parent.getContext());
        View v = inflater.inflate(R.layout.product_item, parent, false);
        return new ProductViewHolder(v, listener);
    }

    @Override
    public void onBindViewHolder(@NonNull ProductViewHolder holder, int position) {
        Product product = data.get(position);
        Log.i(TAG, "onBindViewHolder position " + position + ": " + product.getName()); // ← THÊM
        holder.setProduct(product);
    }

    @Override
    public int getItemCount() {
        Log.i(TAG, "getItemCount: " + data.size()); // ← THÊM
        return data.size();
    }

    public void updateData(List<Product> newData) {
        Log.i(TAG, "updateData called with " + (newData != null ? newData.size() : 0) + " items"); // ← THÊM
        this.data.clear();
        if (newData != null) {
            this.data.addAll(newData);
        }
        notifyDataSetChanged();
    }
}