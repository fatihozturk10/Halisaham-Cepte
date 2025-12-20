package com.halisaha.reservation.model;

public class TimeSlotDto {
    private String time;
    private String status; // "AVAILABLE", "BOOKED", "CLOSED"
    private boolean isSelected;

    public TimeSlotDto(String time, String status) {
        this.time = time;
        this.status = status;
        this.isSelected = false;
    }

    public String getTime() {
        return time;
    }

    public void setTime(String time) {
        this.time = time;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public boolean isSelected() {
        return isSelected;
    }

    public void setSelected(boolean selected) {
        isSelected = selected;
    }
}
