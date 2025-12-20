package com.halisaha.reservation.model;

public class RegisterRequest {
    private String username;
    private String password;
    private String email;
    private String role; // "USER" or "MANAGER"

    public RegisterRequest(String username, String password, String email, String role) {
        this.username = username;
        this.password = password;
        this.email = email;
        this.role = role;
    }
}
