package com.halisaha.reservation.ui;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.halisaha.reservation.R;
import com.halisaha.reservation.model.Facility;
import com.halisaha.reservation.network.ApiClient;
import com.halisaha.reservation.network.ApiService;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import java.util.ArrayList;
import java.util.List;

public class DashboardActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private FacilityAdapter adapter;
    private Long userId;

    private android.widget.ProgressBar progressBar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);

        // Toolbar setup
        setSupportActionBar(findViewById(R.id.toolbar));

        userId = getIntent().getLongExtra("USER_ID", -1);
        progressBar = findViewById(R.id.progressBar);

        recyclerView = findViewById(R.id.recyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        // Use View to be compatible with Button or MaterialButton
        android.view.View btnMyReservations = findViewById(R.id.btnMyReservations);
        btnMyReservations.setOnClickListener(v -> {
            Intent intent = new Intent(DashboardActivity.this, MyReservationsActivity.class);
            intent.putExtra("USER_ID", userId);
            startActivity(intent);
        });

        android.widget.ImageButton btnFilter = findViewById(R.id.btnFilter);
        btnFilter.setOnClickListener(v -> showFilterDialog());

        android.widget.EditText etSearch = findViewById(R.id.etSearch);
        // Replace TextWatcher with editor action or simple button for API search to
        // avoid too many requests?
        // Let's keep TextWatcher for local filtering IF we wanted to, but now we moved
        // to API search.
        // Doing API search on every keystroke is heavy. Let's make it so that "Filter"
        // dialog applies everything,
        // OR we add a search button.
        // For now, let's keep the client-side filter for name only on text change
        // (fast),
        // and use the API search when Filter is used.
        etSearch.addTextChangedListener(new android.text.TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(android.text.Editable s) {
                // Keep client side filtering for simple name search if data is already loaded
                if (adapter != null) {
                    adapter.filter(s.toString());
                }
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Refresh data when returning to this screen
        fetchFacilities();
    }

    @Override
    public boolean onCreateOptionsMenu(android.view.Menu menu) {
        getMenuInflater().inflate(R.menu.menu_dashboard, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@androidx.annotation.NonNull android.view.MenuItem item) {
        if (item.getItemId() == R.id.action_logout) {
            // Logout logic
            // Clear entire session
            getSharedPreferences("AppPrefs", MODE_PRIVATE).edit().clear().apply();

            Intent intent = new Intent(this, LoginActivity.class);
            // Clear back stack to prevent going back
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
            return true;
        } else if (item.getItemId() == R.id.action_profile) {
            Intent intent = new Intent(this, ProfileActivity.class);
            // Pass userId if needed, though ProfileActivity gets it from Prefs too
            intent.putExtra("USER_ID", userId);
            startActivity(intent);
            return true;
        } else if (item.getItemId() == R.id.action_notifications) {
            Intent intent = new Intent(this, NotificationActivity.class);
            startActivity(intent);
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void fetchFacilities() {
        progressBar.setVisibility(android.view.View.VISIBLE);
        ApiService apiService = ApiClient.getApiService(this);
        Call<List<Facility>> call = apiService.getFacilities();

        call.enqueue(new Callback<List<Facility>>() {
            @Override
            public void onResponse(Call<List<Facility>> call, Response<List<Facility>> response) {
                progressBar.setVisibility(android.view.View.GONE);
                if (response.isSuccessful() && response.body() != null) {
                    List<Facility> facilities = response.body();
                    setupAdapter(facilities);
                }
            }

            @Override
            public void onFailure(Call<List<Facility>> call, Throwable t) {
                progressBar.setVisibility(android.view.View.GONE);
                Toast.makeText(DashboardActivity.this, "Hata: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void setupAdapter(List<Facility> facilities) {
        adapter = new FacilityAdapter(facilities, facility -> {
            Intent intent = new Intent(DashboardActivity.this, ReservationActivity.class);
            intent.putExtra("FACILITY_ID", facility.getId());
            intent.putExtra("FACILITY_NAME", facility.getName());
            intent.putExtra("FEATURES", facility.getFeatures());
            intent.putExtra("PRICE", facility.getPricePerHour());
            intent.putExtra("USER_ID", userId);
            startActivity(intent);
        });
        recyclerView.setAdapter(adapter);
    }

    // State for Search/Filter
    private Double currentMinPrice = null;
    private Double currentMaxPrice = null;
    private String currentSortDirection = null;

    // --- Filter Logic ---
    private void showFilterDialog() {
        com.google.android.material.bottomsheet.BottomSheetDialog dialog = new com.google.android.material.bottomsheet.BottomSheetDialog(
                this);
        dialog.setContentView(R.layout.dialog_filter);

        android.widget.EditText etMinPrice = dialog.findViewById(R.id.etMinPrice);
        android.widget.EditText etMaxPrice = dialog.findViewById(R.id.etMaxPrice);
        android.widget.RadioGroup rgSort = dialog.findViewById(R.id.rgSort);
        android.widget.Button btnApply = dialog.findViewById(R.id.btnApplyFilter);

        // Restore State
        if (currentMinPrice != null)
            etMinPrice.setText(String.valueOf(currentMinPrice));
        if (currentMaxPrice != null)
            etMaxPrice.setText(String.valueOf(currentMaxPrice));
        if (currentSortDirection != null) {
            if ("ASC".equals(currentSortDirection)) {
                rgSort.check(R.id.rbPriceAsc);
            } else if ("DESC".equals(currentSortDirection)) {
                rgSort.check(R.id.rbPriceDesc);
            }
        }

        if (btnApply != null) {
            btnApply.setOnClickListener(v -> {
                String minPriceStr = etMinPrice.getText().toString().trim();
                String maxPriceStr = etMaxPrice.getText().toString().trim();

                currentMinPrice = minPriceStr.isEmpty() ? null : Double.parseDouble(minPriceStr);
                currentMaxPrice = maxPriceStr.isEmpty() ? null : Double.parseDouble(maxPriceStr);

                String nameQuery = ((android.widget.EditText) findViewById(R.id.etSearch)).getText().toString().trim();
                if (nameQuery.isEmpty())
                    nameQuery = null;

                currentSortDirection = null;
                int selectedId = rgSort.getCheckedRadioButtonId();
                if (selectedId == R.id.rbPriceAsc) {
                    currentSortDirection = "ASC";
                } else if (selectedId == R.id.rbPriceDesc) {
                    currentSortDirection = "DESC";
                }

                performSearch(nameQuery, currentMinPrice, currentMaxPrice, currentSortDirection);
                dialog.dismiss();
            });
        }

        dialog.show();
    }

    private void performSearch(String name, Double minPrice, Double maxPrice, String sortDirection) {
        progressBar.setVisibility(android.view.View.VISIBLE);
        com.halisaha.reservation.model.FacilitySearchRequest request = new com.halisaha.reservation.model.FacilitySearchRequest(
                name, minPrice, maxPrice, sortDirection);

        ApiClient.getApiService(this).searchFacilities(request).enqueue(new Callback<List<Facility>>() {
            @Override
            public void onResponse(Call<List<Facility>> call, Response<List<Facility>> response) {
                progressBar.setVisibility(android.view.View.GONE);
                if (response.isSuccessful() && response.body() != null) {
                    setupAdapter(response.body());
                    if (response.body().isEmpty()) {
                        Toast.makeText(DashboardActivity.this, "Sonuç bulunamadı", Toast.LENGTH_SHORT).show();
                    }
                } else {
                    int code = response.code();
                    String msg = response.message();
                    try {
                        if (response.errorBody() != null) {
                            msg = response.errorBody().string();
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                    Toast.makeText(DashboardActivity.this, "Hata (" + code + "): " + msg, Toast.LENGTH_LONG).show();
                }
            }

            @Override
            public void onFailure(Call<List<Facility>> call, Throwable t) {
                progressBar.setVisibility(android.view.View.GONE);
                Toast.makeText(DashboardActivity.this, "Bağlantı hatası: " + t.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }
}
