package com.example.vehicless.controller;

import com.example.vehicless.model.Vehicle;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.GridPane;
import javafx.stage.Stage;

import java.sql.*;
import java.time.LocalDate;

public class VehicleController {

    @FXML private TextField regNoField;
    @FXML private TextField makeField;
    @FXML private TextField modelField;
    @FXML private TextField yearField;
    @FXML private TextField colorField;
    @FXML private ComboBox<CustomerItem> ownerCombo;
    @FXML private ComboBox<String> statusCombo;
    @FXML private TextField searchVehicleField;
    @FXML private Button addNewCustomerBtn;

    @FXML private TableView<Vehicle> vehicleTable;
    @FXML private TableColumn<Vehicle, String> colRegNo;
    @FXML private TableColumn<Vehicle, String> colMake;
    @FXML private TableColumn<Vehicle, String> colModel;
    @FXML private TableColumn<Vehicle, Integer> colYear;
    @FXML private TableColumn<Vehicle, String> colColor;
    @FXML private TableColumn<Vehicle, String> colOwner;
    @FXML private TableColumn<Vehicle, String> colVehicleStatus;

    @FXML private Label statusLabel;

    private ObservableList<Vehicle> vehicleList = FXCollections.observableArrayList();
    private ObservableList<Vehicle> filteredList = FXCollections.observableArrayList();
    private ObservableList<CustomerItem> customerList = FXCollections.observableArrayList();
    private Vehicle selectedVehicle;

    // Customer item class for ComboBox
    public static class CustomerItem {
        private int id;
        private String name;
        private String email;
        private String phone;
        private String address;

        public CustomerItem(int id, String name, String email, String phone, String address) {
            this.id = id;
            this.name = name;
            this.email = email;
            this.phone = phone;
            this.address = address;
        }

        public int getId() { return id; }
        public String getName() { return name; }
        public String getEmail() { return email; }
        public String getPhone() { return phone; }
        public String getAddress() { return address; }

        @Override
        public String toString() {
            return name + " (" + email + ")";
        }
    }

    @FXML
    public void initialize() {
        setupTable();
        setupComboBoxes();
        loadCustomers();
        refreshVehicleData();

        vehicleTable.getSelectionModel().selectedItemProperty().addListener(
                (obs, oldSelection, newSelection) -> {
                    selectedVehicle = newSelection;
                    if (newSelection != null) {
                        populateForm(newSelection);
                    }
                }
        );

        searchVehicleField.textProperty().addListener((obs, oldVal, newVal) -> searchVehicles());
    }

    private void setupTable() {
        colRegNo.setCellValueFactory(new PropertyValueFactory<>("registrationNumber"));
        colMake.setCellValueFactory(new PropertyValueFactory<>("make"));
        colModel.setCellValueFactory(new PropertyValueFactory<>("model"));
        colYear.setCellValueFactory(new PropertyValueFactory<>("year"));
        colColor.setCellValueFactory(new PropertyValueFactory<>("color"));
        colOwner.setCellValueFactory(new PropertyValueFactory<>("ownerName"));
        colVehicleStatus.setCellValueFactory(new PropertyValueFactory<>("status"));

        vehicleTable.setItems(filteredList);
    }

    private void setupComboBoxes() {
        statusCombo.setItems(FXCollections.observableArrayList(
                "ACTIVE", "STOLEN", "ACCIDENT", "SERVICE", "INSURED"
        ));
        statusCombo.setValue("ACTIVE");
    }

