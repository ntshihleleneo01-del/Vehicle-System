package com.example.vehicless.controller;

import com.example.vehicless.model.ServiceRecord;
import com.example.vehicless.model.Vehicle;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;

import java.sql.*;
import java.time.LocalDate;

public class WorkshopController {

    // Vehicle Table
    @FXML
    private TableView<Vehicle> vehicleTable;
    @FXML
    private TableColumn<Vehicle, Integer> colVehicleId;
    @FXML
    private TableColumn<Vehicle, String> colRegNo;
    @FXML
    private TableColumn<Vehicle, String> colMake;
    @FXML
    private TableColumn<Vehicle, String> colModel;
    @FXML
    private TableColumn<Vehicle, Integer> colYear;
    @FXML
    private TableColumn<Vehicle, String> colColor;
    @FXML
    private TableColumn<Vehicle, String> colOwnerName;
    @FXML
    private TableColumn<Vehicle, String> colVehicleStatus;

    @FXML
    private TextField searchVehicleField;
    @FXML
    private Label selectedVehicleLabel;

    // Service Form
    @FXML
    private DatePicker serviceDatePicker;
    @FXML
    private ComboBox<String> serviceTypeCombo;
    @FXML
    private TextArea descriptionArea;
    @FXML
    private TextField costField;
    @FXML
    private TextField workshopField;
    @FXML
    private TextField mechanicField;
    @FXML
    private DatePicker nextServiceDatePicker;

    // Service Table
    @FXML
    private TableView<ServiceRecord> serviceTable;
    @FXML
    private TableColumn<ServiceRecord, Integer> colServiceId;
    @FXML
    private TableColumn<ServiceRecord, LocalDate> colServiceDate;
    @FXML
    private TableColumn<ServiceRecord, String> colServiceType;
    @FXML
    private TableColumn<ServiceRecord, String> colServiceDesc;
    @FXML
    private TableColumn<ServiceRecord, Double> colServiceCost;
    @FXML
    private TableColumn<ServiceRecord, String> colServicePaymentStatus;
    @FXML
    private TableColumn<ServiceRecord, String> colWorkshopName;
    @FXML
    private TableColumn<ServiceRecord, String> colMechanicName;
    @FXML
    private TableColumn<ServiceRecord, LocalDate> colNextServiceDate;

    @FXML
    private Label statusLabel;
    @FXML
    private ProgressBar progressBar;

    private ObservableList<Vehicle> vehicleList = FXCollections.observableArrayList();
    private ObservableList<Vehicle> filteredVehicleList = FXCollections.observableArrayList();
    private ObservableList<ServiceRecord> serviceList = FXCollections.observableArrayList();
    private Vehicle selectedVehicle;
    private ServiceRecord selectedService;

    @FXML
    public void initialize() {
        setupTables();
        setupComboBox();
        loadVehicles();
        loadServiceHistory();

        vehicleTable.getSelectionModel().selectedItemProperty().addListener(
                (obs, oldSelection, newSelection) -> {
                    selectedVehicle = newSelection;
                    if (newSelection != null) {
                        selectedVehicleLabel.setText(newSelection.getRegistrationNumber() +
                                " - " + newSelection.getMake() + " " + newSelection.getModel() +
                                " (Owner: " + newSelection.getOwnerName() + ")");
                        loadServiceHistory();
                    } else {
                        selectedVehicleLabel.setText("None selected");
                    }
                }
        );

        serviceTable.getSelectionModel().selectedItemProperty().addListener(
                (obs, oldSelection, newSelection) -> {
                    selectedService = newSelection;
                    if (newSelection != null) {
                        populateServiceForm(newSelection);
                    }
                }
        );

        serviceDatePicker.setValue(LocalDate.now());
        nextServiceDatePicker.setValue(LocalDate.now().plusMonths(6));
        updateProgress(0);
    }

