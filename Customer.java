package com.example.vehicless.model;

import java.time.LocalDateTime;

public class Customer extends User {
    private String fullName;
    private String address;
    private String phone;
    private String email;
    private String licenseNumber;
    private LocalDateTime membershipDate;

    // Constructor
    public Customer(int id, String username, String password, String role,
                    LocalDateTime createdAt, String fullName, String address,
                    String phone, String email, String licenseNumber) {
        super(id, username, password, role, createdAt);
        this.fullName = fullName;
        this.address = address;
        this.phone = phone;
        this.email = email;
        this.licenseNumber = licenseNumber;
        this.membershipDate = createdAt;
    }

    // Constructor for new customer
    public Customer(String username, String password, String fullName,
                    String address, String phone, String email, String licenseNumber) {
        super(username, password, "CUSTOMER");
        this.fullName = fullName;
        this.address = address;
        this.phone = phone;
        this.email = email;
        this.licenseNumber = licenseNumber;
        this.membershipDate = LocalDateTime.now();
    }

    // Getters
    public String getFullName() { return fullName; }
    public String getAddress() { return address; }
    public String getPhone() { return phone; }
    public String getEmail() { return email; }
    public String getLicenseNumber() { return licenseNumber; }
    public LocalDateTime getMembershipDate() { return membershipDate; }

    // Setters
    public void setFullName(String fullName) { this.fullName = fullName; }
    public void setAddress(String address) { this.address = address; }
    public void setPhone(String phone) { this.phone = phone; }
    public void setEmail(String email) { this.email = email; }
    public void setLicenseNumber(String licenseNumber) { this.licenseNumber = licenseNumber; }

    @Override
    public String getDashboardTitle() {
        return "Welcome, " + fullName;
    }

    @Override
    public String getUserType() {
        return "REGISTERED CUSTOMER";
    }

    @Override
    public String toString() {
        return fullName + " (" + email + ")";
    }
}