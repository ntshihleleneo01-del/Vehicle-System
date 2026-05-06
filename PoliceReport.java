package com.example.vehicless.model;

import java.time.LocalDate;

public class PoliceReport {
    private int reportId;
    private int vehicleId;
    private LocalDate reportDate;
    private String reportType;
    private String description;
    private String officerName;
    private String officerBadge;
    private String location;
    private String status;
    private LocalDate createdAt;

    // Constructor
    public PoliceReport(int reportId, int vehicleId, LocalDate reportDate,
                        String reportType, String description, String officerName,
                        String officerBadge, String location, String status, LocalDate createdAt) {
        this.reportId = reportId;
        this.vehicleId = vehicleId;
        this.reportDate = reportDate;
        this.reportType = reportType;
        this.description = description;
        this.officerName = officerName;
        this.officerBadge = officerBadge;
        this.location = location;
        this.status = status;
        this.createdAt = createdAt;
    }

    // Constructor for new report
    public PoliceReport(int vehicleId, String reportType, String description,
                        String officerName, String officerBadge, String location) {
        this.vehicleId = vehicleId;
        this.reportDate = LocalDate.now();
        this.reportType = reportType;
        this.description = description;
        this.officerName = officerName;
        this.officerBadge = officerBadge;
        this.location = location;
        this.status = "OPEN";
        this.createdAt = LocalDate.now();
    }

    // Getters
    public int getReportId() { return reportId; }
    public int getVehicleId() { return vehicleId; }
    public LocalDate getReportDate() { return reportDate; }
    public String getReportType() { return reportType; }
    public String getDescription() { return description; }
    public String getOfficerName() { return officerName; }
    public String getOfficerBadge() { return officerBadge; }
    public String getLocation() { return location; }
    public String getStatus() { return status; }
    public LocalDate getCreatedAt() { return createdAt; }

    // Setters
    public void setReportId(int reportId) { this.reportId = reportId; }
    public void setVehicleId(int vehicleId) { this.vehicleId = vehicleId; }
    public void setReportDate(LocalDate reportDate) { this.reportDate = reportDate; }
    public void setReportType(String reportType) { this.reportType = reportType; }
    public void setDescription(String description) { this.description = description; }
    public void setOfficerName(String officerName) { this.officerName = officerName; }
    public void setOfficerBadge(String officerBadge) { this.officerBadge = officerBadge; }
    public void setLocation(String location) { this.location = location; }
    public void setStatus(String status) { this.status = status; }

    // Helper methods
    public boolean isOpen() {
        return "OPEN".equals(status);
    }

    public String getReportIcon() {
        switch (reportType) {
            case "THEFT": return "🚨";
            case "ACCIDENT": return "💥";
            case "STOLEN": return "🔒";
            case "RECOVERED": return "✅";
            default: return "📋";
        }
    }

    @Override
    public String toString() {
        return getReportIcon() + " " + reportType + " - " + reportDate;
    }
}