    private void setupTables() {
        // Vehicle Table
        colVehicleId.setCellValueFactory(new PropertyValueFactory<>("vehicleId"));
        colRegNo.setCellValueFactory(new PropertyValueFactory<>("registrationNumber"));
        colMake.setCellValueFactory(new PropertyValueFactory<>("make"));
        colModel.setCellValueFactory(new PropertyValueFactory<>("model"));
        colYear.setCellValueFactory(new PropertyValueFactory<>("year"));
        colColor.setCellValueFactory(new PropertyValueFactory<>("color"));
        colOwnerName.setCellValueFactory(new PropertyValueFactory<>("ownerName"));
        colVehicleStatus.setCellValueFactory(new PropertyValueFactory<>("status"));
        vehicleTable.setItems(filteredVehicleList);

        // Service Table
        colServiceId.setCellValueFactory(new PropertyValueFactory<>("serviceId"));
        colServiceDate.setCellValueFactory(new PropertyValueFactory<>("serviceDate"));
        colServiceType.setCellValueFactory(new PropertyValueFactory<>("serviceType"));
        colServiceDesc.setCellValueFactory(new PropertyValueFactory<>("description"));
        colServiceCost.setCellValueFactory(new PropertyValueFactory<>("cost"));
        colServicePaymentStatus.setCellValueFactory(new PropertyValueFactory<>("paymentStatus"));
        colWorkshopName.setCellValueFactory(new PropertyValueFactory<>("workshopName"));
        colMechanicName.setCellValueFactory(new PropertyValueFactory<>("mechanicName"));
        colNextServiceDate.setCellValueFactory(new PropertyValueFactory<>("nextServiceDate"));
        serviceTable.setItems(serviceList);
    }

    private void setupComboBox() {
        serviceTypeCombo.setItems(FXCollections.observableArrayList(
                "OIL CHANGE",
                "TUNE UP",
                "REPAIR",
                "INSPECTION",
                "TIRE ROTATION",
                "BRAKE SERVICE",
                "ENGINE SERVICE",
                "TRANSMISSION SERVICE",
                "BATTERY REPLACEMENT",
                "AC SERVICE",
                "COLLISION REPAIR",
                "PAINT JOB",
                "WHEEL ALIGNMENT",
                "FUEL SYSTEM SERVICE",
                "COOLANT FLUSH",
                "AIR FILTER CHANGE"
        ));
        serviceTypeCombo.setValue("OIL CHANGE");
    }

