package com.example.vehicless.controller;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;

import java.sql.*;
import java.time.LocalDate;

public class InsuranceController {

    @FXML private TableView<InsurancePolicy> insuranceTable;
    @FXML private TableColumn<InsurancePolicy, Integer> colId;
    @FXML private TableColumn<InsurancePolicy, String> colVehicleReg;
    @FXML private TableColumn<InsurancePolicy, String> colVehicleInfo;
    @FXML private TableColumn<InsurancePolicy, String> colProvider;
    @FXML private TableColumn<InsurancePolicy, String> colPolicyNumber;
    @FXML private TableColumn<InsurancePolicy, String> colType;
    @FXML private TableColumn<InsurancePolicy, LocalDate> colStartDate;
    @FXML private TableColumn<InsurancePolicy, LocalDate> colExpiryDate;
    @FXML private TableColumn<InsurancePolicy, Double> colPremium;
    @FXML private TableColumn<InsurancePolicy, String> colStatus;

    @FXML private Label totalActiveLabel;
    @FXML private Label totalExpiredLabel;
    @FXML private Label expiringSoonLabel;
    @FXML private Label totalPremiumLabel;
    @FXML private Label statusLabel;

    private ObservableList<InsurancePolicy> policyList = FXCollections.observableArrayList();
    private InsurancePolicy selectedPolicy;

    public static class InsurancePolicy {
        private int id;
        private int vehicleId;
        private String vehicleReg;
        private String vehicleInfo;
        private String provider;
        private String policyNumber;
        private String insuranceType;
        private LocalDate startDate;
        private LocalDate expiryDate;
        private double premium;
        private String status;

        public InsurancePolicy(int id, int vehicleId, String vehicleReg, String vehicleInfo,
                               String provider, String policyNumber, String insuranceType,
                               LocalDate startDate, LocalDate expiryDate, double premium, String status) {
            this.id = id;
            this.vehicleId = vehicleId;
            this.vehicleReg = vehicleReg;
            this.vehicleInfo = vehicleInfo;
            this.provider = provider;
            this.policyNumber = policyNumber;
            this.insuranceType = insuranceType;
            this.startDate = startDate;
            this.expiryDate = expiryDate;
            this.premium = premium;
            this.status = status;
        }

        public int getId() { return id; }
        public int getVehicleId() { return vehicleId; }
        public String getVehicleReg() { return vehicleReg; }
        public String getVehicleInfo() { return vehicleInfo; }
        public String getProvider() { return provider; }
        public String getPolicyNumber() { return policyNumber; }
        public String getType() { return insuranceType; }
        public LocalDate getStartDate() { return startDate; }
        public LocalDate getExpiryDate() { return expiryDate; }
        public double getPremium() { return premium; }
        public String getStatus() { return status; }
    }

    @FXML
    public void initialize() {
        setupTable();
        loadStatistics();
        loadInsurancePolicies();

        insuranceTable.getSelectionModel().selectedItemProperty().addListener(
                (obs, oldSelection, newSelection) -> {
                    selectedPolicy = newSelection;
                }
        );
    }

    private void setupTable() {
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colVehicleReg.setCellValueFactory(new PropertyValueFactory<>("vehicleReg"));
        colVehicleInfo.setCellValueFactory(new PropertyValueFactory<>("vehicleInfo"));
        colProvider.setCellValueFactory(new PropertyValueFactory<>("provider"));
        colPolicyNumber.setCellValueFactory(new PropertyValueFactory<>("policyNumber"));
        colType.setCellValueFactory(new PropertyValueFactory<>("type"));
        colStartDate.setCellValueFactory(new PropertyValueFactory<>("startDate"));
        colExpiryDate.setCellValueFactory(new PropertyValueFactory<>("expiryDate"));
        colPremium.setCellValueFactory(new PropertyValueFactory<>("premium"));
        colStatus.setCellValueFactory(new PropertyValueFactory<>("status"));

        insuranceTable.setItems(policyList);
    }

