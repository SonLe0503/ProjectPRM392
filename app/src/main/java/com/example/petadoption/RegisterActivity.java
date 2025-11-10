package com.example.petadoption;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import com.google.gson.Gson;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.petadoption.dal.ApiClient;
import com.example.petadoption.dal.ApiService;
import com.example.petadoption.dto.ApiResponse;
import com.example.petadoption.dto.LoginRequest;
import com.example.petadoption.dto.LoginResponse;
import com.example.petadoption.dto.RegisterRequest;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class RegisterActivity extends AppCompatActivity {
    private EditText edtName, edtEmail, edtPhone, edtAddress, edtPassword, edtConfirmPassword;
    private Button btnRegister;
    private TextView tvLogin;
    ApiService api = ApiClient.getClient().create(ApiService.class);

    private void BindingView() {
        edtEmail = findViewById(R.id.edtEmail);
        edtPhone = findViewById(R.id.edtPhone);
        edtPassword = findViewById(R.id.edtPassword);
        edtConfirmPassword = findViewById(R.id.edtConfirmPassword);
        btnRegister = findViewById(R.id.btnRegister);
        tvLogin = findViewById(R.id.tvLogin);
    }

    private void BindingAction() {
        btnRegister.setOnClickListener(this::onRegister);
        tvLogin.setOnClickListener(v -> {
            startActivity(new Intent(RegisterActivity.this, LoginActivity.class));
            // Nếu muốn đóng RegisterActivity luôn:
            // finish();
        });
    }

    private void onRegister(View view) {
        String email = edtEmail.getText().toString();
        String phone = edtPhone.getText().toString();
        String pass = edtPassword.getText().toString();
        String confirm = edtConfirmPassword.getText().toString();
        if (!pass.equals(confirm)) {
            Toast.makeText(this, "Pass not Match", Toast.LENGTH_SHORT).show();
        } else {
            RegisterRequest req = new RegisterRequest(email, pass, phone);
            api.register(req).enqueue(new Callback<ApiResponse>() {

                @Override
                public void onResponse(Call<ApiResponse> call, Response<ApiResponse> response) {
                    Log.i("responseCode", String.valueOf(response.code()));
                    try {
                        Log.i("responseRaw", new Gson().toJson(response.body()));
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                    if (response.isSuccessful() && response.body() != null) {
                        ApiResponse body = response.body();
                        Log.i("responseB", response.toString() + "|");
                        Toast.makeText(RegisterActivity.this, body.getMessage(), Toast.LENGTH_SHORT).show();
                        startActivity(new Intent(RegisterActivity.this, LoginActivity.class));
                    } else {
                        Toast.makeText(RegisterActivity.this, "Register failed!", Toast.LENGTH_SHORT).show();
                    }
                }

                @Override
                public void onFailure(Call<ApiResponse> call, Throwable t) {
                    Log.e("RegisterError", "Error: " + t.getMessage(), t);
                    Toast.makeText(RegisterActivity.this, "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                }
            });
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.register);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        BindingView();
        BindingAction();
    }
}