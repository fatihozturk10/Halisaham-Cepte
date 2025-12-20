package com.halisaha.reservation.model;

public class Reservation {
    private Long id;
    private User user;
    private Facility facility;
    private String reservationDate;
    private String startTime;
    private String endTime;
    private Double totalPrice;
    private String status;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public User getUser() {
        return user;
    }

    public void setFacility(Facility facility) {
        this.facility = facility;
    }

    public Facility getFacility() {
        return facility;
    }

    public void setReservationDate(String date) {
        this.reservationDate = date;
    }

    public void setStartTime(String time) {
        this.startTime = time;
    }

    public void setEndTime(String time) {
        this.endTime = time;
    }

    public void setTotalPrice(Double price) {
        this.totalPrice = price;
    }

    // Getters needed for Adapter
    public String getReservationDate() {
        return reservationDate;
    }

    public String getStartTime() {
        return startTime;
    }

    public String getDataStatus() {
        return status;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
