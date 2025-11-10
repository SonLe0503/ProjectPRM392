package com.example.petadoption.dal;

import com.example.petadoption.dto.ApiResponse;
import com.example.petadoption.dto.LoginRequest;
import com.example.petadoption.dto.LoginResponse;
import com.example.petadoption.dto.RegisterRequest;
import com.example.petadoption.Product;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.Path;

public interface ApiService {
    // Authentication
    @POST("/api/Auth/Login")
    Call<LoginResponse> login(@Body LoginRequest request);
    
    @POST("/api/Auth/Register")
    Call<ApiResponse> register(@Body RegisterRequest request);

    @GET("api/Product/GetAllProducts")
    Call<List<Product>> getAllProducts();

    @GET("api/Product/GetProductById/{id}")
    Call<Product> getProductById(@Path("id") int productId);
}
