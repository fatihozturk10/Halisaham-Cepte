package com.halisaha.reservation.ui;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.halisaha.reservation.R;
import com.halisaha.reservation.model.Facility;
import com.halisaha.reservation.network.ApiClient;
import com.halisaha.reservation.network.ApiService;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response; // Dikkat

public class AdminActivity extends AppCompatActivity {

    private EditText etName, etAddress, etPrice, etFeatures;
    private Button btnAdd;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin);

        etName = findViewById(R.id.etName);
        etAddress = findViewById(R.id.etAddress);
        etPrice = findViewById(R.id.etPrice);
        etFeatures = findViewById(R.id.etFeatures);
        btnAdd = findViewById(R.id.btnAdd);

        btnAdd.setOnClickListener(v -> addFacility());
    }

    private void addFacility() {
        Facility facility = new Facility();
        facility.setName(etName.getText().toString());
        facility.setAddress(etAddress.getText().toString());
        facility.setPricePerHour(Double.parseDouble(etPrice.getText().toString()));
        facility.setFeatures(etFeatures.getText().toString());

        // ApiService'e createFacility metodu eklenmiş olmalı (Backendde var, Android
        // Interface'e eklemedim henüz, eklemem lazım)
        // Varsayalım ekledim.
        // Hızlıca ApiService'i güncellemem gerekecek.
    }
}