    private void loadVehicles() {
        String query = "SELECT v.*, c.full_name as owner_name FROM vehicles v " +
                "LEFT JOIN customers c ON v.owner_id = c.customer_id " +
                "ORDER BY v.vehicle_id";

        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {

            vehicleList.clear();
            while (rs.next()) {
                Vehicle vehicle = new Vehicle(
                        rs.getInt("vehicle_id"),
                        rs.getString("registration_number"),
                        rs.getString("make"),
                        rs.getString("model"),
                        rs.getInt("year"),
                        rs.getString("color") != null ? rs.getString("color") : "N/A",
                        rs.getString("owner_name") != null ? rs.getString("owner_name") : "No Owner",
                        rs.getString("status") != null ? rs.getString("status") : "ACTIVE"
                );
                vehicleList.add(vehicle);
            }

            filteredVehicleList.setAll(vehicleList);
            statusLabel.setText("Loaded " + vehicleList.size() + " vehicles");
            updateProgress(0.3);

        } catch (SQLException e) {
            statusLabel.setText("Error loading vehicles: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void loadServiceHistory() {
        if (selectedVehicle == null) {
            serviceList.clear();
            return;
        }

        String query = "SELECT * FROM service_record WHERE vehicle_id = ? ORDER BY service_date DESC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setInt(1, selectedVehicle.getVehicleId());
            ResultSet rs = pstmt.executeQuery();

            serviceList.clear();
            while (rs.next()) {
                ServiceRecord record = new ServiceRecord(
                        rs.getInt("service_id"),
                        rs.getInt("vehicle_id"),
                        rs.getDate("service_date").toLocalDate(),
                        rs.getString("service_type"),
                        rs.getString("description"),
                        rs.getDouble("cost"),
                        rs.getString("workshop_name"),
                        rs.getString("mechanic_name"),
                        rs.getDate("next_service_date") != null ? rs.getDate("next_service_date").toLocalDate() : null,
                        rs.getTimestamp("created_at").toLocalDateTime().toLocalDate()
                );
                // Set payment status for the record
                try {
                    String paymentStatus = rs.getString("payment_status");
                    if (paymentStatus != null) {
                        java.lang.reflect.Field field = ServiceRecord.class.getDeclaredField("paymentStatus");
                        field.setAccessible(true);
                        field.set(record, paymentStatus);
                    }
                } catch (Exception e) {
                    // Ignore
                }
                serviceList.add(record);
            }

            statusLabel.setText("Loaded " + serviceList.size() + " service records for " + selectedVehicle.getRegistrationNumber());
            updateProgress(0.6);

        } catch (SQLException e) {
            statusLabel.setText("Error loading service history: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void populateServiceForm(ServiceRecord record) {
        serviceDatePicker.setValue(record.getServiceDate());
        serviceTypeCombo.setValue(record.getServiceType());
        descriptionArea.setText(record.getDescription());
        costField.setText(String.valueOf(record.getCost()));
        workshopField.setText(record.getWorkshopName());
        mechanicField.setText(record.getMechanicName());
        nextServiceDatePicker.setValue(record.getNextServiceDate());
    }

    private void clearServiceForm() {
        serviceDatePicker.setValue(LocalDate.now());
        serviceTypeCombo.setValue("OIL CHANGE");
        descriptionArea.clear();
        costField.clear();
        workshopField.clear();
        mechanicField.clear();
        nextServiceDatePicker.setValue(LocalDate.now().plusMonths(6));
        selectedService = null;
    }

    @FXML
    private void addService() {
        if (selectedVehicle == null) {
            showAlert("No Vehicle Selected", "Please select a vehicle from the table first.");
            return;
        }

        if (costField.getText().isEmpty()) {
            showAlert("Missing Information", "Please enter the service cost.");
            return;
        }

        double cost;
        try {
            cost = Double.parseDouble(costField.getText());
        } catch (NumberFormatException e) {
            showAlert("Invalid Cost", "Please enter a valid number for cost.");
            return;
        }

        String query = "INSERT INTO service_record (vehicle_id, service_date, service_type, " +
                "description, cost, workshop_name, mechanic_name, next_service_date, payment_status) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, 'UNPAID')";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setInt(1, selectedVehicle.getVehicleId());
            pstmt.setDate(2, Date.valueOf(serviceDatePicker.getValue()));
            pstmt.setString(3, serviceTypeCombo.getValue());
            pstmt.setString(4, descriptionArea.getText());
            pstmt.setDouble(5, cost);
            pstmt.setString(6, workshopField.getText());
            pstmt.setString(7, mechanicField.getText());

            if (nextServiceDatePicker.getValue() != null) {
                pstmt.setDate(8, Date.valueOf(nextServiceDatePicker.getValue()));
            } else {
                pstmt.setNull(8, Types.DATE);
            }

            pstmt.executeUpdate();
            statusLabel.setText("Service record added successfully for " + selectedVehicle.getRegistrationNumber());
            loadServiceHistory();
            clearServiceForm();
            updateProgress(1.0);

            new Thread(() -> {
                try {
                    Thread.sleep(2000);
                } catch (InterruptedException e) {
                }
                javafx.application.Platform.runLater(() -> updateProgress(0.5));
            }).start();

        } catch (SQLException e) {
            statusLabel.setText("Error adding service record: " + e.getMessage());
            showAlert("Database Error", e.getMessage());
        }
    }

    @FXML
    private void updateService() {
        if (selectedService == null) {
            showAlert("No Selection", "Please select a service record to update");
            return;
        }

        String query = "UPDATE service_record SET service_date=?, service_type=?, description=?, " +
                "cost=?, workshop_name=?, mechanic_name=?, next_service_date=? WHERE service_id=?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setDate(1, Date.valueOf(serviceDatePicker.getValue()));
            pstmt.setString(2, serviceTypeCombo.getValue());
            pstmt.setString(3, descriptionArea.getText());
            pstmt.setDouble(4, Double.parseDouble(costField.getText()));
            pstmt.setString(5, workshopField.getText());
            pstmt.setString(6, mechanicField.getText());

            if (nextServiceDatePicker.getValue() != null) {
                pstmt.setDate(7, Date.valueOf(nextServiceDatePicker.getValue()));
            } else {
                pstmt.setNull(7, Types.DATE);
            }

            pstmt.setInt(8, selectedService.getServiceId());

            pstmt.executeUpdate();
            statusLabel.setText("Service record updated successfully!");
            loadServiceHistory();
            clearServiceForm();

        } catch (SQLException e) {
            statusLabel.setText("Error updating record: " + e.getMessage());
        }
    }

    @FXML
    private void deleteService() {
        if (selectedService == null) {
            showAlert("No Selection", "Please select a service record to delete");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirm Delete");
        confirm.setContentText("Delete this service record?");

        if (confirm.showAndWait().get() == ButtonType.OK) {
            String query = "DELETE FROM service_record WHERE service_id=?";

            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement pstmt = conn.prepareStatement(query)) {

                pstmt.setInt(1, selectedService.getServiceId());
                pstmt.executeUpdate();
                statusLabel.setText("Service record deleted!");
                loadServiceHistory();
                clearServiceForm();

            } catch (SQLException e) {
                statusLabel.setText("Error deleting record: " + e.getMessage());
            }
        }
    }

    @FXML
    private void searchVehicles() {
        String searchTerm = searchVehicleField.getText().toLowerCase().trim();
        if (searchTerm.isEmpty()) {
            filteredVehicleList.setAll(vehicleList);
            statusLabel.setText("Showing all " + vehicleList.size() + " vehicles");
            return;
        }

        ObservableList<Vehicle> filtered = FXCollections.observableArrayList();
        for (Vehicle v : vehicleList) {
            if (v.getRegistrationNumber().toLowerCase().contains(searchTerm) ||
                    v.getMake().toLowerCase().contains(searchTerm) ||
                    v.getModel().toLowerCase().contains(searchTerm) ||
                    (v.getOwnerName() != null && v.getOwnerName().toLowerCase().contains(searchTerm))) {
                filtered.add(v);
            }
        }
        filteredVehicleList.setAll(filtered);
        statusLabel.setText("Found " + filtered.size() + " matching vehicles");
    }

    @FXML
    private void resetSearch() {
        searchVehicleField.clear();
        filteredVehicleList.setAll(vehicleList);
        statusLabel.setText("Showing all " + vehicleList.size() + " vehicles");
    }

    @FXML
    private void refreshServiceHistory() {
        loadServiceHistory();
    }

    @FXML
    private void refreshAllData() {
        loadVehicles();
        if (selectedVehicle != null) {
            loadServiceHistory();
        }
        statusLabel.setText("All data refreshed!");
        updateProgress(0.7);
    }

    @FXML
    private void approveServicePayments() {
        String query = "SELECT s.*, v.registration_number, c.full_name as customer_name " +
                "FROM service_record s " +
                "JOIN vehicles v ON s.vehicle_id = v.vehicle_id " +
                "JOIN customers c ON v.owner_id = c.customer_id " +
                "WHERE s.payment_status = 'PENDING_APPROVAL'";

        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {

            StringBuilder pendingList = new StringBuilder();
            pendingList.append("Pending Service Payments for Approval:\n\n");

            while (rs.next()) {
                pendingList.append("ID: ").append(rs.getInt("service_id"))
                        .append(" | Vehicle: ").append(rs.getString("registration_number"))
                        .append(" | Owner: ").append(rs.getString("customer_name"))
                        .append(" | Service: ").append(rs.getString("service_type"))
                        .append(" | Amount: $").append(rs.getDouble("cost"))
                        .append(" | Method: ").append(rs.getString("payment_method"))
                        .append("\n");
            }

            if (pendingList.length() == 0) {
                showAlert("No Pending Payments", "There are no pending service payments to approve.");
                return;
            }

            TextInputDialog dialog = new TextInputDialog();
            dialog.setTitle("Approve Service Payment");
            dialog.setHeaderText(pendingList.toString());
            dialog.setContentText("Enter Service ID to approve:");

            dialog.showAndWait().ifPresent(idStr -> {
                try {
                    int serviceId = Integer.parseInt(idStr);
                    approveServicePayment(serviceId);
                } catch (NumberFormatException e) {
                    showAlert("Invalid ID", "Please enter a valid service ID");
                }
            });

        } catch (SQLException e) {
            statusLabel.setText("Error loading pending payments: " + e.getMessage());
        }
    }

    private void approveServicePayment(int serviceId) {
        String query = "UPDATE service_record SET payment_status = 'PAID', " +
                "approved_by = ?, approved_date = ? WHERE service_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setString(1, "Workshop");
            pstmt.setDate(2, Date.valueOf(LocalDate.now()));
            pstmt.setInt(3, serviceId);

            pstmt.executeUpdate();

            updateAuditLog("SERVICE", serviceId, "PAID", "Workshop");

            statusLabel.setText("Service payment approved successfully!");
            refreshAllData();

        } catch (SQLException e) {
            statusLabel.setText("Error approving payment: " + e.getMessage());
        }
    }