    private void loadStatistics() {
        try (Connection conn = DBConnection.getConnection()) {
            Statement stmt = conn.createStatement();

            ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM insurance WHERE status = 'ACTIVE'");
            if (rs.next()) totalActiveLabel.setText(String.valueOf(rs.getInt(1)));

            rs = stmt.executeQuery("SELECT COUNT(*) FROM insurance WHERE status = 'EXPIRED' OR expiry_date < CURRENT_DATE");
            if (rs.next()) totalExpiredLabel.setText(String.valueOf(rs.getInt(1)));

            rs = stmt.executeQuery("SELECT COUNT(*) FROM insurance WHERE expiry_date BETWEEN CURRENT_DATE AND CURRENT_DATE + INTERVAL '30 days'");
            if (rs.next()) expiringSoonLabel.setText(String.valueOf(rs.getInt(1)));

            rs = stmt.executeQuery("SELECT COALESCE(SUM(premium_amount), 0) FROM insurance WHERE status = 'ACTIVE'");
            if (rs.next()) totalPremiumLabel.setText("$" + String.format("%,.2f", rs.getDouble(1)));

        } catch (SQLException e) {
            statusLabel.setText("Error loading statistics: " + e.getMessage());
        }
    }

    private void loadInsurancePolicies() {
        String query = "SELECT i.*, v.registration_number, v.make, v.model FROM insurance i " +
                "JOIN vehicles v ON i.vehicle_id = v.vehicle_id ORDER BY i.expiry_date ASC";

        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {

            policyList.clear();
            while (rs.next()) {
                String vehicleInfo = rs.getString("make") + " " + rs.getString("model");
                String status = rs.getString("status");
                LocalDate expiryDate = rs.getDate("expiry_date").toLocalDate();

                if (expiryDate.isBefore(LocalDate.now())) {
                    status = "EXPIRED";
                } else if (expiryDate.isBefore(LocalDate.now().plusMonths(1))) {
                    status = "EXPIRING SOON";
                }

                policyList.add(new InsurancePolicy(
                        rs.getInt("id"),
                        rs.getInt("vehicle_id"),
                        rs.getString("registration_number"),
                        vehicleInfo,
                        rs.getString("provider"),
                        rs.getString("policy_number"),
                        rs.getString("insurance_type"),
                        rs.getDate("start_date").toLocalDate(),
                        expiryDate,
                        rs.getDouble("premium_amount"),
                        status
                ));
            }
            statusLabel.setText("Loaded " + policyList.size() + " policies");

        } catch (SQLException e) {
            statusLabel.setText("Error loading policies: " + e.getMessage());
        }
    }

