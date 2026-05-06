package com.example.vehicless.model;

import java.time.LocalDateTime;

public class Admin extends User {
    private String accessLevel;
    private String department;

    // Constructor
    public Admin(int id, String username, String password, String role,
                 LocalDateTime createdAt, String accessLevel, String department) {
        super(id, username, password, role, createdAt);
        this.accessLevel = accessLevel;
        this.department = department;
    }

    // Constructor for new admin
    public Admin(String username, String password, String accessLevel, String department) {
        super(username, password, "ADMIN");
        this.accessLevel = accessLevel;
        this.department = department;
    }

    // Getters
    public String getAccessLevel() { return accessLevel; }
    public String getDepartment() { return department; }

    // Setters
    public void setAccessLevel(String accessLevel) { this.accessLevel = accessLevel; }
    public void setDepartment(String department) { this.department = department; }

    // Admin specific methods
    public void manageUsers() {
        System.out.println("Admin " + username + " is managing users...");
    }

    public void generateSystemReport() {
        System.out.println("Generating system report...");
    }

    @Override
    public String getDashboardTitle() {
        return "Admin Dashboard - " + username;
    }

    @Override
    public String getUserType() {
        return "SYSTEM ADMINISTRATOR";
    }

    @Override
    public String toString() {
        return super.toString() + " | Access: " + accessLevel;
    }
}