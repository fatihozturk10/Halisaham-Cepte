package com.halisaha.reservation.ui;

import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.halisaha.reservation.R;
import com.halisaha.reservation.model.Reservation;
import com.halisaha.reservation.network.ApiClient;
import com.halisaha.reservation.network.ApiService;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class MyReservationsActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private ReservationAdapter adapter;
    private Long userId;

    private Button btnCurrent, btnPast;
    private List<Reservation> allReservations = new ArrayList<>();
    private List<Reservation> currentReservations = new ArrayList<>();
    private List<Reservation> pastReservations = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_my_reservations);

        userId = getIntent().getLongExtra("USER_ID", -1);

        // userId -1 ise SharedPreferences'dan veya Login'den alınan statik yerden
        // çekilebilir.
        // Şimdilik 1 varsayıyoruz hata olursa diye.
        if (userId == -1)
            userId = 1L;

        recyclerView = findViewById(R.id.recyclerViewReservations);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        btnCurrent = findViewById(R.id.btnCurrent);
        btnPast = findViewById(R.id.btnPast);

        // Init Adapter
        adapter = new ReservationAdapter(new ArrayList<>(), true, this::cancelReservation);
        recyclerView.setAdapter(adapter);

        btnCurrent.setOnClickListener(v -> showCurrent());
        btnPast.setOnClickListener(v -> showPast());

        fetchReservations();
    }

    private void showCurrent() {
        btnCurrent.setBackgroundColor(Color.parseColor("#4CAF50")); // Active Green
        btnPast.setBackgroundColor(Color.parseColor("#B0BEC5")); // Inactive Gray
        adapter.updateList(currentReservations, true);
    }

    private void showPast() {
        btnPast.setBackgroundColor(Color.parseColor("#4CAF50"));
        btnCurrent.setBackgroundColor(Color.parseColor("#B0BEC5"));
        adapter.updateList(pastReservations, false);
    }

    private void fetchReservations() {
        ApiService apiService = ApiClient.getApiService(this);
        Call<List<Reservation>> call = apiService.getUserReservations(userId);

        call.enqueue(new Callback<List<Reservation>>() {
            @Override
            public void onResponse(Call<List<Reservation>> call, Response<List<Reservation>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    allReservations = response.body();
                    filterReservations();
                    showCurrent(); // Default view
                }
            }

            @Override
            public void onFailure(Call<List<Reservation>> call, Throwable t) {
                Toast.makeText(MyReservationsActivity.this, "Hata: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void filterReservations() {
        currentReservations.clear();
        pastReservations.clear();

        java.time.LocalDateTime now = java.time.LocalDateTime.now();
        // DateTimeFormatter if strings are weird, but assuming "yyyy-MM-dd" and
        // "HH:mm:ss" standard

        for (Reservation res : allReservations) {
            try {
                // Parse Date and Time
                String dPart = res.getReservationDate(); // 2023-12-17
                String tPart = res.getStartTime(); // 19:00:00 or 19:00

                // Fix time format if needed (length 5 vs 8)
                if (tPart.length() == 5)
                    tPart += ":00";

                LocalDate date = LocalDate.parse(dPart);
                LocalTime time = LocalTime.parse(tPart);
                java.time.LocalDateTime resDateTime = java.time.LocalDateTime.of(date, time);

                if (resDateTime.isAfter(now)) {
                    currentReservations.add(res);
                } else {
                    pastReservations.add(res);
                }
            } catch (Exception e) {
                // Parse hatası olursa geçmişe atalım
                pastReservations.add(res);
            }
        }
    }

    private void cancelReservation(Reservation reservation) {
        ApiService apiService = ApiClient.getApiService(this);
        apiService.cancelReservation(reservation.getId()).enqueue(new Callback<Void>() { // .getId() need getter
            @Override
            public void onResponse(Call<Void> call, Response<Void> response) {
                if (response.isSuccessful()) {
                    Toast.makeText(MyReservationsActivity.this, "İptal Edildi!", Toast.LENGTH_SHORT).show();
                    fetchReservations(); // Refresh list
                } else {
                    Toast.makeText(MyReservationsActivity.this, "Hata oluştu", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<Void> call, Throwable t) {
                Toast.makeText(MyReservationsActivity.this, "Bağlantı hatası", Toast.LENGTH_SHORT).show();
            }
        });
    }
}
