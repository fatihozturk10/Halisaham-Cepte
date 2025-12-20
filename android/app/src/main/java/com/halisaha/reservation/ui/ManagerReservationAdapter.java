package com.halisaha.reservation.ui;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.halisaha.reservation.R;
import com.halisaha.reservation.model.Reservation;
import java.util.List;

public class ManagerReservationAdapter extends RecyclerView.Adapter<ManagerReservationAdapter.ViewHolder> {

    private List<Reservation> list;
    private OnActionListener listener;

    public interface OnActionListener {
        void onApprove(Reservation reservation);

        void onReject(Reservation reservation);
    }

    public ManagerReservationAdapter(List<Reservation> list, OnActionListener listener) {
        this.list = list;
        this.listener = listener;
    }

    public void setList(List<Reservation> list) {
        this.list = list;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_manager_reservation, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        holder.bind(list.get(position), listener);
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvFacilityName, tvUser, tvDate, tvTime;
        com.google.android.material.button.MaterialButton btnApprove, btnReject;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvFacilityName = itemView.findViewById(R.id.tvFacilityName);
            tvUser = itemView.findViewById(R.id.tvUser);
            tvDate = itemView.findViewById(R.id.tvDate);
            tvTime = itemView.findViewById(R.id.tvTime);
            btnApprove = itemView.findViewById(R.id.btnApprove);
            btnReject = itemView.findViewById(R.id.btnReject);
        }

        public void bind(Reservation reservation, OnActionListener listener) {
            if (reservation.getFacility() != null) {
                tvFacilityName.setText(reservation.getFacility().getName());
            }
            if (reservation.getUser() != null) {
                tvUser.setText("Kullanıcı: " + reservation.getUser().getUsername()); // Assuming User has username field
            }
            tvDate.setText("Tarih: " + reservation.getReservationDate());
            tvTime.setText("Saat: " + reservation.getStartTime());

            btnApprove.setOnClickListener(v -> listener.onApprove(reservation));
            btnReject.setOnClickListener(v -> listener.onReject(reservation));
        }
    }
}
