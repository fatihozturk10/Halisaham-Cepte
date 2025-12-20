package com.halisaha.reservation.ui;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.halisaha.reservation.R;
import com.halisaha.reservation.model.Facility;
import java.util.List;

public class ManagerFacilityAdapter extends RecyclerView.Adapter<ManagerFacilityAdapter.ViewHolder> {

    private final List<Facility> facilities;
    private final OnFacilityActionListener listener;

    public interface OnFacilityActionListener {
        void onEdit(Facility facility);

        void onDelete(Facility facility);
    }

    public ManagerFacilityAdapter(List<Facility> facilities, OnFacilityActionListener listener) {
        this.facilities = facilities;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_manager_facility, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Facility facility = facilities.get(position);
        holder.tvName.setText(facility.getName());
        holder.tvPrice.setText(facility.getPricePerHour() + " TL/Saat");

        holder.btnEdit.setOnClickListener(v -> listener.onEdit(facility));
        holder.btnDelete.setOnClickListener(v -> listener.onDelete(facility));
    }

    @Override
    public int getItemCount() {
        return facilities.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvPrice;
        Button btnEdit, btnDelete;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvName);
            tvPrice = itemView.findViewById(R.id.tvPrice);
            btnEdit = itemView.findViewById(R.id.btnEdit);
            btnDelete = itemView.findViewById(R.id.btnDelete);
        }
    }
}