    // Load customers from database
    private void loadCustomers() {
        String query = "SELECT c.customer_id, c.full_name, c.email, c.phone, c.address FROM customers c " +
                "ORDER BY c.full_name";

        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {

            customerList.clear();

            while (rs.next()) {
                customerList.add(new CustomerItem(
                        rs.getInt("customer_id"),
                        rs.getString("full_name"),
                        rs.getString("email") != null ? rs.getString("email") : "No email",
                        rs.getString("phone") != null ? rs.getString("phone") : "No phone",
                        rs.getString("address") != null ? rs.getString("address") : "No address"
                ));
            }

            ownerCombo.setItems(customerList);

            if (!customerList.isEmpty()) {
                ownerCombo.getSelectionModel().selectFirst();
                statusLabel.setText("Loaded " + customerList.size() + " customers");
            } else {
                statusLabel.setText("No customers found. Click 'New Customer' to add one.");
            }

        } catch (SQLException e) {
            statusLabel.setText("Error loading customers: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @FXML
    private void openAddCustomerDialog() {
        // Create dialog
        Dialog<CustomerItem> dialog = new Dialog<>();
        dialog.setTitle("Add New Customer");
        dialog.setHeaderText("Create a new customer account");

        // Set the button types
        ButtonType addButtonType = new ButtonType("Add Customer", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(addButtonType, ButtonType.CANCEL);

        // Create form fields
        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setStyle("-fx-padding: 20;");

        TextField nameField = new TextField();
        nameField.setPromptText("Full Name *");
        TextField emailField = new TextField();
        emailField.setPromptText("Email *");
        TextField phoneField = new TextField();
        phoneField.setPromptText("Phone Number");
        TextField addressField = new TextField();
        addressField.setPromptText("Address");
        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Password for login *");

        grid.add(new Label("Full Name:"), 0, 0);
        grid.add(nameField, 1, 0);
        grid.add(new Label("Email:"), 0, 1);
        grid.add(emailField, 1, 1);
        grid.add(new Label("Phone:"), 0, 2);
        grid.add(phoneField, 1, 2);
        grid.add(new Label("Address:"), 0, 3);
        grid.add(addressField, 1, 3);
        grid.add(new Label("Password:"), 0, 4);
        grid.add(passwordField, 1, 4);

        dialog.getDialogPane().setContent(grid);

        // Convert the result
        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == addButtonType) {
                String name = nameField.getText().trim();
                String email = emailField.getText().trim();
                String phone = phoneField.getText().trim();
                String address = addressField.getText().trim();
                String password = passwordField.getText().trim();

                if (name.isEmpty() || email.isEmpty() || password.isEmpty()) {
                    showAlert("Missing Information", "Name, Email, and Password are required!");
                    return null;
                }

                return addCustomerToDatabase(name, email, phone, address, password);
            }
            return null;
        });

        dialog.showAndWait().ifPresent(newCustomer -> {
            // Add to combo box and select it
            customerList.add(newCustomer);
            ownerCombo.setItems(customerList);
            ownerCombo.getSelectionModel().select(newCustomer);
            statusLabel.setText("New customer added: " + newCustomer.getName());
        });
    }

    private CustomerItem addCustomerToDatabase(String name, String email, String phone, String address, String password) {
        try (Connection conn = DBConnection.getConnection()) {
            // First, create user account
            String userQuery = "INSERT INTO users (username, password, role) VALUES (?, ?, ?) RETURNING id";
            PreparedStatement userStmt = conn.prepareStatement(userQuery);
            userStmt.setString(1, email.split("@")[0]); // Use email prefix as username
            userStmt.setString(2, password);
            userStmt.setString(3, "CUSTOMER");

            ResultSet rs = userStmt.executeQuery();
            int userId = -1;
            if (rs.next()) {
                userId = rs.getInt("id");
            }

            if (userId == -1) {
                showAlert("Error", "Could not create user account");
                return null;
            }

            // Then, create customer record
            String customerQuery = "INSERT INTO customers (user_id, full_name, address, phone, email) " +
                    "VALUES (?, ?, ?, ?, ?) RETURNING customer_id";
            PreparedStatement customerStmt = conn.prepareStatement(customerQuery);
            customerStmt.setInt(1, userId);
            customerStmt.setString(2, name);
            customerStmt.setString(3, address);
            customerStmt.setString(4, phone);
            customerStmt.setString(5, email);

            rs = customerStmt.executeQuery();
            int customerId = -1;
            if (rs.next()) {
                customerId = rs.getInt("customer_id");
            }

            if (customerId != -1) {
                return new CustomerItem(customerId, name, email, phone, address);
            }

        } catch (SQLException e) {
            if (e.getMessage().contains("unique constraint")) {
                showAlert("Duplicate", "A user with this email already exists!");
            } else {
                showAlert("Database Error", e.getMessage());
            }
            e.printStackTrace();
        }
        return null;
    }

    @FXML
    public void refreshVehicleData() {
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

        } catch (SQLException e) {
            statusLabel.setText("Error loading vehicles: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void searchVehicles() {
        String searchTerm = searchVehicleField.getText().toLowerCase().trim();
        if (searchTerm.isEmpty()) {
            filteredList.setAll(vehicleList);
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
        statusLabel.setText("Found " + filtered.size() + " vehicles");
    }

    private void populateForm(Vehicle vehicle) {
        regNoField.setText(vehicle.getRegistrationNumber());
        makeField.setText(vehicle.getMake());
        modelField.setText(vehicle.getModel());
        yearField.setText(String.valueOf(vehicle.getYear()));
        colorField.setText(vehicle.getColor());
        statusCombo.setValue(vehicle.getStatus());

        // Find and select the owner in combo box
        String ownerName = vehicle.getOwnerName();
        if (ownerName != null && !ownerName.equals("No Owner")) {
            for (CustomerItem customer : customerList) {
                if (customer.getName().equals(ownerName)) {
                    ownerCombo.getSelectionModel().select(customer);
                    break;
                }
            }
        }
    }

    private void clearForm() {
        regNoField.clear();
        makeField.clear();
        modelField.clear();
        yearField.clear();
        colorField.clear();
        statusCombo.setValue("ACTIVE");
        if (!customerList.isEmpty()) {
            ownerCombo.getSelectionModel().selectFirst();
        }
        selectedVehicle = null;
    }

    @FXML
    private void addVehicle() {
        if (regNoField.getText().isEmpty() || makeField.getText().isEmpty() || modelField.getText().isEmpty()) {
            showAlert("Missing Information", "Please fill registration, make, and model");
            return;
        }

        int year;
        try {
            year = Integer.parseInt(yearField.getText());
            if (year < 1900 || year > LocalDate.now().getYear() + 1) {
                showAlert("Invalid Year", "Please enter a valid year (1900-" + (LocalDate.now().getYear() + 1) + ")");
                return;
            }
        } catch (NumberFormatException e) {
            showAlert("Invalid Year", "Please enter a valid year");
            return;
        }

        // Get selected customer
        CustomerItem selectedCustomer = ownerCombo.getSelectionModel().getSelectedItem();
        if (selectedCustomer == null) {
            showAlert("No Owner Selected", "Please select an owner or click 'New Customer' to add one");
            return;
        }

        // Check duplicate registration
        String checkQuery = "SELECT COUNT(*) FROM vehicles WHERE registration_number = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement checkStmt = conn.prepareStatement(checkQuery)) {

            checkStmt.setString(1, regNoField.getText().toUpperCase());
            ResultSet rs = checkStmt.executeQuery();
            rs.next();
            if (rs.getInt(1) > 0) {
                showAlert("Duplicate Registration", "A vehicle with registration number '" + regNoField.getText() + "' already exists!");
                return;
            }
        } catch (SQLException e) {
            statusLabel.setText("Error checking vehicle: " + e.getMessage());
        }

        String query = "INSERT INTO vehicles (registration_number, make, model, year, color, owner_id, status) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setString(1, regNoField.getText().toUpperCase());
            pstmt.setString(2, makeField.getText());
            pstmt.setString(3, modelField.getText());
            pstmt.setInt(4, year);
            pstmt.setString(5, colorField.getText().isEmpty() ? "N/A" : colorField.getText());
            pstmt.setInt(6, selectedCustomer.getId());
            pstmt.setString(7, statusCombo.getValue());

            pstmt.executeUpdate();
            statusLabel.setText("✅ Vehicle added successfully! Owner: " + selectedCustomer.getName());
            refreshVehicleData();
            clearForm();

        } catch (SQLException e) {
            statusLabel.setText("Error adding vehicle: " + e.getMessage());
            showAlert("Database Error", e.getMessage());
        }
    }

    @FXML
    private void updateVehicle() {
        if (selectedVehicle == null) {
            showAlert("No Selection", "Please select a vehicle to update");
            return;
        }

        CustomerItem selectedCustomer = ownerCombo.getSelectionModel().getSelectedItem();
        if (selectedCustomer == null) {
            showAlert("No Owner Selected", "Please select an owner for this vehicle");
            return;
        }

        String query = "UPDATE vehicles SET registration_number=?, make=?, model=?, year=?, color=?, owner_id=?, status=? " +
                "WHERE vehicle_id=?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setString(1, regNoField.getText().toUpperCase());
            pstmt.setString(2, makeField.getText());
            pstmt.setString(3, modelField.getText());
            pstmt.setInt(4, Integer.parseInt(yearField.getText()));
            pstmt.setString(5, colorField.getText());
            pstmt.setInt(6, selectedCustomer.getId());
            pstmt.setString(7, statusCombo.getValue());
            pstmt.setInt(8, selectedVehicle.getVehicleId());

            pstmt.executeUpdate();
            statusLabel.setText("✅ Vehicle updated successfully! Owner: " + selectedCustomer.getName());
            refreshVehicleData();
            clearForm();

        } catch (SQLException e) {
            statusLabel.setText("Error updating vehicle: " + e.getMessage());
        }
    }

