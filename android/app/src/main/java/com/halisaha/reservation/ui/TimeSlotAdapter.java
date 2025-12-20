package com.halisaha.reservation.ui;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;
import com.halisaha.reservation.R;
import com.halisaha.reservation.model.TimeSlotDto;
import java.util.List;

public class TimeSlotAdapter extends RecyclerView.Adapter<TimeSlotAdapter.ViewHolder> {

    private List<TimeSlotDto> timeSlots;
    private OnSlotClickListener listener;

    public interface OnSlotClickListener {
        void onSlotClick(TimeSlotDto slot);
    }

    public TimeSlotAdapter(List<TimeSlotDto> timeSlots, OnSlotClickListener listener) {
        this.timeSlots = timeSlots;
        this.listener = listener;
    }

    public void updateList(List<TimeSlotDto> newList) {
        this.timeSlots = newList;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_time_slot, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        TimeSlotDto slot = timeSlots.get(position);
        holder.tvTime.setText(slot.getTime());

        int color;
        if ("BOOKED".equals(slot.getStatus())) {
            color = android.graphics.Color.parseColor("#E57373"); // Red
            holder.itemView.setClickable(false);
        } else if ("CLOSED".equals(slot.getStatus())) {
            color = android.graphics.Color.parseColor("#B0BEC5"); // Gray
            holder.itemView.setClickable(false);
        } else {
            // AVAILABLE
            if (slot.isSelected()) {
                color = android.graphics.Color.parseColor("#2196F3"); // Blue (Selected)
            } else {
                color = android.graphics.Color.parseColor("#4CAF50"); // Green (Available)
            }
            holder.itemView.setOnClickListener(v -> {
                // Select only one
                for (TimeSlotDto s : timeSlots) s.setSelected(false);
                slot.setSelected(true);
                notifyDataSetChanged();
                listener.onSlotClick(slot);
            });
        }
        holder.cardView.setCardBackgroundColor(color);
    }

    @Override
    public int getItemCount() {
        return timeSlots.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvTime;
        CardView cardView;

        ViewHolder(View itemView) {
            super(itemView);
            tvTime = itemView.findViewById(R.id.tvTime);
            cardView = itemView.findViewById(R.id.cardTimeSlot);
        }
    }
}
