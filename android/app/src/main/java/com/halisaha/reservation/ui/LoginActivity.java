package com.halisaha.reservation.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.halisaha.reservation.R;
import com.halisaha.reservation.model.AuthResponse;
import com.halisaha.reservation.model.LoginRequest;
import com.halisaha.reservation.network.ApiClient;
import com.halisaha.reservation.network.ApiService;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

import com.google.android.material.textfield.TextInputEditText;
import android.widget.TextView;
import android.content.SharedPreferences;

public class LoginActivity extends AppCompatActivity {

    private TextInputEditText etUsername, etPassword;
    private Button btnLogin;
    private TextView tvRegister, tvForgotPassword;
    private ApiService apiService;
    private SharedPreferences sharedPreferences;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Check auto-login first
        sharedPreferences = getSharedPreferences("AppPrefs", MODE_PRIVATE);
        long savedUserId = sharedPreferences.getLong("userId", -1);
        String savedRole = sharedPreferences.getString("role", "");
        String savedPassword = sharedPreferences.getString("password", null);

        if (savedUserId != -1 && savedPassword != null) {
            Intent intent;
            if ("MANAGER".equals(savedRole)) {
                intent = new Intent(LoginActivity.this, ManagerHomeActivity.class);
            } else {
                intent = new Intent(LoginActivity.this, DashboardActivity.class);
            }
            intent.putExtra("USER_ID", savedUserId);
            startActivity(intent);
            finish();
            return;
        }

        setContentView(R.layout.activity_login);

        // Views
        etUsername = findViewById(R.id.etUsername);
        etPassword = findViewById(R.id.etPassword);
        btnLogin = findViewById(R.id.btnLogin);
        tvRegister = findViewById(R.id.tvRegister);
        tvForgotPassword = findViewById(R.id.tvForgotPassword);

        // API Client
        apiService = ApiClient.getApiService();

        // Listeners
        btnLogin.setOnClickListener(v -> login());

        tvRegister.setOnClickListener(v -> {
            startActivity(new Intent(LoginActivity.this, RegisterActivity.class));
        });

        tvForgotPassword.setOnClickListener(v -> {
            startActivity(new Intent(LoginActivity.this, ForgotPasswordActivity.class));
        });
    }

    private void login() {
        String username = etUsername.getText().toString();
        String password = etPassword.getText().toString();

        ApiService apiService = ApiClient.getApiService();
        Call<AuthResponse> call = apiService.login(new LoginRequest(username, password));

        call.enqueue(new Callback<AuthResponse>() {
            @Override
            public void onResponse(Call<AuthResponse> call, Response<AuthResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    Long userId = response.body().getId();
                    String role = response.body().getRole();

                    // Save session with Credentials for Basic Auth
                    getSharedPreferences("AppPrefs", MODE_PRIVATE).edit()
                            .putLong("userId", userId)
                            .putString("role", role)
                            .putString("username", username) // BASIC AUTH
                            .putString("password", password) // BASIC AUTH
                            .apply();

                    Toast.makeText(LoginActivity.this, "Giriş Başarılı (" + role + ")", Toast.LENGTH_SHORT).show();

                    Intent intent;
                    if ("MANAGER".equals(role)) {
                        intent = new Intent(LoginActivity.this, ManagerHomeActivity.class);
                    } else {
                        intent = new Intent(LoginActivity.this, DashboardActivity.class);
                    }

                    intent.putExtra("USER_ID", userId);
                    startActivity(intent);
                    finish();
                } else {
                    Toast.makeText(LoginActivity.this, "Giriş Başarısız", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<AuthResponse> call, Throwable t) {
                Toast.makeText(LoginActivity.this, "Hata: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}
