package com.example.vehicless.model;

import java.time.LocalDate;

public class Violation {
    private int violationId;
    private int vehicleId;
    private LocalDate violationDate;
    private String violationType;
    private double fineAmount;
    private int points;
    private String status;
    private LocalDate paymentDate;
    private String location;
    private String officerName;
    private LocalDate createdAt;
    private String paymentStatus;  // ← ADD THIS FIELD
    private String paymentMethod;   // ← ADD THIS FIELD
    private String approvedBy;      // ← ADD THIS FIELD
    private LocalDate approvedDate; // ← ADD THIS FIELD

    // Constructor
    public Violation(int violationId, int vehicleId, LocalDate violationDate,
                     String violationType, double fineAmount, int points,
                     String status, LocalDate paymentDate, String location,
                     String officerName, LocalDate createdAt) {
        this.violationId = violationId;
        this.vehicleId = vehicleId;
        this.violationDate = violationDate;
        this.violationType = violationType;
        this.fineAmount = fineAmount;
        this.points = points;
        this.status = status;
        this.paymentDate = paymentDate;
        this.location = location;
        this.officerName = officerName;
        this.createdAt = createdAt;
        this.paymentStatus = status.equals("PAID") ? "PAID" : "UNPAID";
    }

    // Constructor for new violation
    public Violation(int vehicleId, String violationType, double fineAmount,
                     int points, String location, String officerName) {
        this.vehicleId = vehicleId;
        this.violationDate = LocalDate.now();
        this.violationType = violationType;
        this.fineAmount = fineAmount;
        this.points = points;
        this.status = "UNPAID";
        this.location = location;
        this.officerName = officerName;
        this.createdAt = LocalDate.now();
        this.paymentStatus = "UNPAID";
    }

    // Getters
    public int getViolationId() { return violationId; }
    public int getVehicleId() { return vehicleId; }
    public LocalDate getViolationDate() { return violationDate; }
    public String getViolationType() { return violationType; }
    public double getFineAmount() { return fineAmount; }
    public int getPoints() { return points; }
    public String getStatus() { return status; }
    public LocalDate getPaymentDate() { return paymentDate; }
    public String getLocation() { return location; }
    public String getOfficerName() { return officerName; }
    public LocalDate getCreatedAt() { return createdAt; }
    public String getPaymentStatus() { return paymentStatus; }  // ← ADD GETTER
    public String getPaymentMethod() { return paymentMethod; }
    public String getApprovedBy() { return approvedBy; }
    public LocalDate getApprovedDate() { return approvedDate; }

    // Setters
    public void setViolationId(int violationId) { this.violationId = violationId; }
    public void setVehicleId(int vehicleId) { this.vehicleId = vehicleId; }
    public void setViolationDate(LocalDate violationDate) { this.violationDate = violationDate; }
    public void setViolationType(String violationType) { this.violationType = violationType; }
    public void setFineAmount(double fineAmount) { this.fineAmount = fineAmount; }
    public void setPoints(int points) { this.points = points; }
    public void setStatus(String status) { this.status = status; }
    public void setPaymentDate(LocalDate paymentDate) { this.paymentDate = paymentDate; }
    public void setLocation(String location) { this.location = location; }
    public void setOfficerName(String officerName) { this.officerName = officerName; }
    public void setPaymentStatus(String paymentStatus) { this.paymentStatus = paymentStatus; }
    public void setPaymentMethod(String paymentMethod) { this.paymentMethod = paymentMethod; }
    public void setApprovedBy(String approvedBy) { this.approvedBy = approvedBy; }
    public void setApprovedDate(LocalDate approvedDate) { this.approvedDate = approvedDate; }

    // Helper methods
    public boolean isPaid() {
        return "PAID".equals(paymentStatus);
    }

    public String getFormattedFine() {
        return String.format("$%.2f", fineAmount);
    }

    public String getSeverity() {
        if (fineAmount >= 500) return "HIGH";
        if (fineAmount >= 200) return "MEDIUM";
        return "LOW";
    }

    @Override
    public String toString() {
        return violationType + " - " + getFormattedFine() + " (" + status + ")";
    }
}