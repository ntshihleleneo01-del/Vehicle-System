package com.example.vehicless.model;

import java.time.LocalDateTime;

public abstract class User {
    protected int id;
    protected String username;
    protected String password;
    protected String role;
    protected LocalDateTime createdAt;

    // Constructor
    public User(int id, String username, String password, String role, LocalDateTime createdAt) {
        this.id = id;
        this.username = username;
        this.password = password;
        this.role = role;
        this.createdAt = createdAt;
    }

    // Overloaded constructor for new users (without ID)
    public User(String username, String password, String role) {
        this.username = username;
        this.password = password;
        this.role = role;
        this.createdAt = LocalDateTime.now();
    }

    // Getters
    public int getId() { return id; }
    public String getUsername() { return username; }
    public String getPassword() { return password; }
    public String getRole() { return role; }
    public LocalDateTime getCreatedAt() { return createdAt; }

    // Setters
    public void setId(int id) { this.id = id; }
    public void setUsername(String username) { this.username = username; }
    public void setPassword(String password) { this.password = password; }
    public void setRole(String role) { this.role = role; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    // Abstract method for polymorphism
    public abstract String getDashboardTitle();
    public abstract String getUserType();

    @Override
    public String toString() {
        return username + " (" + role + ")";
    }
}