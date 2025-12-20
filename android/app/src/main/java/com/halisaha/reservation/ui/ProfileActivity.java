package com.halisaha.reservation.ui;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.google.android.material.textfield.TextInputEditText;
import com.halisaha.reservation.R;
import com.halisaha.reservation.model.User;
import com.halisaha.reservation.model.UserUpdateRequest;
import com.halisaha.reservation.network.ApiClient;
import com.halisaha.reservation.network.ApiService;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ProfileActivity extends AppCompatActivity {

    private TextInputEditText etUsername, etEmail, etPassword, etPhoneNumber;
    private Button btnUpdateUsername, btnUpdateEmail, btnUpdatePhone, btnUpdatePassword;
    private ApiService apiService;
    private Long userId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        // Toolbar setup
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());

        etUsername = findViewById(R.id.etUsername);
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        etPhoneNumber = findViewById(R.id.etPhoneNumber);

        btnUpdateUsername = findViewById(R.id.btnUpdateUsername);
        btnUpdateEmail = findViewById(R.id.btnUpdateEmail);
        btnUpdatePhone = findViewById(R.id.btnUpdatePhone);
        btnUpdatePassword = findViewById(R.id.btnUpdatePassword);

        apiService = ApiClient.getApiService(this);

        // Get User ID: Priority Intent > SharedPreferences
        userId = getIntent().getLongExtra("USER_ID", -1);
        if (userId == -1) {
            SharedPreferences prefs = getSharedPreferences("AppPrefs", MODE_PRIVATE);
            userId = prefs.getLong("userId", -1);
        }

        if (userId != -1) {
            // DEBUG: Check credentials
            SharedPreferences debugPrefs = getSharedPreferences("AppPrefs", MODE_PRIVATE);
            String dUser = debugPrefs.getString("username", "NULL");
            String dPass = debugPrefs.getString("password", "NULL");
            // Debug Toast removed

            loadUserProfile();
        } else {
            Toast.makeText(this, "Kullanıcı oturumu bulunamadı.", Toast.LENGTH_SHORT).show();
            finish();
        }

        btnUpdateUsername.setOnClickListener(v -> updateUsername());
        btnUpdateEmail.setOnClickListener(v -> updateEmail());
        btnUpdatePhone.setOnClickListener(v -> updatePhone());
        btnUpdatePassword.setOnClickListener(v -> updatePassword());
    }

    private void loadUserProfile() {
        apiService.getUser(userId).enqueue(new Callback<User>() {
            @Override
            public void onResponse(Call<User> call, Response<User> response) {
                if (response.isSuccessful() && response.body() != null) {
                    User user = response.body();
                    etUsername.setText(user.getUsername());
                    etEmail.setText(user.getEmail());
                    if (user.getPhoneNumber() != null) {
                        etPhoneNumber.setText(user.getPhoneNumber());
                    }
                } else {
                    Toast.makeText(ProfileActivity.this, "Profil yüklenemedi. Hata Kodu: " + response.code(),
                            Toast.LENGTH_LONG).show();
                    try {
                        if (response.errorBody() != null) {
                            System.out.println("PROFILE_LOAD_ERROR: " + response.errorBody().string());
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
            }

            @Override
            public void onFailure(Call<User> call, Throwable t) {
                Toast.makeText(ProfileActivity.this, "Bağlantı hatası: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }

        });
    }

    private void updateUsername() {
        String username = etUsername.getText().toString().trim();
        if (username.isEmpty()) {
            etUsername.setError("Kullanıcı adı boş olamaz");
            return;
        }

        UserUpdateRequest request = new UserUpdateRequest(username, null, null, null);
        performUpdate(request, "Kullanıcı Adı");
    }

    private void updateEmail() {
        String email = etEmail.getText().toString().trim();
        if (email.isEmpty()) {
            etEmail.setError("E-posta boş olamaz");
            return;
        }

        UserUpdateRequest request = new UserUpdateRequest(null, email, null, null);
        performUpdate(request, "E-posta");
    }

    private void updatePhone() {
        String phone = etPhoneNumber.getText().toString().trim();
        if (phone.isEmpty()) {
            etPhoneNumber.setError("Telefon boş olamaz");
            return;
        }

        UserUpdateRequest request = new UserUpdateRequest(null, null, null, phone);
        performUpdate(request, "Telefon");
    }

    private void updatePassword() {
        String password = etPassword.getText().toString().trim();
        if (password.isEmpty()) {
            etPassword.setError("Şifre boş olamaz");
            return;
        }

        UserUpdateRequest request = new UserUpdateRequest(null, null, password, null);
        performUpdate(request, "Şifre");
    }

    private void performUpdate(UserUpdateRequest request, String fieldName) {
        apiService.updateUser(userId, request).enqueue(new Callback<User>() {
            @Override
            public void onResponse(Call<User> call, Response<User> response) {
                if (response.isSuccessful()) {
                    Toast.makeText(ProfileActivity.this, fieldName + " güncellendi ✅", Toast.LENGTH_SHORT).show();
                    if (fieldName.equals("Şifre")) {
                        etPassword.setText(""); // Clear password field after update
                        // Update SharedPreferences with new password
                        getSharedPreferences("AppPrefs", MODE_PRIVATE).edit()
                                .putString("password", request.getPassword())
                                .apply();
                    }
                    if (fieldName.equals("Kullanıcı Adı")) {
                        // Update SharedPreferences with new username
                        getSharedPreferences("AppPrefs", MODE_PRIVATE).edit()
                                .putString("username", request.getUsername())
                                .apply();
                    }
                } else {
                    try {
                        String errorBody = response.errorBody() != null ? response.errorBody().string()
                                : "Bilinmeyen hata";
                        // Display the clean error message from backend
                        Toast.makeText(ProfileActivity.this, errorBody, Toast.LENGTH_LONG).show();
                        System.out.println("UPDATE_ERROR: " + errorBody);
                    } catch (Exception e) {
                        e.printStackTrace();
                        Toast.makeText(ProfileActivity.this, "Güncelleme hatası", Toast.LENGTH_SHORT).show();
                    }
                }
            }

            @Override
            public void onFailure(Call<User> call, Throwable t) {
                Toast.makeText(ProfileActivity.this, "Bağlantı Hatası: " + t.getMessage(), Toast.LENGTH_LONG).show();
                t.printStackTrace();
            }
        });
    }
}