    @FXML
    private void deleteVehicle() {
        if (selectedVehicle == null) {
            showAlert("No Selection", "Please select a vehicle to delete");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirm Delete");
        confirm.setHeaderText(null);
        confirm.setContentText("Are you sure you want to delete vehicle " + selectedVehicle.getRegistrationNumber() + "?");

        if (confirm.showAndWait().get() == ButtonType.OK) {
            String query = "DELETE FROM vehicles WHERE vehicle_id=?";

            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement pstmt = conn.prepareStatement(query)) {

                pstmt.setInt(1, selectedVehicle.getVehicleId());
                pstmt.executeUpdate();
                statusLabel.setText("✅ Vehicle deleted successfully!");
                refreshVehicleData();
                clearForm();

            } catch (SQLException e) {
                statusLabel.setText("Error deleting vehicle: " + e.getMessage());
            }
        }
    }

    @FXML
    private void goBack() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/vehicless/admin.fxml"));
            Scene scene = new Scene(loader.load());
            Stage stage = (Stage) statusLabel.getScene().getWindow();
            stage.setScene(scene);
            stage.setTitle("Admin Dashboard");
            stage.show();
        } catch (Exception e) {
            statusLabel.setText("Error going back: " + e.getMessage());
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
        alert.setHeaderText("Vehicle Management System");
        alert.setContentText("Version 1.0\n\nManage vehicles in the Vehicle Identification System.\n\n" +
                "• Each vehicle belongs to one customer\n" +
                "• One customer can have multiple vehicles\n" +
                "• Click 'New Customer' to add a customer on the fly");
        alert.showAndWait();
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}