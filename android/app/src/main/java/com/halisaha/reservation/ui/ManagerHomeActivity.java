package com.halisaha.reservation.ui;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.halisaha.reservation.R;
import com.halisaha.reservation.model.Facility;
import com.halisaha.reservation.network.ApiClient;
import com.halisaha.reservation.network.ApiService;
import java.util.List;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

import com.google.android.material.floatingactionbutton.FloatingActionButton;

public class ManagerHomeActivity extends AppCompatActivity {

    private RecyclerView rvManagerFacilities;
    private FloatingActionButton btnAddFacility; // Changed from Button to FAB
    private FacilityAdapter adapter;
    private Long userId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_manager_home);

        userId = getIntent().getLongExtra("USER_ID", -1);

        rvManagerFacilities = findViewById(R.id.rvManagerFacilities);
        btnAddFacility = findViewById(R.id.btnAddFacility);

        // Set Toolbar
        setSupportActionBar(findViewById(R.id.toolbar));

        rvManagerFacilities.setLayoutManager(new LinearLayoutManager(this));

        btnAddFacility.setOnClickListener(v -> {
            Intent intent = new Intent(ManagerHomeActivity.this, AddFacilityActivity.class);
            intent.putExtra("USER_ID", userId);
            startActivity(intent);
        });
    }

    @Override
    public boolean onCreateOptionsMenu(android.view.Menu menu) {
        getMenuInflater().inflate(R.menu.menu_manager_home, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@androidx.annotation.NonNull android.view.MenuItem item) {
        if (item.getItemId() == R.id.action_requests) {
            Intent intent = new Intent(ManagerHomeActivity.this, ManagerReservationsActivity.class);
            intent.putExtra("USER_ID", userId);
            startActivity(intent);
            return true;
        } else if (item.getItemId() == R.id.action_revenue) {
            Intent intent = new Intent(ManagerHomeActivity.this, ManagerRevenueActivity.class);
            intent.putExtra("USER_ID", userId);
            startActivity(intent);
            return true;
        } else if (item.getItemId() == R.id.action_logout) {
            // Clear entire session
            getSharedPreferences("AppPrefs", MODE_PRIVATE).edit().clear().apply();

            Intent intent = new Intent(this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    protected void onResume() {
        super.onResume();
        fetchMyFacilities();
    }

    private void fetchMyFacilities() {
        ApiService apiService = ApiClient.getApiService(this);
        apiService.getFacilitiesByOwner(userId).enqueue(new Callback<List<Facility>>() {
            @Override
            public void onResponse(Call<List<Facility>> call, Response<List<Facility>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    ManagerFacilityAdapter adapter = new ManagerFacilityAdapter(response.body(),
                            new ManagerFacilityAdapter.OnFacilityActionListener() {
                                @Override
                                public void onEdit(Facility facility) {
                                    Intent intent = new Intent(ManagerHomeActivity.this, AddFacilityActivity.class);
                                    intent.putExtra("USER_ID", userId);
                                    intent.putExtra("FACILITY_ID", facility.getId());
                                    intent.putExtra("FACILITY_NAME", facility.getName());
                                    intent.putExtra("FACILITY_ADDRESS", facility.getAddress());
                                    intent.putExtra("FACILITY_PRICE", facility.getPricePerHour());
                                    intent.putExtra("FACILITY_FEATURES", facility.getFeatures());
                                    startActivity(intent);
                                }

                                @Override
                                public void onDelete(Facility facility) {
                                    deleteFacility(facility);
                                }
                            });
                    rvManagerFacilities.setAdapter(adapter);
                }
            }

            @Override
            public void onFailure(Call<List<Facility>> call, Throwable t) {
                Toast.makeText(ManagerHomeActivity.this, "Hata: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void deleteFacility(Facility facility) {
        ApiService apiService = ApiClient.getApiService(this);
        apiService.deleteFacility(facility.getId()).enqueue(new Callback<Void>() {
            @Override
            public void onResponse(Call<Void> call, Response<Void> response) {
                if (response.isSuccessful()) {
                    Toast.makeText(ManagerHomeActivity.this, "Saha Silindi", Toast.LENGTH_SHORT).show();
                    fetchMyFacilities(); // Refresh list
                } else {
                    Toast.makeText(ManagerHomeActivity.this, "Silme başarısız", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<Void> call, Throwable t) {
                Toast.makeText(ManagerHomeActivity.this, "Hata: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}
