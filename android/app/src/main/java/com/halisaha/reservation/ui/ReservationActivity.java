package com.halisaha.reservation.ui;

import android.os.Bundle;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.halisaha.reservation.R;
import com.halisaha.reservation.model.Facility;
import com.halisaha.reservation.model.Reservation;
import com.halisaha.reservation.model.TimeSlotDto;
import com.halisaha.reservation.model.User;
import com.halisaha.reservation.network.ApiClient;
import com.halisaha.reservation.network.ApiService;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ReservationActivity extends AppCompatActivity {

    private TextView tvFacilityName, tvPrice;
    private DatePicker datePicker;
    private RecyclerView rvTimeSlots;
    private Button btnConfirm;
    private android.widget.ProgressBar progressBar;

    private Facility facility;
    private TimeSlotAdapter adapter;
    private String selectedTime = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reservation);

        // Initialize Facility from Intent Extras
        facility = new Facility();
        long facilityId = getIntent().getLongExtra("FACILITY_ID", -1);
        if (facilityId != -1) {
            facility.setId(facilityId);
            facility.setName(getIntent().getStringExtra("FACILITY_NAME"));
            facility.setPricePerHour(getIntent().getDoubleExtra("PRICE", 0.0));
        } else {
            // Fallback or Error
            Toast.makeText(this, "Saha bilgisi alınamadı!", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        tvFacilityName = findViewById(R.id.tvFacilityName);
        tvPrice = findViewById(R.id.tvPrice);
        TextView tvFeatures = findViewById(R.id.tvFeatures);
        datePicker = findViewById(R.id.datePicker);
        rvTimeSlots = findViewById(R.id.rvTimeSlots);
        btnConfirm = findViewById(R.id.btnConfirm);
        progressBar = findViewById(R.id.progressBar);

        tvFacilityName.setText(facility.getName());
        tvPrice.setText(facility.getPricePerHour() + " TL / Saat");

        String featureText = getIntent().getStringExtra("FEATURES");
        tvFeatures.setText("Özellikler: " + (featureText != null ? featureText : "Belirtilmemiş"));

        // Setup RecyclerView
        rvTimeSlots.setLayoutManager(new GridLayoutManager(this, 4)); // 4 columns
        adapter = new TimeSlotAdapter(new ArrayList<>(), slot -> {
            selectedTime = slot.getTime();
        });
        rvTimeSlots.setAdapter(adapter);

        // DatePicker Setup - Min Date Today
        datePicker.setMinDate(System.currentTimeMillis());

        // Initial Fetch
        fetchAvailability();

        // Listener for Date Changes
        // DatePicker (spinner mode) initialization is weird, init needs be called.
        java.util.Calendar calendar = java.util.Calendar.getInstance();
        datePicker.init(calendar.get(java.util.Calendar.YEAR), calendar.get(java.util.Calendar.MONTH),
                calendar.get(java.util.Calendar.DAY_OF_MONTH), new DatePicker.OnDateChangedListener() {
                    @Override
                    public void onDateChanged(DatePicker view, int year, int monthOfYear, int dayOfMonth) {
                        fetchAvailability();
                    }
                });

        btnConfirm.setOnClickListener(v -> makeReservation());

        setupReviews();
    }

    private void fetchAvailability() {
        if (progressBar != null)
            progressBar.setVisibility(android.view.View.VISIBLE);
        int day = datePicker.getDayOfMonth();
        int month = datePicker.getMonth() + 1;
        int year = datePicker.getYear();
        String dateStr = String.format("%04d-%02d-%02d", year, month, day);

        ApiService apiService = ApiClient.getApiService(this);
        apiService.getAvailability(facility.getId(), dateStr).enqueue(new Callback<List<TimeSlotDto>>() {
            @Override
            public void onResponse(Call<List<TimeSlotDto>> call, Response<List<TimeSlotDto>> response) {
                if (progressBar != null)
                    progressBar.setVisibility(android.view.View.GONE);
                if (response.isSuccessful() && response.body() != null) {
                    adapter.updateList(response.body());
                } else {
                    Toast.makeText(ReservationActivity.this, "Saatler alınamadı", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<List<TimeSlotDto>> call, Throwable t) {
                if (progressBar != null)
                    progressBar.setVisibility(android.view.View.GONE);
                Toast.makeText(ReservationActivity.this, "Bağlantı hatası: " + t.getMessage(), Toast.LENGTH_SHORT)
                        .show();
            }
        });
    }

    private void makeReservation() {
        if (selectedTime == null) {
            Toast.makeText(this, "Lütfen bir saat seçiniz.", Toast.LENGTH_SHORT).show();
            return;
        }

        int day = datePicker.getDayOfMonth();
        int month = datePicker.getMonth() + 1;
        int year = datePicker.getYear();
        String dateStr = String.format("%04d-%02d-%02d", year, month, day);

        Reservation reservation = new Reservation();

        // Set User
        User user = new User();
        // Intent'ten gelen ID'yi al, yoksa 1 (varsayılan)
        Long userId = getIntent().getLongExtra("USER_ID", 1L);
        user.setId(userId);
        reservation.setUser(user);

        reservation.setFacility(facility);

        // Date
        reservation.setReservationDate(dateStr); // Needs LocalDate or String adapter?
        // Our Reservation model in Android might have String for simplicity or Adapter
        // needed.
        // Let's check Reservation.java model in Android.
        // If it uses String, fine. If Object, we need type adapter.
        // Assuming String based on typical Retrofit usage without custom adapters or we
        // fix it.
        // Let's assume it expects String "yyyy-MM-dd" and "HH:mm:ss"

        // Time
        reservation.setStartTime(selectedTime + ":00"); // "10:00" -> "10:00:00"
        reservation.setEndTime(calculateEndTime(selectedTime) + ":00");

        reservation.setTotalPrice(facility.getPricePerHour());
        reservation.setStatus("PENDING");

        ApiService apiService = ApiClient.getApiService(this);
        apiService.createReservation(reservation).enqueue(new Callback<Reservation>() {
            @Override
            public void onResponse(Call<Reservation> call, Response<Reservation> response) {
                if (response.isSuccessful()) {
                    Toast.makeText(ReservationActivity.this, "Rezervasyon Başarılı!", Toast.LENGTH_LONG).show();
                    finish();
                } else {
                    Toast.makeText(ReservationActivity.this, "Hata: " + response.message(), Toast.LENGTH_LONG).show();
                }
            }

            @Override
            public void onFailure(Call<Reservation> call, Throwable t) {
                Toast.makeText(ReservationActivity.this, "Bağlantı hatası: " + t.getMessage(), Toast.LENGTH_LONG)
                        .show();
            }
        });
    }

    private String calculateEndTime(String startTime) {
        // Simple logic: add 1 hour
        int hour = Integer.parseInt(startTime.split(":")[0]);
        int endHour = hour + 1;
        if (endHour == 24) {
            return "00:00"; // Next day start
        }
        return String.format("%02d:%02d", endHour, 0);
    }

    // --- Review Section ---
    private Button btnGoToReviews;

    private void setupReviews() {
        btnGoToReviews = findViewById(R.id.btnGoToReviews);
        btnGoToReviews.setOnClickListener(v -> {
            android.content.Intent intent = new android.content.Intent(ReservationActivity.this, ReviewsActivity.class);
            intent.putExtra("FACILITY_ID", facility.getId());
            intent.putExtra("FACILITY_NAME", facility.getName());
            startActivity(intent);
        });
    }
}
