package com.halisaha.reservation.ui;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.halisaha.reservation.R;
import com.halisaha.reservation.model.CreateReviewRequest;
import com.halisaha.reservation.model.Review;
import com.halisaha.reservation.network.ApiClient;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ReviewsActivity extends AppCompatActivity {

    private RecyclerView rvReviews;
    private ReviewAdapter adapter;
    private TextView tvEmpty;
    private FloatingActionButton fabAddReview;
    private Long facilityId;
    private String facilityName;

    private Long currentUserId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reviews);

        SharedPreferences prefs = getSharedPreferences("AppPrefs", MODE_PRIVATE);
        currentUserId = prefs.getLong("userId", -1);

        facilityId = getIntent().getLongExtra("FACILITY_ID", -1);
        facilityName = getIntent().getStringExtra("FACILITY_NAME");

        if (facilityId == -1) {
            finish();
            return;
        }

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        getSupportActionBar().setTitle(facilityName + " Yorumları");
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        toolbar.setNavigationOnClickListener(v -> finish());

        rvReviews = findViewById(R.id.rvReviews);
        tvEmpty = findViewById(R.id.tvEmpty);
        fabAddReview = findViewById(R.id.fabAddReview);

        rvReviews.setLayoutManager(new LinearLayoutManager(this));

        // Pass currentUserId and listener
        adapter = new ReviewAdapter(new ArrayList<>(), currentUserId, new ReviewAdapter.ReviewActionListener() {
            @Override
            public void onEdit(Review review) {
                showEditReviewDialog(review);
            }

            @Override
            public void onDelete(Review review) {
                showDeleteConfirmation(review);
            }
        });
        rvReviews.setAdapter(adapter);

        // Hide FAB if not logged in? Optional.
        if (currentUserId == -1) {
            fabAddReview.setVisibility(View.GONE);
        }

        fabAddReview.setOnClickListener(v -> showAddReviewDialog());

        loadReviews();
    }

    private void loadReviews() {
        ApiClient.getApiService(this).getReviewsByFacility(facilityId).enqueue(new Callback<List<Review>>() {
            @Override
            public void onResponse(Call<List<Review>> call, Response<List<Review>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    List<Review> reviews = response.body();
                    if (reviews.isEmpty()) {
                        tvEmpty.setVisibility(View.VISIBLE);
                        rvReviews.setVisibility(View.GONE);
                    } else {
                        tvEmpty.setVisibility(View.GONE);
                        rvReviews.setVisibility(View.VISIBLE);
                        adapter.setReviewList(reviews);
                    }
                }
            }

            @Override
            public void onFailure(Call<List<Review>> call, Throwable t) {
                Toast.makeText(ReviewsActivity.this, "Yorumlar yüklenemedi", Toast.LENGTH_SHORT).show();
            }
        });
    }

    // --- Create Review ---
    private void showAddReviewDialog() {
        android.app.AlertDialog.Builder builder = new android.app.AlertDialog.Builder(this);
        builder.setTitle("Yorum Yap ve Puanla");

        View view = getLayoutInflater().inflate(R.layout.dialog_add_review, null);
        builder.setView(view);

        final android.widget.EditText etComment = view.findViewById(R.id.etComment);
        final android.widget.RatingBar ratingBar = view.findViewById(R.id.ratingBar);

        builder.setPositiveButton("GÖNDER", (dialog, which) -> {
            String comment = etComment.getText().toString();
            int rating = (int) ratingBar.getRating();
            if (rating < 1)
                rating = 1;

            submitReview(rating, comment);
        });

        builder.setNegativeButton("İPTAL", null);
        builder.show();
    }

    private void submitReview(int rating, String comment) {
        if (currentUserId == -1) {
            Toast.makeText(this, "Yorum yapmak için giriş yapmalısınız.", Toast.LENGTH_SHORT).show();
            return;
        }

        CreateReviewRequest request = new CreateReviewRequest(currentUserId, facilityId, rating, comment);

        ApiClient.getApiService(this).addReview(request).enqueue(new Callback<Review>() {
            @Override
            public void onResponse(Call<Review> call, Response<Review> response) {
                if (response.isSuccessful()) {
                    Toast.makeText(ReviewsActivity.this, "Yorumunuz eklendi!", Toast.LENGTH_SHORT).show();
                    loadReviews();
                } else {
                    Toast.makeText(ReviewsActivity.this, "Hata oluştu", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<Review> call, Throwable t) {
                Toast.makeText(ReviewsActivity.this, "Bağlantı hatası", Toast.LENGTH_SHORT).show();
            }
        });
    }

    // --- Edit Review ---
    private void showEditReviewDialog(Review review) {
        android.app.AlertDialog.Builder builder = new android.app.AlertDialog.Builder(this);
        builder.setTitle("Yorumu Düzenle");

        View view = getLayoutInflater().inflate(R.layout.dialog_add_review, null);
        builder.setView(view);

        final android.widget.EditText etComment = view.findViewById(R.id.etComment);
        final android.widget.RatingBar ratingBar = view.findViewById(R.id.ratingBar);

        // Pre-fill
        etComment.setText(review.getComment());
        ratingBar.setRating(review.getRating());

        builder.setPositiveButton("GÜNCELLE", (dialog, which) -> {
            String comment = etComment.getText().toString();
            int rating = (int) ratingBar.getRating();
            if (rating < 1)
                rating = 1;

            performUpdateReview(review.getId(), rating, comment);
        });

        builder.setNegativeButton("İPTAL", null);
        builder.show();
    }

    private void performUpdateReview(Long reviewId, int rating, String comment) {
        CreateReviewRequest request = new CreateReviewRequest(currentUserId, facilityId, rating, comment);

        ApiClient.getApiService(this).updateReview(reviewId, request).enqueue(new Callback<Review>() {
            @Override
            public void onResponse(Call<Review> call, Response<Review> response) {
                if (response.isSuccessful()) {
                    Toast.makeText(ReviewsActivity.this, "Yorum güncellendi", Toast.LENGTH_SHORT).show();
                    loadReviews();
                } else {
                    Toast.makeText(ReviewsActivity.this, "Güncelleme başarısız: " + response.code(), Toast.LENGTH_SHORT)
                            .show();
                }
            }

            @Override
            public void onFailure(Call<Review> call, Throwable t) {
                Toast.makeText(ReviewsActivity.this, "Hata: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    // --- Delete Review ---
    private void showDeleteConfirmation(Review review) {
        new android.app.AlertDialog.Builder(this)
                .setTitle("Yorumu Sil")
                .setMessage("Bu yorumu silmek istediğinize emin misiniz?")
                .setPositiveButton("EVET", (dialog, which) -> {
                    performDeleteReview(review.getId());
                })
                .setNegativeButton("HAYIR", null)
                .show();
    }

    private void performDeleteReview(Long reviewId) {
        ApiClient.getApiService(this).deleteReview(reviewId, currentUserId).enqueue(new Callback<Void>() {
            @Override
            public void onResponse(Call<Void> call, Response<Void> response) {
                if (response.isSuccessful()) {
                    Toast.makeText(ReviewsActivity.this, "Yorum silindi", Toast.LENGTH_SHORT).show();
                    loadReviews(); // Refresh
                } else {
                    Toast.makeText(ReviewsActivity.this, "Silme başarısız", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<Void> call, Throwable t) {
                Toast.makeText(ReviewsActivity.this, "Hata: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}
