package com.halisaha.reservation.ui;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.halisaha.reservation.R;
import com.halisaha.reservation.model.Facility;
import java.util.List;

public class FacilityAdapter extends RecyclerView.Adapter<FacilityAdapter.FacilityViewHolder> {

    private List<Facility> facilityList;
    private List<Facility> fullList; // Copy of original list
    private OnFacilityClickListener listener;

    public interface OnFacilityClickListener {
        void onFacilityClick(Facility facility);
    }

    public FacilityAdapter(List<Facility> facilityList, OnFacilityClickListener listener) {
        this.facilityList = facilityList;
        this.fullList = new java.util.ArrayList<>(facilityList); // Create copy
        this.listener = listener;
    }

    @NonNull
    @Override
    public FacilityViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_facility, parent, false);
        return new FacilityViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull FacilityViewHolder holder, int position) {
        Facility facility = facilityList.get(position);
        holder.bind(facility, listener);
    }

    @Override
    public int getItemCount() {
        return facilityList.size();
    }

    public void filter(String text) {
        facilityList.clear();
        if (text.isEmpty()) {
            facilityList.addAll(fullList);
        } else {
            text = text.toLowerCase();
            for (Facility item : fullList) {
                if (item.getName().toLowerCase().contains(text) || item.getAddress().toLowerCase().contains(text)) {
                    facilityList.add(item);
                }
            }
        }
        notifyDataSetChanged();
    }

    static class FacilityViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvAddress, tvPrice, tvFeatures, tvRating;
        android.widget.ImageView ivImage;

        public FacilityViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvName);
            tvAddress = itemView.findViewById(R.id.tvAddress);
            tvFeatures = itemView.findViewById(R.id.tvFeatures);
            tvPrice = itemView.findViewById(R.id.tvPrice);
            tvRating = itemView.findViewById(R.id.tvRating);
            ivImage = itemView.findViewById(R.id.ivFacilityImage);
        }

        public void bind(final Facility facility, final OnFacilityClickListener listener) {
            tvName.setText(facility.getName());
            tvAddress.setText(facility.getAddress());
            tvFeatures.setText(
                    "Özellikler: " + (facility.getFeatures() != null ? facility.getFeatures() : "Belirtilmemiş"));
            tvPrice.setText(facility.getPricePerHour() + " TL / Saat");

            // Load Image
            String imageUrl = com.halisaha.reservation.network.ApiClient.getImageUrl(facility.getImageUrl());
            if (imageUrl != null) {
                com.bumptech.glide.Glide.with(itemView.getContext())
                        .load(imageUrl)
                        .centerCrop()
                        .placeholder(android.R.drawable.ic_menu_gallery)
                        .into(ivImage);
            } else {
                ivImage.setImageResource(android.R.drawable.ic_menu_gallery); // Default
            }

            // Bind Rating
            if (facility.getRating() != null && facility.getRating() > 0) {
                String ratingText = String.format(java.util.Locale.getDefault(), "★ %.1f (%d Değerlendirme)",
                        facility.getRating(),
                        (facility.getReviewCount() != null ? facility.getReviewCount() : 0));
                tvRating.setText(ratingText);
                tvRating.setVisibility(View.VISIBLE);
            } else {
                tvRating.setVisibility(View.GONE);
            }

            itemView.setOnClickListener(v -> listener.onFacilityClick(facility));
        }
    }
}
