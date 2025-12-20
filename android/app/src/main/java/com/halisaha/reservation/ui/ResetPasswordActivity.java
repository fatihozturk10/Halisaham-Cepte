package com.halisaha.reservation.ui;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.textfield.TextInputEditText;
import com.halisaha.reservation.R;
import com.halisaha.reservation.model.ResetPasswordRequest;
import com.halisaha.reservation.network.ApiClient;
import com.halisaha.reservation.network.ApiService;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ResetPasswordActivity extends AppCompatActivity {

    private TextInputEditText etCode, etNewPassword;
    private Button btnResetPassword;
    private ApiService apiService;
    private String email;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reset_password);

        etCode = findViewById(R.id.etCode);
        etNewPassword = findViewById(R.id.etNewPassword);
        btnResetPassword = findViewById(R.id.btnResetPassword);
        apiService = ApiClient.getApiService();

        email = getIntent().getStringExtra("EMAIL");

        btnResetPassword.setOnClickListener(v -> resetPassword());
    }

    private void resetPassword() {
        String code = etCode.getText().toString().trim();
        String newPassword = etNewPassword.getText().toString().trim();

        if (code.isEmpty() || newPassword.isEmpty()) {
            Toast.makeText(this, "Lütfen tüm alanları doldurun.", Toast.LENGTH_SHORT).show();
            return;
        }

        ResetPasswordRequest request = new ResetPasswordRequest(email, code, newPassword);
        apiService.resetPassword(request).enqueue(new Callback<ResponseBody>() {
            @Override
            public void onResponse(Call<ResponseBody> call, Response<ResponseBody> response) {
                if (response.isSuccessful()) {
                    Toast.makeText(ResetPasswordActivity.this, "Şifreniz sıfırlandı! ✅", Toast.LENGTH_SHORT).show();

                    // Navigate to Login
                    Intent intent = new Intent(ResetPasswordActivity.this, LoginActivity.class);
                    // Clear back stack so user can't go back
                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                    finish();
                } else {
                    Toast.makeText(ResetPasswordActivity.this, "Hata: Kod geçersiz.", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<ResponseBody> call, Throwable t) {
                Toast.makeText(ResetPasswordActivity.this, "Bağlantı hatası.", Toast.LENGTH_SHORT).show();
            }
        });
    }
}
