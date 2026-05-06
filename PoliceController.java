package com.example.vehicless.controller;

import com.example.vehicless.model.Vehicle;
import javafx.animation.FadeTransition;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.util.Duration;
import javafx.geometry.Insets;

import java.sql.*;
import java.time.LocalDate;

public class PoliceController {

    @FXML private TableView<Vehicle> vehicleTable;
    @FXML private TableColumn<Vehicle, Integer> colVehicleId;
    @FXML private TableColumn<Vehicle, String> colRegNo;
    @FXML private TableColumn<Vehicle, String> colMake;
    @FXML private TableColumn<Vehicle, String> colModel;
    @FXML private TableColumn<Vehicle, String> colOwner;
    @FXML private TableColumn<Vehicle, String> colStatus;

    @FXML private TextField searchField;
    @FXML private ComboBox<String> violationTypeCombo;
    @FXML private TextField fineAmountField;
    @FXML private TextField locationField;
    @FXML private TextArea descriptionArea;
    @FXML private Label selectedVehicleLabel;
    @FXML private Label selectedVehicleInfoLabel;
    @FXML private Label statusLabel;
    @FXML private ProgressBar progressBar;
    @FXML private ProgressIndicator progressIndicator;
    @FXML private VBox scrollContent;
    @FXML private Pagination pagination;
    @FXML private Button reportButton;

    private ObservableList<Vehicle> vehicleList = FXCollections.observableArrayList();
    private ObservableList<Vehicle> filteredList = FXCollections.observableArrayList();
    private Vehicle selectedVehicle;

    @FXML
    public void initialize() {
        setupTable();
        setupComboBox();
        loadVehicles();
        setupVisualEffects();
        setupPaginationAndScroll();
        updateProgress(0.3);
        statusLabel.setText("Ready");
    }

    private void setupTable() {
        colVehicleId.setCellValueFactory(new PropertyValueFactory<>("vehicleId"));
        colRegNo.setCellValueFactory(new PropertyValueFactory<>("registrationNumber"));
        colMake.setCellValueFactory(new PropertyValueFactory<>("make"));
        colModel.setCellValueFactory(new PropertyValueFactory<>("model"));
        colOwner.setCellValueFactory(new PropertyValueFactory<>("ownerName"));
        colStatus.setCellValueFactory(new PropertyValueFactory<>("status"));

        vehicleTable.setItems(filteredList);

        vehicleTable.getSelectionModel().selectedItemProperty().addListener(
                (obs, oldSelection, newSelection) -> {
                    selectedVehicle = newSelection;
                    if (newSelection != null) {
                        selectedVehicleLabel.setText(newSelection.getRegistrationNumber() +
                                " - " + newSelection.getMake() + " " + newSelection.getModel());
                        if (selectedVehicleInfoLabel != null) {
                            selectedVehicleInfoLabel.setText(newSelection.getRegistrationNumber());
                        }
                    } else {
                        selectedVehicleLabel.setText("None selected");
                        if (selectedVehicleInfoLabel != null) {
                            selectedVehicleInfoLabel.setText("None selected");
                        }
                    }
                }
        );
    }

