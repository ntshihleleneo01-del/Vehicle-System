package com.example.vehicless.controller;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.sql.*;
import java.time.LocalDate;

public class AddPolicyController {

    @FXML private ComboBox<VehicleItem> vehicleCombo;
    @FXML private TextField providerField;
    @FXML private TextField policyNumberField;
    @FXML private ComboBox<String> insuranceTypeCombo;
    @FXML private DatePicker startDatePicker;
    @FXML private DatePicker expiryDatePicker;
    @FXML private TextField premiumField;
    @FXML private Label statusLabel;

    private ObservableList<VehicleItem> vehicleList = FXCollections.observableArrayList();

    public static class VehicleItem {
        private int id;
        private String registration;
        private String make;
        private String model;
        private String owner;

        public VehicleItem(int id, String registration, String make, String model, String owner) {
            this.id = id;
            this.registration = registration;
            this.make = make;
            this.model = model;
            this.owner = owner;
        }

        public int getId() { return id; }
        public String getRegistration() { return registration; }
        public String getMake() { return make; }
        public String getModel() { return model; }
        public String getOwner() { return owner; }

        @Override
        public String toString() {
            return registration + " - " + make + " " + model + " (Owner: " + owner + ")";
        }
    }

    @FXML
    public void initialize() {
        insuranceTypeCombo.setItems(FXCollections.observableArrayList(
                "COMPREHENSIVE", "THIRD PARTY", "COLLISION"
        ));
        insuranceTypeCombo.setValue("COMPREHENSIVE");

        startDatePicker.setValue(LocalDate.now());
        expiryDatePicker.setValue(LocalDate.now().plusYears(1));

        loadVehicles();
    }

    private void loadVehicles() {
        String query = "SELECT v.vehicle_id, v.registration_number, v.make, v.model, " +
                "COALESCE(c.full_name, 'No Owner') as owner FROM vehicles v " +
                "LEFT JOIN customers c ON v.owner_id = c.customer_id ORDER BY v.registration_number";

        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {

            vehicleList.clear();
            while (rs.next()) {
                vehicleList.add(new VehicleItem(
                        rs.getInt("vehicle_id"),
                        rs.getString("registration_number"),
                        rs.getString("make"),
                        rs.getString("model"),
                        rs.getString("owner")
                ));
            }
            vehicleCombo.setItems(vehicleList);

        } catch (SQLException e) {
            statusLabel.setText("Error loading vehicles: " + e.getMessage());
        }
    }

    @FXML
    private void addPolicy() {
        VehicleItem selectedVehicle = vehicleCombo.getSelectionModel().getSelectedItem();
        if (selectedVehicle == null) {
            statusLabel.setText("Please select a vehicle");
            return;
        }

        if (providerField.getText().isEmpty() || policyNumberField.getText().isEmpty() || premiumField.getText().isEmpty()) {
            statusLabel.setText("Please fill all required fields");
            return;
        }

        double premium;
        try {
            premium = Double.parseDouble(premiumField.getText());
        } catch (NumberFormatException e) {
            statusLabel.setText("Invalid premium amount");
            return;
        }

        String query = "INSERT INTO insurance (vehicle_id, provider, policy_number, insurance_type, " +
                "start_date, expiry_date, premium_amount, status) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setInt(1, selectedVehicle.getId());
            pstmt.setString(2, providerField.getText());
            pstmt.setString(3, policyNumberField.getText());
            pstmt.setString(4, insuranceTypeCombo.getValue());
            pstmt.setDate(5, Date.valueOf(startDatePicker.getValue()));
            pstmt.setDate(6, Date.valueOf(expiryDatePicker.getValue()));
            pstmt.setDouble(7, premium);
            pstmt.setString(8, "ACTIVE");

            int result = pstmt.executeUpdate();
            if (result > 0) {
                statusLabel.setText("Policy added successfully!");

                new Thread(() -> {
                    try { Thread.sleep(1500); } catch (InterruptedException e) {}
                    javafx.application.Platform.runLater(() -> {
                        Stage stage = (Stage) premiumField.getScene().getWindow();
                        stage.close();
                    });
                }).start();
            }

        } catch (SQLException e) {
            if (e.getMessage().contains("unique constraint")) {
                statusLabel.setText("Policy number already exists!");
            } else {
                statusLabel.setText("Error adding policy: " + e.getMessage());
            }
        }
    }

    @FXML
    private void close() {
        Stage stage = (Stage) premiumField.getScene().getWindow();
        stage.close();
    }
}