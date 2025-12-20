package com.halisaha.reservation.ui;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.halisaha.reservation.R;
import com.halisaha.reservation.model.Review;

import java.time.format.DateTimeFormatter;
import java.util.List;

public class ReviewAdapter extends RecyclerView.Adapter<ReviewAdapter.ReviewViewHolder> {

    private List<Review> reviewList;
    private Long currentUserId;
    private ReviewActionListener listener;

    public interface ReviewActionListener {
        void onEdit(Review review);

        void onDelete(Review review);
    }

    public ReviewAdapter(List<Review> reviewList, Long currentUserId, ReviewActionListener listener) {
        this.reviewList = reviewList;
        this.currentUserId = currentUserId;
        this.listener = listener;
    }

    public void setReviewList(List<Review> reviewList) {
        this.reviewList = reviewList;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ReviewViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_review, parent, false);
        return new ReviewViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ReviewViewHolder holder, int position) {
        Review review = reviewList.get(position);

        String username = review.getUser() != null ? review.getUser().getUsername() : "Anonim";
        holder.tvUser.setText(username);

        holder.tvRating.setText(review.getRating() + " ★");
        holder.tvComment.setText(review.getComment());

        // Date formatting could be improved, but raw string is okay for now if ISO
        String dateStr = review.getCreatedAt();
        if (dateStr != null && dateStr.length() >= 10) {
            dateStr = dateStr.substring(0, 10);
        }
        holder.tvDate.setText(dateStr);

        // Show/Hide Edit & Delete buttons
        if (review.getUser() != null && review.getUser().getId().equals(currentUserId)) {
            holder.btnEdit.setVisibility(View.VISIBLE);
            holder.btnDelete.setVisibility(View.VISIBLE);

            holder.btnEdit.setOnClickListener(v -> {
                if (listener != null)
                    listener.onEdit(review);
            });
            holder.btnDelete.setOnClickListener(v -> {
                if (listener != null)
                    listener.onDelete(review);
            });
        } else {
            holder.btnEdit.setVisibility(View.GONE);
            holder.btnDelete.setVisibility(View.GONE);
        }
    }

    @Override
    public int getItemCount() {
        return reviewList != null ? reviewList.size() : 0;
    }

    static class ReviewViewHolder extends RecyclerView.ViewHolder {
        TextView tvUser;
        TextView tvRating;
        TextView tvComment;
        TextView tvDate;
        android.widget.ImageButton btnEdit;
        android.widget.ImageButton btnDelete;

        public ReviewViewHolder(@NonNull View itemView) {
            super(itemView);
            tvUser = itemView.findViewById(R.id.tvUser);
            tvRating = itemView.findViewById(R.id.tvRating);
            tvComment = itemView.findViewById(R.id.tvComment);
            tvDate = itemView.findViewById(R.id.tvDate);
            btnEdit = itemView.findViewById(R.id.btnEdit);
            btnDelete = itemView.findViewById(R.id.btnDelete);
        }
    }
}
