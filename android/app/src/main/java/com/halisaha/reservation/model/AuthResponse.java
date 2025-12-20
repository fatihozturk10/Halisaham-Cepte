package com.halisaha.reservation.model;

public class AuthResponse {
    private Long id;
    private String username;
    private String message;

    public Long getId() {
        return id;
    }

    public String getUsername() {
        return username;
    }

    private String role;

    public String getRole() {
        return role;
    }
}
