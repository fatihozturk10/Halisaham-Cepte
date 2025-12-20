package com.halisaha.reservation.ui;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.halisaha.reservation.R;
import com.halisaha.reservation.model.Reservation;
import java.util.List;

public class ReservationAdapter extends RecyclerView.Adapter<ReservationAdapter.ReservationViewHolder> {

    private List<Reservation> reservationList;
    private OnCancelClickListener listener;
    private boolean isCurrentTab; // To decide if Cancel button should be shown

    public interface OnCancelClickListener {
        void onCancelClick(Reservation reservation);
    }

    public ReservationAdapter(List<Reservation> reservationList, boolean isCurrentTab, OnCancelClickListener listener) {
        this.reservationList = reservationList;
        this.isCurrentTab = isCurrentTab;
        this.listener = listener;
    }

    public void updateList(List<Reservation> newList, boolean isCurrentTab) {
        this.reservationList = newList;
        this.isCurrentTab = isCurrentTab;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ReservationViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_reservation, parent, false);
        return new ReservationViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ReservationViewHolder holder, int position) {
        Reservation reservation = reservationList.get(position);
        holder.bind(reservation, isCurrentTab, listener);
    }

    @Override
    public int getItemCount() {
        return reservationList.size();
    }

    static class ReservationViewHolder extends RecyclerView.ViewHolder {
        TextView tvFacilityName, tvDate, tvTime, tvStatus;
        Button btnCancel;

        public ReservationViewHolder(@NonNull View itemView) {
            super(itemView);
            tvFacilityName = itemView.findViewById(R.id.tvFacilityName);
            tvDate = itemView.findViewById(R.id.tvDate);
            tvTime = itemView.findViewById(R.id.tvTime);
            tvStatus = itemView.findViewById(R.id.tvStatus);
            btnCancel = itemView.findViewById(R.id.btnCancel);
        }

        public void bind(Reservation reservation, boolean isCurrentTab, OnCancelClickListener listener) {
            if (reservation.getFacility() != null) {
                tvFacilityName.setText(reservation.getFacility().getName());
            } else {
                tvFacilityName.setText("Saha Bilgisi Yok");
            }
            tvDate.setText("Tarih: " + reservation.getReservationDate());
            tvTime.setText("Saat: " + reservation.getStartTime());

            String status = reservation.getDataStatus();
            if ("PENDING".equals(status)) {
                tvStatus.setText("Durum: Onay Bekliyor");
                tvStatus.setTextColor(android.graphics.Color.parseColor("#FFC107")); // Amber
                tvStatus.setBackgroundResource(0); // Remove background
            } else if ("CONFIRMED".equals(status)) {
                tvStatus.setText("Durum: Onaylandı");
                tvStatus.setTextColor(android.graphics.Color.WHITE); // White text
                tvStatus.setBackgroundResource(R.drawable.bg_status_confirmed); // Green background
            } else if ("CANCELLED".equals(status)) {
                tvStatus.setText("Durum: İptal Edildi");
                tvStatus.setTextColor(android.graphics.Color.RED);
                tvStatus.setBackgroundResource(0);
            } else if ("REJECTED".equals(status)) {
                tvStatus.setText("Durum: Reddedildi");
                tvStatus.setTextColor(android.graphics.Color.RED);
                tvStatus.setBackgroundResource(0);
            } else {
                tvStatus.setText("Durum: " + status);
                tvStatus.setTextColor(android.graphics.Color.GRAY);
                tvStatus.setBackgroundResource(0);
            }

            // Cancel button logic: Only allow cancellation if status is PENDING
            // Hide for CONFIRMED, REJECTED, CANCELLED
            if (isCurrentTab && "PENDING".equals(status)) {
                btnCancel.setVisibility(View.VISIBLE);
                btnCancel.setOnClickListener(v -> listener.onCancelClick(reservation));
            } else {
                btnCancel.setVisibility(View.GONE);
            }
        }
    }
}
