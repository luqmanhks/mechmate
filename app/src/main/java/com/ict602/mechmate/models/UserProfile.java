package com.ict602.mechmate.models;

public class UserProfile {
    public String uid;
    public String fullName;
    public String email;
    public String phone;
    public String role; // "USER" or "ADMIN"

    public UserProfile() {
    }

    public UserProfile(String uid, String fullName, String email, String phone, String role) {
        this.uid = uid;
        this.fullName = fullName;
        this.email = email;
        this.phone = phone;
        this.role = role;
    }
}