package com.halisaha.reservation.ui;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.textfield.TextInputEditText;
import com.halisaha.reservation.R;
import com.halisaha.reservation.model.ForgotPasswordRequest;
import com.halisaha.reservation.network.ApiClient;
import com.halisaha.reservation.network.ApiService;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ForgotPasswordActivity extends AppCompatActivity {

    private TextInputEditText etEmail;
    private Button btnSendCode;
    private TextView tvBackToLogin;
    private ApiService apiService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_forgot_password);

        etEmail = findViewById(R.id.etEmail);
        btnSendCode = findViewById(R.id.btnSendCode);
        tvBackToLogin = findViewById(R.id.tvBackToLogin);
        apiService = ApiClient.getApiService();

        btnSendCode.setOnClickListener(v -> sendCode());
        tvBackToLogin.setOnClickListener(v -> finish());
    }

    private void sendCode() {
        String email = etEmail.getText().toString().trim();
        if (email.isEmpty()) {
            etEmail.setError("Lütfen e-posta adresinizi girin");
            return;
        }

        ForgotPasswordRequest request = new ForgotPasswordRequest(email);
        apiService.forgotPassword(request).enqueue(new Callback<ResponseBody>() {
            @Override
            public void onResponse(Call<ResponseBody> call, Response<ResponseBody> response) {
                if (response.isSuccessful()) {
                    Toast.makeText(ForgotPasswordActivity.this, "Kod gönderildi! (Simülasyon: 1234)", Toast.LENGTH_LONG)
                            .show();

                    // Navigate to Reset Password Screen
                    Intent intent = new Intent(ForgotPasswordActivity.this, ResetPasswordActivity.class);
                    intent.putExtra("EMAIL", email);
                    startActivity(intent);
                    finish(); // Close this activity
                } else {
                    Toast.makeText(ForgotPasswordActivity.this, "Hata: Email bulunamadı.", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<ResponseBody> call, Throwable t) {
                Toast.makeText(ForgotPasswordActivity.this, "Bağlantı hatası.", Toast.LENGTH_SHORT).show();
            }
        });
    }
}