    @FXML
    private void openAddPolicy() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/vehicless/add_policy.fxml"));
            Scene scene = new Scene(loader.load());
            Stage stage = new Stage();
            stage.setTitle("Add Insurance Policy");
            stage.setScene(scene);
            stage.setResizable(false);
            stage.showAndWait();
            refreshData();
        } catch (Exception e) {
            statusLabel.setText("Error opening add policy: " + e.getMessage());
        }
    }

    @FXML
    private void renewSelected() {
        if (selectedPolicy == null) {
            showAlert("No Selection", "Please select a policy to renew");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Renew Policy");
        confirm.setContentText("Renew policy for " + selectedPolicy.getVehicleReg() + " for one more year?");

        if (confirm.showAndWait().get() == ButtonType.OK) {
            LocalDate newExpiry = selectedPolicy.getExpiryDate().plusYears(1);
            String query = "UPDATE insurance SET expiry_date = ?, status = 'ACTIVE' WHERE id = ?";

            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement pstmt = conn.prepareStatement(query)) {

                pstmt.setDate(1, Date.valueOf(newExpiry));
                pstmt.setInt(2, selectedPolicy.getId());
                pstmt.executeUpdate();

                statusLabel.setText("Policy renewed until " + newExpiry);
                refreshData();

            } catch (SQLException e) {
                statusLabel.setText("Error renewing: " + e.getMessage());
            }
        }
    }

    @FXML
    private void deleteSelected() {
        if (selectedPolicy == null) {
            showAlert("No Selection", "Please select a policy to delete");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Delete Policy");
        confirm.setContentText("Delete policy for " + selectedPolicy.getVehicleReg() + "?");

        if (confirm.showAndWait().get() == ButtonType.OK) {
            String query = "DELETE FROM insurance WHERE id = ?";

            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement pstmt = conn.prepareStatement(query)) {

                pstmt.setInt(1, selectedPolicy.getId());
                pstmt.executeUpdate();

                statusLabel.setText("Policy deleted!");
                refreshData();

            } catch (SQLException e) {
                statusLabel.setText("Error deleting: " + e.getMessage());
            }
        }
    }

    @FXML
    private void viewExpiringPolicies() {
        StringBuilder expiring = new StringBuilder();
        expiring.append("POLICIES EXPIRING IN 30 DAYS\n");
        expiring.append("================================\n\n");

        for (InsurancePolicy p : policyList) {
            if (p.getStatus().equals("EXPIRING SOON")) {
                expiring.append("Vehicle: ").append(p.getVehicleReg())
                        .append("\n Provider: ").append(p.getProvider())
                        .append("\n Expires: ").append(p.getExpiryDate())
                        .append("\n Premium: $").append(p.getPremium())
                        .append("\n--------------------------------\n");
            }
        }

        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Expiring Policies");
        alert.setHeaderText("Policies expiring within 30 days");
        alert.setContentText(expiring.toString());
        alert.getDialogPane().setPrefWidth(500);
        alert.showAndWait();
    }

    @FXML
    private void generateReport() {
        StringBuilder report = new StringBuilder();
        report.append("INSURANCE REPORT\n");
        report.append("================================\n\n");
        report.append("Generated: ").append(LocalDate.now()).append("\n\n");
        report.append("STATISTICS:\n");
        report.append("Active Policies: ").append(totalActiveLabel.getText()).append("\n");
        report.append("Expired Policies: ").append(totalExpiredLabel.getText()).append("\n");
        report.append("Expiring Soon: ").append(expiringSoonLabel.getText()).append("\n");
        report.append("Total Premium: ").append(totalPremiumLabel.getText()).append("\n\n");
        report.append("ALL POLICIES:\n");
        report.append("================================\n");

        for (InsurancePolicy p : policyList) {
            report.append("ID: ").append(p.getId())
                    .append(" | ").append(p.getVehicleReg())
                    .append(" | ").append(p.getProvider())
                    .append(" | $").append(p.getPremium())
                    .append(" | Expires: ").append(p.getExpiryDate())
                    .append(" | ").append(p.getStatus())
                    .append("\n");
        }

        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Insurance Report");
        alert.setHeaderText("Complete Insurance Report");
        alert.setContentText(report.toString());
        alert.getDialogPane().setPrefWidth(600);
        alert.getDialogPane().setPrefHeight(500);
        alert.showAndWait();
    }

    @FXML
    private void refreshData() {
        loadStatistics();
        loadInsurancePolicies();
        statusLabel.setText("Data refreshed!");
    }

    @FXML
    private void handleLogout() {
        try {
            Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
            confirm.setTitle("Logout");
            confirm.setContentText("Are you sure you want to logout?");
            if (confirm.showAndWait().get() == ButtonType.OK) {
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/vehicless/login.fxml"));
                Scene scene = new Scene(loader.load());
                Stage stage = (Stage) statusLabel.getScene().getWindow();
                stage.setScene(scene);
                stage.setTitle("Login");
                stage.show();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void handleExit() {
        System.exit(0);
    }

    @FXML
    private void showAbout() {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("About");
        alert.setHeaderText("Insurance Management Module");
        alert.setContentText("Version 1.0\n\nManage all vehicle insurance policies.\n\n• Add new insurance policies\n• Track active and expired policies\n• Renew policies\n• Generate reports\n\n© 2024 Vehicle Identification System");
        alert.showAndWait();
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle(title);
        alert.setContentText(message);
        alert.showAndWait();
    }
}