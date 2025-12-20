package com.halisaha.reservation.ui;

import android.os.Bundle;
import android.widget.TextView;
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
import java.util.ArrayList;
import java.util.List;

public class ManagerReservationsActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private android.widget.ProgressBar progressBar;
    private TextView tvEmpty;
    private ManagerReservationAdapter adapter;

    private Long managerId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_manager_reservations);

        managerId = getIntent().getLongExtra("USER_ID", -1);
        if (managerId == -1)
            managerId = null; // null means fetch all (or restricted by backend if logic changes)

        setSupportActionBar(findViewById(R.id.toolbar));
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        recyclerView = findViewById(R.id.recyclerView);
        progressBar = findViewById(R.id.progressBar);
        tvEmpty = findViewById(R.id.tvEmpty);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        adapter = new ManagerReservationAdapter(new ArrayList<>(), new ManagerReservationAdapter.OnActionListener() {
            @Override
            public void onApprove(Reservation reservation) {
                updateStatus(reservation, "CONFIRMED");
            }

            @Override
            public void onReject(Reservation reservation) {
                updateStatus(reservation, "REJECTED"); // Or CANCELLED
            }
        });
        recyclerView.setAdapter(adapter);

        fetchRequests();
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }

    private void fetchRequests() {
        progressBar.setVisibility(android.view.View.VISIBLE);
        tvEmpty.setVisibility(android.view.View.GONE);

        ApiClient.getApiService(this).getPendingReservations(managerId).enqueue(new Callback<List<Reservation>>() {
            @Override
            public void onResponse(Call<List<Reservation>> call, Response<List<Reservation>> response) {
                progressBar.setVisibility(android.view.View.GONE);
                if (response.isSuccessful() && response.body() != null) {
                    List<Reservation> list = response.body();
                    adapter.setList(list);
                    if (list.isEmpty()) {
                        tvEmpty.setVisibility(android.view.View.VISIBLE);
                    }
                }
            }

            @Override
            public void onFailure(Call<List<Reservation>> call, Throwable t) {
                progressBar.setVisibility(android.view.View.GONE);
                Toast.makeText(ManagerReservationsActivity.this, "Hata: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void updateStatus(Reservation reservation, String status) {
        progressBar.setVisibility(android.view.View.VISIBLE);
        ApiClient.getApiService(this).updateReservationStatus(reservation.getId(), status)
                .enqueue(new Callback<Void>() {
                    @Override
                    public void onResponse(Call<Void> call, Response<Void> response) {
                        if (response.isSuccessful()) {
                            Toast.makeText(ManagerReservationsActivity.this, "İşlem Başarılı", Toast.LENGTH_SHORT)
                                    .show();
                            fetchRequests(); // Refresh
                        } else {
                            progressBar.setVisibility(android.view.View.GONE);
                            Toast.makeText(ManagerReservationsActivity.this, "Hata oluştu", Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onFailure(Call<Void> call, Throwable t) {
                        progressBar.setVisibility(android.view.View.GONE);
                        Toast.makeText(ManagerReservationsActivity.this, "Bağlantı hatası", Toast.LENGTH_SHORT).show();
                    }
                });
    }
}