    private void updateAuditLog(String type, int transactionId, String status, String approvedBy) {
        String query = "UPDATE payment_audit SET payment_status = ?, " +
                "approved_by = ?, approved_date = ? " +
                "WHERE transaction_type = ? AND transaction_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setString(1, status);
            pstmt.setString(2, approvedBy);
            pstmt.setDate(3, Date.valueOf(LocalDate.now()));
            pstmt.setString(4, type);
            pstmt.setInt(5, transactionId);

            pstmt.executeUpdate();

        } catch (SQLException e) {
            System.err.println("Audit update error: " + e.getMessage());
        }
    }

    @FXML
    private void openInsuranceManagement() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/vehicless/insurance.fxml"));
            Scene scene = new Scene(loader.load());
            Stage stage = (Stage) statusLabel.getScene().getWindow();
            stage.setScene(scene);
            stage.setTitle("Insurance Management");
            stage.show();
        } catch (Exception e) {
            statusLabel.setText("Error opening insurance: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @FXML
    private void openQueryManagement() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/vehicless/queries.fxml"));
            Scene scene = new Scene(loader.load());
            Stage stage = (Stage) statusLabel.getScene().getWindow();
            stage.setScene(scene);
            stage.setTitle("Customer Query Management");
            stage.show();
        } catch (Exception e) {
            statusLabel.setText("Error opening queries: " + e.getMessage());
            e.printStackTrace();
        }
    }
    @FXML
    private void openPaymentCenter() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/vehicless/payment.fxml"));
            Scene scene = new Scene(loader.load());
            Stage stage = (Stage) statusLabel.getScene().getWindow();
            stage.setScene(scene);
            stage.setTitle("Workshop - Payment Center");  // Set explicit title
            stage.show();
        } catch (Exception e) {
            statusLabel.setText("Error opening payment center: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @FXML
    private void handleLogout() {
        try {
            Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
            confirm.setTitle("Logout");
            confirm.setHeaderText(null);
            confirm.setContentText("Are you sure you want to logout?");

            if (confirm.showAndWait().get() == ButtonType.OK) {
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/vehicless/login.fxml"));
                Scene scene = new Scene(loader.load());
                Stage stage = (Stage) statusLabel.getScene().getWindow();
                stage.setScene(scene);
                stage.setTitle("Vehicle Identification System - Login");
                stage.setResizable(false);
                stage.show();
            }
        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Logout Error", "Could not logout: " + e.getMessage());
        }
    }

    @FXML
    private void handleExit() {
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Exit");
        confirm.setHeaderText(null);
        confirm.setContentText("Are you sure you want to exit?");

        if (confirm.showAndWait().get() == ButtonType.OK) {
            System.exit(0);
        }
    }

    @FXML
    private void showAbout() {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("About");
        alert.setHeaderText("Workshop Module");
        alert.setContentText("Version 1.0\n\nManage vehicle service records.\n\n• View all registered vehicles\n• Add service records for any vehicle\n• Track service history\n• Schedule next service dates");
        alert.showAndWait();
    }

    private void updateProgress(double value) {
        if (progressBar != null) progressBar.setProgress(value);
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}