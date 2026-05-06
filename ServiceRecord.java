package com.example.vehicless.model;

import java.time.LocalDate;

public class ServiceRecord {
    private int serviceId;
    private int vehicleId;
    private LocalDate serviceDate;
    private String serviceType;
    private String description;
    private double cost;
    private String workshopName;
    private String mechanicName;
    private LocalDate nextServiceDate;
    private LocalDate createdAt;
    private String paymentStatus;  // ← ADD THIS FIELD
    private String paymentMethod;   // ← ADD THIS FIELD
    private LocalDate paymentDate;  // ← ADD THIS FIELD
    private String approvedBy;      // ← ADD THIS FIELD
    private LocalDate approvedDate; // ← ADD THIS FIELD

    // Full Constructor
    public ServiceRecord(int serviceId, int vehicleId, LocalDate serviceDate,
                         String serviceType, String description, double cost,
                         String workshopName, String mechanicName,
                         LocalDate nextServiceDate, LocalDate createdAt) {
        this.serviceId = serviceId;
        this.vehicleId = vehicleId;
        this.serviceDate = serviceDate;
        this.serviceType = serviceType;
        this.description = description;
        this.cost = cost;
        this.workshopName = workshopName;
        this.mechanicName = mechanicName;
        this.nextServiceDate = nextServiceDate;
        this.createdAt = createdAt;
        this.paymentStatus = "UNPAID";  // Default value
    }

    // Constructor with payment status
    public ServiceRecord(int serviceId, int vehicleId, LocalDate serviceDate,
                         String serviceType, String description, double cost,
                         String workshopName, String mechanicName,
                         LocalDate nextServiceDate, LocalDate createdAt,
                         String paymentStatus) {
        this(serviceId, vehicleId, serviceDate, serviceType, description, cost,
                workshopName, mechanicName, nextServiceDate, createdAt);
        this.paymentStatus = paymentStatus;
    }

    // Constructor for new service record
    public ServiceRecord(int vehicleId, LocalDate serviceDate, String serviceType,
                         String description, double cost, String workshopName,
                         String mechanicName, LocalDate nextServiceDate) {
        this.vehicleId = vehicleId;
        this.serviceDate = serviceDate;
        this.serviceType = serviceType;
        this.description = description;
        this.cost = cost;
        this.workshopName = workshopName;
        this.mechanicName = mechanicName;
        this.nextServiceDate = nextServiceDate;
        this.createdAt = LocalDate.now();
        this.paymentStatus = "UNPAID";
    }

    // Getters
    public int getServiceId() { return serviceId; }
    public int getVehicleId() { return vehicleId; }
    public LocalDate getServiceDate() { return serviceDate; }
    public String getServiceType() { return serviceType; }
    public String getDescription() { return description; }
    public double getCost() { return cost; }
    public String getWorkshopName() { return workshopName; }
    public String getMechanicName() { return mechanicName; }
    public LocalDate getNextServiceDate() { return nextServiceDate; }
    public LocalDate getCreatedAt() { return createdAt; }
    public String getPaymentStatus() { return paymentStatus; }  // ← ADD GETTER
    public String getPaymentMethod() { return paymentMethod; }
    public LocalDate getPaymentDate() { return paymentDate; }
    public String getApprovedBy() { return approvedBy; }
    public LocalDate getApprovedDate() { return approvedDate; }

    // Setters
    public void setServiceId(int serviceId) { this.serviceId = serviceId; }
    public void setVehicleId(int vehicleId) { this.vehicleId = vehicleId; }
    public void setServiceDate(LocalDate serviceDate) { this.serviceDate = serviceDate; }
    public void setServiceType(String serviceType) { this.serviceType = serviceType; }
    public void setDescription(String description) { this.description = description; }
    public void setCost(double cost) { this.cost = cost; }
    public void setWorkshopName(String workshopName) { this.workshopName = workshopName; }
    public void setMechanicName(String mechanicName) { this.mechanicName = mechanicName; }
    public void setNextServiceDate(LocalDate nextServiceDate) { this.nextServiceDate = nextServiceDate; }
    public void setPaymentStatus(String paymentStatus) { this.paymentStatus = paymentStatus; }  // ← ADD SETTER
    public void setPaymentMethod(String paymentMethod) { this.paymentMethod = paymentMethod; }
    public void setPaymentDate(LocalDate paymentDate) { this.paymentDate = paymentDate; }
    public void setApprovedBy(String approvedBy) { this.approvedBy = approvedBy; }
    public void setApprovedDate(LocalDate approvedDate) { this.approvedDate = approvedDate; }

    // Helper methods
    public boolean isServiceDue() {
        if (nextServiceDate == null) return false;
        return LocalDate.now().isAfter(nextServiceDate) || LocalDate.now().equals(nextServiceDate);
    }

    public String getFormattedCost() {
        return String.format("$%.2f", cost);
    }

    public boolean isPaid() {
        return "PAID".equals(paymentStatus);
    }

    @Override
    public String toString() {
        return serviceType + " on " + serviceDate + " - $" + cost;
    }
}