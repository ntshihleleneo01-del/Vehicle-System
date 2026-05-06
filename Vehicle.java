package com.example.vehicless.model;

import java.time.LocalDate;

public class Vehicle {
    private int vehicleId;
    private String registrationNumber;
    private String make;
    private String model;
    private int year;
    private String color;
    private String engineNumber;
    private String chassisNumber;
    private int ownerId;
    private String ownerName;
    private String status;
    private LocalDate registrationDate;

    // Full Constructor
    public Vehicle(int vehicleId, String registrationNumber, String make, String model,
                   int year, String color, String engineNumber, String chassisNumber,
                   int ownerId, String ownerName, String status, LocalDate registrationDate) {
        this.vehicleId = vehicleId;
        this.registrationNumber = registrationNumber;
        this.make = make;
        this.model = model;
        this.year = year;
        this.color = color;
        this.engineNumber = engineNumber;
        this.chassisNumber = chassisNumber;
        this.ownerId = ownerId;
        this.ownerName = ownerName;
        this.status = status;
        this.registrationDate = registrationDate;
    }

    // Simplified Constructor (for display)
    public Vehicle(int vehicleId, String registrationNumber, String make, String model,
                   int year, String color, String ownerName, String status) {
        this.vehicleId = vehicleId;
        this.registrationNumber = registrationNumber;
        this.make = make;
        this.model = model;
        this.year = year;
        this.color = color;
        this.ownerName = ownerName;
        this.status = status;
        this.registrationDate = LocalDate.now();
    }

    // Constructor for new vehicle
    public Vehicle(String registrationNumber, String make, String model,
                   int year, String color, int ownerId) {
        this.registrationNumber = registrationNumber;
        this.make = make;
        this.model = model;
        this.year = year;
        this.color = color;
        this.ownerId = ownerId;
        this.status = "ACTIVE";
        this.registrationDate = LocalDate.now();
    }

    // Getters
    public int getVehicleId() { return vehicleId; }
    public String getRegistrationNumber() { return registrationNumber; }
    public String getMake() { return make; }
    public String getModel() { return model; }
    public int getYear() { return year; }
    public String getColor() { return color; }
    public String getEngineNumber() { return engineNumber; }
    public String getChassisNumber() { return chassisNumber; }
    public int getOwnerId() { return ownerId; }
    public String getOwnerName() { return ownerName; }
    public String getStatus() { return status; }
    public LocalDate getRegistrationDate() { return registrationDate; }

    // Setters
    public void setVehicleId(int vehicleId) { this.vehicleId = vehicleId; }
    public void setRegistrationNumber(String registrationNumber) { this.registrationNumber = registrationNumber; }
    public void setMake(String make) { this.make = make; }
    public void setModel(String model) { this.model = model; }
    public void setYear(int year) { this.year = year; }
    public void setColor(String color) { this.color = color; }
    public void setEngineNumber(String engineNumber) { this.engineNumber = engineNumber; }
    public void setChassisNumber(String chassisNumber) { this.chassisNumber = chassisNumber; }
    public void setOwnerId(int ownerId) { this.ownerId = ownerId; }
    public void setOwnerName(String ownerName) { this.ownerName = ownerName; }
    public void setStatus(String status) { this.status = status; }
    public void setRegistrationDate(LocalDate registrationDate) { this.registrationDate = registrationDate; }

    // Helper methods
    public String getFullName() {
        return make + " " + model + " (" + year + ")";
    }

    public boolean isActive() {
        return "ACTIVE".equals(status);
    }

    public boolean isStolen() {
        return "STOLEN".equals(status);
    }

    @Override
    public String toString() {
        return registrationNumber + " - " + make + " " + model;
    }
}