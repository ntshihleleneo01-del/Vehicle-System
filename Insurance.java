package com.example.vehicless.model;

import java.time.LocalDate;

public class Insurance {
    private int id;
    private int vehicleId;
    private String provider;
    private String policyNumber;
    private String insuranceType;
    private LocalDate startDate;
    private LocalDate expiryDate;
    private double premiumAmount;
    private String status;
    private LocalDate createdAt;

    // Constructor
    public Insurance(int id, int vehicleId, String provider, String policyNumber,
                     String insuranceType, LocalDate startDate, LocalDate expiryDate,
                     double premiumAmount, String status, LocalDate createdAt) {
        this.id = id;
        this.vehicleId = vehicleId;
        this.provider = provider;
        this.policyNumber = policyNumber;
        this.insuranceType = insuranceType;
        this.startDate = startDate;
        this.expiryDate = expiryDate;
        this.premiumAmount = premiumAmount;
        this.status = status;
        this.createdAt = createdAt;
    }

    // Constructor for new insurance
    public Insurance(int vehicleId, String provider, String policyNumber,
                     String insuranceType, LocalDate startDate, LocalDate expiryDate,
                     double premiumAmount) {
        this.vehicleId = vehicleId;
        this.provider = provider;
        this.policyNumber = policyNumber;
        this.insuranceType = insuranceType;
        this.startDate = startDate;
        this.expiryDate = expiryDate;
        this.premiumAmount = premiumAmount;
        this.status = "ACTIVE";
        this.createdAt = LocalDate.now();
    }

    // Getters
    public int getId() { return id; }
    public int getVehicleId() { return vehicleId; }
    public String getProvider() { return provider; }
    public String getPolicyNumber() { return policyNumber; }
    public String getInsuranceType() { return insuranceType; }
    public LocalDate getStartDate() { return startDate; }
    public LocalDate getExpiryDate() { return expiryDate; }
    public double getPremiumAmount() { return premiumAmount; }
    public String getStatus() { return status; }
    public LocalDate getCreatedAt() { return createdAt; }

    // Setters
    public void setId(int id) { this.id = id; }
    public void setVehicleId(int vehicleId) { this.vehicleId = vehicleId; }
    public void setProvider(String provider) { this.provider = provider; }
    public void setPolicyNumber(String policyNumber) { this.policyNumber = policyNumber; }
    public void setInsuranceType(String insuranceType) { this.insuranceType = insuranceType; }
    public void setStartDate(LocalDate startDate) { this.startDate = startDate; }
    public void setExpiryDate(LocalDate expiryDate) { this.expiryDate = expiryDate; }
    public void setPremiumAmount(double premiumAmount) { this.premiumAmount = premiumAmount; }
    public void setStatus(String status) { this.status = status; }

    // Helper methods
    public boolean isExpired() {
        return LocalDate.now().isAfter(expiryDate);
    }

    public boolean isActive() {
        return "ACTIVE".equals(status) && !isExpired();
    }

    public int getDaysRemaining() {
        if (isExpired()) return 0;
        return (int) (LocalDate.now().until(expiryDate).getDays());
    }

    @Override
    public String toString() {
        return provider + " - " + policyNumber + " (" + insuranceType + ")";
    }
}