    private void setupComboBox() {
        violationTypeCombo.setItems(FXCollections.observableArrayList(
                "SPEEDING", "RED LIGHT", "PARKING", "DRUNK DRIVING",
                "NO INSURANCE", "EXPIRED REGISTRATION", "RECKLESS DRIVING"
        ));
        violationTypeCombo.setValue("SPEEDING");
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

            filteredList.setAll(vehicleList);
            statusLabel.setText("Loaded " + vehicleList.size() + " vehicles");
            updateProgress(0.7);

        } catch (SQLException e) {
            statusLabel.setText("Error loading vehicles: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @FXML
    private void searchVehicle() {
        String searchTerm = searchField.getText().toLowerCase().trim();
        if (searchTerm.isEmpty()) {
            filteredList.setAll(vehicleList);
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
        filteredList.setAll(filtered);
        statusLabel.setText("Found " + filtered.size() + " matching vehicles");
    }

    @FXML
    private void resetSearch() {
        searchField.clear();
        filteredList.setAll(vehicleList);
        statusLabel.setText("Showing all " + vehicleList.size() + " vehicles");
    }

    @FXML
    private void addViolation() {
        if (selectedVehicle == null) {
            showAlert("No Vehicle Selected", "Please select a vehicle from the table first.");
            return;
        }

        if (fineAmountField.getText().isEmpty()) {
            showAlert("Missing Information", "Please enter the fine amount.");
            return;
        }

        double fineAmount;
        try {
            fineAmount = Double.parseDouble(fineAmountField.getText());
            if (fineAmount < 0) throw new NumberFormatException();
        } catch (NumberFormatException e) {
            showAlert("Invalid Amount", "Please enter a valid fine amount.");
            return;
        }

        String location = locationField.getText().trim();
        if (location.isEmpty()) location = "Unknown Location";

        String description = descriptionArea.getText().trim();
        if (description.isEmpty()) description = "No description provided";

        String query = "INSERT INTO violations (vehicle_id, violation_date, violation_type, " +
                "fine_amount, status, location, description, officer_name, payment_status) " +
                "VALUES (?, ?, ?, ?, 'UNPAID', ?, ?, ?, 'UNPAID')";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setInt(1, selectedVehicle.getVehicleId());
            pstmt.setDate(2, Date.valueOf(LocalDate.now()));
            pstmt.setString(3, violationTypeCombo.getValue());
            pstmt.setDouble(4, fineAmount);
            pstmt.setString(5, location);
            pstmt.setString(6, description);
            pstmt.setString(7, "Police Officer");

            pstmt.executeUpdate();
            statusLabel.setText("Violation registered successfully!");

            fineAmountField.clear();
            locationField.clear();
            descriptionArea.clear();
            violationTypeCombo.setValue("SPEEDING");
            updateProgress(0.4);

            showAlert("Success", "Violation has been registered.");

        } catch (SQLException e) {
            statusLabel.setText("Error registering violation: " + e.getMessage());
            showAlert("Database Error", e.getMessage());
        }
    }

    @FXML
    private void viewViolations() {
        if (selectedVehicle == null) {
            showAlert("No Vehicle Selected", "Please select a vehicle first.");
            return;
        }

        StringBuilder violations = new StringBuilder();
        String query = "SELECT violation_type, violation_date, fine_amount, status, payment_status " +
                "FROM violations WHERE vehicle_id = ? ORDER BY violation_date DESC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setInt(1, selectedVehicle.getVehicleId());
            ResultSet rs = pstmt.executeQuery();

            boolean hasViolations = false;
            violations.append("Violations for ").append(selectedVehicle.getRegistrationNumber()).append(":\n\n");

            while (rs.next()) {
                hasViolations = true;
                violations.append("• ").append(rs.getString("violation_type"))
                        .append(" - $").append(rs.getDouble("fine_amount"))
                        .append("\n  Date: ").append(rs.getDate("violation_date"))
                        .append("\n  Status: ").append(rs.getString("status"))
                        .append(" | Payment: ").append(rs.getString("payment_status"))
                        .append("\n\n");
            }

            if (!hasViolations) {
                violations.append("No violations recorded for this vehicle.");
            }

            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Vehicle Violations");
            alert.setHeaderText(null);
            alert.setContentText(violations.toString());
            alert.getDialogPane().setPrefWidth(500);
            alert.showAndWait();

        } catch (SQLException e) {
            statusLabel.setText("Error loading violations: " + e.getMessage());
        }
    }

    @FXML
    private void generateReport() {
        if (selectedVehicle == null) {
            showAlert("No Vehicle Selected", "Please select a vehicle to generate report.");
            return;
        }

        String report = "VEHICLE IDENTIFICATION REPORT\n";
        report += "================================\n\n";
        report += "Registration: " + selectedVehicle.getRegistrationNumber() + "\n";
        report += "Make/Model: " + selectedVehicle.getMake() + " " + selectedVehicle.getModel() + "\n";
        report += "Owner: " + selectedVehicle.getOwnerName() + "\n";
        report += "Status: " + selectedVehicle.getStatus() + "\n\n";
        report += "Report generated: " + LocalDate.now() + "\n";
        report += "Authority: Police Department";

        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Vehicle Report");
        alert.setHeaderText("Complete Vehicle Report");
        alert.setContentText(report);
        alert.getDialogPane().setPrefWidth(400);
        alert.showAndWait();
    }

    @FXML
    private void refreshData() {
        loadVehicles();
        statusLabel.setText("Data refreshed!");
        updateProgress(0.5);
    }

    @FXML
    private void openPaymentCenter() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/vehicless/payment.fxml"));
            Scene scene = new Scene(loader.load());
            Stage stage = (Stage) statusLabel.getScene().getWindow();
            stage.setScene(scene);
            stage.setTitle("Police - Payment Center");
            stage.show();
        } catch (Exception e) {
            statusLabel.setText("Error opening payment center: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void setupVisualEffects() {
        DropShadow dropShadow = new DropShadow();
        dropShadow.setRadius(12);
        dropShadow.setOffsetX(2);
        dropShadow.setOffsetY(4);
        dropShadow.setColor(javafx.scene.paint.Color.rgb(0, 0, 0, 0.25));
        reportButton.setEffect(dropShadow);

        FadeTransition fadeTransition = new FadeTransition(Duration.seconds(1.2), reportButton);
        fadeTransition.setFromValue(1.0);
        fadeTransition.setToValue(0.5);
        fadeTransition.setCycleCount(FadeTransition.INDEFINITE);
        fadeTransition.setAutoReverse(true);
        fadeTransition.play();
    }

    private void setupPaginationAndScroll() {
        // Initialize scrollContent if null
        if (scrollContent == null) {
            scrollContent = new VBox();
        }

        if (scrollContent != null) {
            scrollContent.getChildren().clear();

            for (int i = 1; i <= 25; i++) {
                Label recordLabel = new Label("Police Record #" + i +
                        " - Vehicle Check Report - " + LocalDate.now().minusDays(i));
                recordLabel.setPadding(new Insets(6));
                recordLabel.setStyle("-fx-background-color: #faf5ff; -fx-border-color: #d4af37; -fx-border-width: 0 0 1 0;");
                scrollContent.getChildren().add(recordLabel);
            }
        }

        // Only setup pagination if it exists in FXML
        if (pagination != null) {
            pagination.setPageCount(5);
            pagination.setCurrentPageIndex(0);
            pagination.setPageFactory(pageIndex -> {
                VBox pageContent = new VBox(8);
                pageContent.setPadding(new Insets(10));
                Label pageLabel = new Label("Page " + (pageIndex + 1) + " of 5 - Police Records");
                pageLabel.setStyle("-fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: #9b59b6;");
                pageContent.getChildren().add(pageLabel);

                String[] categories = {"Theft Reports", "Accident Reports", "Violation Records", "Stolen Vehicles", "Recovered Vehicles"};
                for (int i = 1; i <= 3; i++) {
                    Label item = new Label("  • " + categories[(pageIndex * 3 + i - 1) % categories.length]);
                    item.setStyle("-fx-font-size: 12px; -fx-text-fill: #2c1a4a;");
                    pageContent.getChildren().add(item);
                }
                return pageContent;
            });
        }
    }

    private void updateProgress(double value) {
        if (progressBar != null) progressBar.setProgress(value);
        if (progressIndicator != null) progressIndicator.setProgress(value);
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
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
        alert.setHeaderText("Police Module");
        alert.setContentText("Version 1.0\n\nLaw enforcement vehicle management system.\n\n• Register violations\n• View vehicle history\n• Generate reports");
        alert.showAndWait();
    }
}