package com.halisaha.reservation.ui;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.halisaha.reservation.R;
import com.halisaha.reservation.network.ApiClient;
import com.halisaha.reservation.network.ApiService;
import java.util.Calendar;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ManagerRevenueActivity extends AppCompatActivity {

    private EditText etStartDate, etEndDate;
    private TextView tvRevenueResult;
    private Long userId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_manager_revenue);

        userId = getIntent().getLongExtra("USER_ID", -1);

        etStartDate = findViewById(R.id.etStartDate);
        etEndDate = findViewById(R.id.etEndDate);
        tvRevenueResult = findViewById(R.id.tvRevenueResult);

        findViewById(R.id.btnCalculate).setOnClickListener(v -> calculateRevenue());

        setupDatePicker(etStartDate);
        setupDatePicker(etEndDate);
    }

    private void setupDatePicker(EditText editText) {
        editText.setOnClickListener(v -> {
            Calendar calendar = Calendar.getInstance();
            int year = calendar.get(Calendar.YEAR);
            int month = calendar.get(Calendar.MONTH);
            int day = calendar.get(Calendar.DAY_OF_MONTH);

            DatePickerDialog datePickerDialog = new DatePickerDialog(this,
                    (view, year1, month1, dayOfMonth) -> {
                        // Format: YYYY-MM-DD
                        String date = String.format("%04d-%02d-%02d", year1, month1 + 1, dayOfMonth);
                        editText.setText(date);
                    }, year, month, day);
            datePickerDialog.show();
        });
    }

    private void calculateRevenue() {
        String startDate = etStartDate.getText().toString();
        String endDate = etEndDate.getText().toString();

        if (startDate.isEmpty() || endDate.isEmpty()) {
            Toast.makeText(this, "Lütfen tarih aralığı seçin", Toast.LENGTH_SHORT).show();
            return;
        }

        ApiService apiService = ApiClient.getApiService(this);
        apiService.calculateRevenue(userId, startDate, endDate).enqueue(new Callback<Double>() {
            @Override
            public void onResponse(Call<Double> call, Response<Double> response) {
                if (response.isSuccessful() && response.body() != null) {
                    Double revenue = response.body();
                    tvRevenueResult.setText(String.format("%.2f TL", revenue));
                } else {
                    Toast.makeText(ManagerRevenueActivity.this, "Hesaplama başarısız", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<Double> call, Throwable t) {
                Toast.makeText(ManagerRevenueActivity.this, "Hata: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}
