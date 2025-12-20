package com.halisaha.reservation.ui;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.halisaha.reservation.R;
import com.halisaha.reservation.model.Facility;
import com.halisaha.reservation.model.User;
import com.halisaha.reservation.network.ApiClient;
import com.halisaha.reservation.network.ApiService;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AddFacilityActivity extends AppCompatActivity {

    private android.widget.EditText etName, etAddress, etPrice, etFeatures;
    private android.widget.Button btnSave;
    private Long userId;
    private Long facilityId = -1L; // -1 means New Mode, otherwise Edit Mode

    private android.widget.ImageView ivFacilityImage;
    private Button btnSelectImage;
    private android.net.Uri selectedImageUri;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_facility);

        userId = getIntent().getLongExtra("USER_ID", -1);
        facilityId = getIntent().getLongExtra("FACILITY_ID", -1L);

        etName = findViewById(R.id.etName);
        etAddress = findViewById(R.id.etAddress);
        etPrice = findViewById(R.id.etPrice);
        etFeatures = findViewById(R.id.etFeatures);
        btnSave = findViewById(R.id.btnSave);
        ivFacilityImage = findViewById(R.id.ivFacilityImage);
        btnSelectImage = findViewById(R.id.btnSelectImage);
        android.widget.TextView tvTitle = findViewById(R.id.tvTitle);

        if (facilityId != -1L) {
            tvTitle.setText("Saha Düzenle");
            btnSave.setText("GÜNCELLE");
            loadFacilityDetails(facilityId);
        }

        btnSelectImage.setOnClickListener(v -> selectImage());
        btnSave.setOnClickListener(v -> saveFacility());
    }

    private void loadFacilityDetails(Long id) {
        ApiClient.getApiService(this).getFacility(id).enqueue(new Callback<Facility>() {
            @Override
            public void onResponse(Call<Facility> call, Response<Facility> response) {
                if (response.isSuccessful() && response.body() != null) {
                    Facility f = response.body();
                    etName.setText(f.getName());
                    etAddress.setText(f.getAddress());
                    etPrice.setText(String.valueOf(f.getPricePerHour()));
                    etFeatures.setText(f.getFeatures());

                    String imageUrl = ApiClient.getImageUrl(f.getImageUrl());
                    if (imageUrl != null) {
                        // Toast.makeText(AddFacilityActivity.this, "Loading: " + imageUrl,
                        // Toast.LENGTH_LONG).show();
                        com.bumptech.glide.Glide.with(AddFacilityActivity.this)
                                .load(imageUrl)
                                .centerCrop()
                                .placeholder(android.R.drawable.ic_menu_gallery)
                                .listener(
                                        new com.bumptech.glide.request.RequestListener<android.graphics.drawable.Drawable>() {
                                            @Override
                                            public boolean onLoadFailed(
                                                    @androidx.annotation.Nullable com.bumptech.glide.load.engine.GlideException e,
                                                    Object model,
                                                    com.bumptech.glide.request.target.Target<android.graphics.drawable.Drawable> target,
                                                    boolean isFirstResource) {
                                                android.widget.Toast.makeText(AddFacilityActivity.this,
                                                        "Resim yükleme hatası: "
                                                                + (e != null ? e.getMessage() : "Bilinmiyor"),
                                                        android.widget.Toast.LENGTH_LONG).show();
                                                return false;
                                            }

                                            @Override
                                            public boolean onResourceReady(android.graphics.drawable.Drawable resource,
                                                    Object model,
                                                    com.bumptech.glide.request.target.Target<android.graphics.drawable.Drawable> target,
                                                    com.bumptech.glide.load.DataSource dataSource,
                                                    boolean isFirstResource) {
                                                return false;
                                            }
                                        })
                                .into(ivFacilityImage);
                    }
                } else {
                    Toast.makeText(AddFacilityActivity.this, "Saha bilgileri yüklenemedi", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<Facility> call, Throwable t) {
                Toast.makeText(AddFacilityActivity.this, "Bağlantı hatası", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void selectImage() {
        android.content.Intent intent = new android.content.Intent();
        intent.setType("image/*");
        intent.setAction(android.content.Intent.ACTION_GET_CONTENT);
        startActivityForResult(android.content.Intent.createChooser(intent, "Resim Seç"), 100);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, android.content.Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == 100 && resultCode == RESULT_OK && data != null && data.getData() != null) {
            selectedImageUri = data.getData();
            ivFacilityImage.setImageURI(selectedImageUri);
        }
    }

    private void saveFacility() {
        String name = etName.getText().toString();
        String address = etAddress.getText().toString();
        String priceStr = etPrice.getText().toString();
        String features = etFeatures.getText().toString();

        if (name.isEmpty() || address.isEmpty() || priceStr.isEmpty()) {
            Toast.makeText(this, "Lütfen alanları doldurun", Toast.LENGTH_SHORT).show();
            return;
        }

        Facility facility = new Facility();
        facility.setName(name);
        facility.setAddress(address);
        facility.setPricePerHour(Double.parseDouble(priceStr));
        facility.setFeatures(features);

        User owner = new User();
        owner.setId(userId);
        facility.setOwner(owner);

        ApiService apiService = ApiClient.getApiService(this);
        Call<Facility> call;

        if (facilityId != -1L) {
            // Update Mode
            call = apiService.updateFacility(facilityId, facility);
        } else {
            // Create Mode
            call = apiService.createFacility(facility);
        }

        call.enqueue(new Callback<Facility>() {
            @Override
            public void onResponse(Call<Facility> call, Response<Facility> response) {
                if (response.isSuccessful()) {
                    Long savedFacilityId = response.body().getId(); // Get ID from response
                    if (selectedImageUri != null) {
                        uploadImage(savedFacilityId);
                    } else {
                        finishSuccess();
                    }
                } else {
                    Toast.makeText(AddFacilityActivity.this, "Hata oluştu", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<Facility> call, Throwable t) {
                Toast.makeText(AddFacilityActivity.this, "Bağlantı hatası", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void uploadImage(Long facilityId) {
        try {
            java.io.File file = getFileFromUri(selectedImageUri);
            okhttp3.RequestBody requestFile = okhttp3.RequestBody.create(okhttp3.MediaType.parse("image/*"), file);
            okhttp3.MultipartBody.Part body = okhttp3.MultipartBody.Part.createFormData("file", file.getName(),
                    requestFile);

            ApiClient.getApiService(this).uploadImage(facilityId, body).enqueue(new Callback<okhttp3.ResponseBody>() {
                @Override
                public void onResponse(Call<okhttp3.ResponseBody> call, Response<okhttp3.ResponseBody> response) {
                    if (response.isSuccessful()) {
                        finishSuccess();
                    } else {
                        try {
                            String errorBody = response.errorBody() != null ? response.errorBody().string()
                                    : "Bilinmeyen Hata";
                            Toast.makeText(AddFacilityActivity.this, "Resim yüklenemedi: " + errorBody,
                                    Toast.LENGTH_LONG).show();
                        } catch (java.io.IOException e) {
                            e.printStackTrace();
                        }
                        finishSuccess();
                    }
                }

                @Override
                public void onFailure(Call<okhttp3.ResponseBody> call, Throwable t) {
                    Toast.makeText(AddFacilityActivity.this, "Resim yükleme hatası (Ağ/Format): " + t.getMessage(),
                            Toast.LENGTH_LONG).show();
                    finishSuccess();
                }
            });
        } catch (Exception e) {
            Toast.makeText(this, "Dosya okuma hatası: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            finishSuccess();
        }
    }

    private void finishSuccess() {
        String msg = (facilityId != -1L) ? "Saha Güncellendi!" : "Saha Eklendi!";
        Toast.makeText(AddFacilityActivity.this, msg, Toast.LENGTH_SHORT).show();
        finish();
    }

    private java.io.File getFileFromUri(android.net.Uri uri) throws java.io.IOException {
        java.io.InputStream inputStream = getContentResolver().openInputStream(uri);
        java.io.File tempFile = java.io.File.createTempFile("upload", ".jpg", getCacheDir());
        java.io.FileOutputStream outputStream = new java.io.FileOutputStream(tempFile);

        byte[] buffer = new byte[1024];
        int length;
        while ((length = inputStream.read(buffer)) > 0) {
            outputStream.write(buffer, 0, length);
        }

        outputStream.close();
        inputStream.close();
        return tempFile;
    }
}
