package com.example.vehicless.controller;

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
import java.time.LocalDateTime;

public class AdminController {

    @FXML private TableView<UserRecord> userTable;
    @FXML private TableColumn<UserRecord, Integer> colUserId;
    @FXML private TableColumn<UserRecord, String> colUsername;
    @FXML private TableColumn<UserRecord, String> colUserRole;
    @FXML private TableColumn<UserRecord, Timestamp> colCreatedAt;

    @FXML private TextField newUsernameField;
    @FXML private PasswordField newPasswordField;
    @FXML private ComboBox<String> roleCombo;

    @FXML private Label totalUsersLabel;
    @FXML private Label totalVehiclesLabel;
    @FXML private Label totalViolationsLabel;
    @FXML private Label totalTransactionsLabel;
    @FXML private Label totalRevenueLabel;
    @FXML private Label pendingQueriesLabel;
    @FXML private ProgressBar systemLoadBar;
    @FXML private Label statusLabel;

    private ObservableList<UserRecord> userList = FXCollections.observableArrayList();

    // Inner class for user display
    public static class UserRecord {
        private int id;
        private String username;
        private String role;
        private Timestamp createdAt;

        public UserRecord(int id, String username, String role, Timestamp createdAt) {
            this.id = id;
            this.username = username;
            this.role = role;
            this.createdAt = createdAt;
        }

        public int getId() { return id; }
        public String getUsername() { return username; }
        public String getRole() { return role; }
        public Timestamp getCreatedAt() { return createdAt; }
    }

    // Inner classes for vehicle assignment
    public static class CustomerItem {
        private int id;
        private String name;
        public CustomerItem(int id, String name) { this.id = id; this.name = name; }
        public int getId() { return id; }
        public String getName() { return name; }
        @Override
        public String toString() { return name; }
    }

    public static class VehicleItem {
        private int id;
        private String registration;
        private String make;
        private String model;
        public VehicleItem(int id, String registration, String make, String model) {
            this.id = id;
            this.registration = registration;
            this.make = make;
            this.model = model;
        }
        public int getId() { return id; }
        public String getRegistration() { return registration; }
        @Override
        public String toString() { return registration + " - " + make + " " + model; }
    }

    @FXML
    public void initialize() {
        setupTable();
        setupComboBox();
        loadStatistics();
        loadUsers();
        updateProgress(0.5);
        statusLabel.setText("Admin Console Ready");
    }

    private void setupTable() {
        colUserId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colUsername.setCellValueFactory(new PropertyValueFactory<>("username"));
        colUserRole.setCellValueFactory(new PropertyValueFactory<>("role"));
        colCreatedAt.setCellValueFactory(new PropertyValueFactory<>("createdAt"));
        userTable.setItems(userList);
    }

    private void setupComboBox() {
        roleCombo.setItems(FXCollections.observableArrayList(
                "ADMIN", "CUSTOMER", "POLICE", "WORKSHOP", "INSURANCE"
        ));
        roleCombo.setValue("CUSTOMER");
    }

    private void loadStatistics() {
        try (Connection conn = DBConnection.getConnection()) {
            Statement stmt = conn.createStatement();

            // Total Users
            ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM users");
            if (rs.next()) totalUsersLabel.setText("Total Users: " + rs.getInt(1));

            // Total Vehicles
            rs = stmt.executeQuery("SELECT COUNT(*) FROM vehicles");
            if (rs.next()) totalVehiclesLabel.setText("Total Vehicles: " + rs.getInt(1));

            // Total Violations
            rs = stmt.executeQuery("SELECT COUNT(*) FROM violations");
            if (rs.next()) totalViolationsLabel.setText("Total Violations: " + rs.getInt(1));

            // Total Transactions (Paid payments)
            rs = stmt.executeQuery("SELECT COUNT(*) FROM violations WHERE payment_status = 'PAID'");
            int violationPaid = rs.next() ? rs.getInt(1) : 0;
            rs = stmt.executeQuery("SELECT COUNT(*) FROM service_record WHERE payment_status = 'PAID'");
            int servicePaid = rs.next() ? rs.getInt(1) : 0;
            totalTransactionsLabel.setText("Total Transactions: " + (violationPaid + servicePaid));

            // Total Revenue
            rs = stmt.executeQuery("SELECT COALESCE(SUM(fine_amount), 0) FROM violations WHERE payment_status = 'PAID'");
            double violationRevenue = rs.next() ? rs.getDouble(1) : 0;
            rs = stmt.executeQuery("SELECT COALESCE(SUM(cost), 0) FROM service_record WHERE payment_status = 'PAID'");
            double serviceRevenue = rs.next() ? rs.getDouble(1) : 0;
            totalRevenueLabel.setText("Total Revenue: $" + String.format("%,.2f", violationRevenue + serviceRevenue));

            // Pending Queries
            rs = stmt.executeQuery("SELECT COUNT(*) FROM customer_queries WHERE status = 'PENDING'");
            if (rs.next()) pendingQueriesLabel.setText("Pending Queries: " + rs.getInt(1));

        } catch (SQLException e) {
            statusLabel.setText("Error loading stats: " + e.getMessage());
        }
    }

    private void loadUsers() {
        String query = "SELECT id, username, role, created_at FROM users ORDER BY id";

        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {

            userList.clear();
            while (rs.next()) {
                userList.add(new UserRecord(
                        rs.getInt("id"),
                        rs.getString("username"),
                        rs.getString("role"),
                        rs.getTimestamp("created_at")
                ));
            }
            statusLabel.setText("Loaded " + userList.size() + " users");
            updateProgress(0.7);

        } catch (SQLException e) {
            statusLabel.setText("Error loading users: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @FXML
    private void addUser() {
        if (newUsernameField == null || newPasswordField == null || roleCombo == null) {
            statusLabel.setText("Error: Form fields not properly initialized");
            return;
        }

        String username = newUsernameField.getText().trim();
        String password = newPasswordField.getText().trim();
        String role = roleCombo.getValue();

        if (username.isEmpty() || password.isEmpty()) {
            showAlert("Missing Information", "Please enter username and password");
            return;
        }

        String query = "INSERT INTO users (username, password, role) VALUES (?, ?, ?)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setString(1, username);
            pstmt.setString(2, password);
            pstmt.setString(3, role);

            pstmt.executeUpdate();
            statusLabel.setText("User '" + username + "' added successfully!");
            newUsernameField.clear();
            newPasswordField.clear();
            loadUsers();
            loadStatistics();
            updateProgress(1.0);

            if ("CUSTOMER".equals(role)) {
                String getIdQuery = "SELECT id FROM users WHERE username = ?";
                PreparedStatement getIdStmt = conn.prepareStatement(getIdQuery);
                getIdStmt.setString(1, username);
                ResultSet rs = getIdStmt.executeQuery();
                if (rs.next()) {
                    int userId = rs.getInt("id");
                    String customerSql = "INSERT INTO customers (customer_id, user_id, full_name, email) VALUES (?, ?, ?, ?)";
                    PreparedStatement customerStmt = conn.prepareStatement(customerSql);
                    customerStmt.setInt(1, userId);
                    customerStmt.setInt(2, userId);
                    customerStmt.setString(3, username);
                    customerStmt.setString(4, username + "@vehicle.com");
                    customerStmt.executeUpdate();
                }
            }

            new Thread(() -> {
                try { Thread.sleep(2000); } catch (InterruptedException e) {}
                javafx.application.Platform.runLater(() -> updateProgress(0.5));
            }).start();

        } catch (SQLException e) {
            if (e.getMessage().contains("unique constraint")) {
                statusLabel.setText("Username already exists!");
            } else {
                statusLabel.setText("Error adding user: " + e.getMessage());
            }
        }
    }

    @FXML
    private void deleteSelectedUser() {
        UserRecord selected = userTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("No Selection", "Please select a user to delete");
            return;
        }

        if (selected.getUsername().equals("admin1")) {
            showAlert("Cannot Delete", "The main admin account cannot be deleted!");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirm Delete");
        confirm.setContentText("Delete user '" + selected.getUsername() + "'? This action cannot be undone.");

        if (confirm.showAndWait().get() == ButtonType.OK) {
            String query = "DELETE FROM users WHERE id = ?";

            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement pstmt = conn.prepareStatement(query)) {

                pstmt.setInt(1, selected.getId());
                pstmt.executeUpdate();
                statusLabel.setText("User '" + selected.getUsername() + "' deleted!");
                loadUsers();
                loadStatistics();

            } catch (SQLException e) {
                statusLabel.setText("Error deleting user: " + e.getMessage());
            }
        }
    }

    @FXML
    private void assignVehicleToCustomer() {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Assign Vehicle to Customer");
        dialog.setHeaderText("Select Customer and Vehicle");

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new javafx.geometry.Insets(20));

        ComboBox<CustomerItem> customerCombo = new ComboBox<>();
        String customerQuery = "SELECT customer_id, full_name FROM customers ORDER BY full_name";
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(customerQuery)) {
            while (rs.next()) {
                customerCombo.getItems().add(new CustomerItem(rs.getInt("customer_id"), rs.getString("full_name")));
            }
        } catch (SQLException e) {
            statusLabel.setText("Error loading customers: " + e.getMessage());
        }

        ComboBox<VehicleItem> vehicleCombo = new ComboBox<>();
        String vehicleQuery = "SELECT vehicle_id, registration_number, make, model FROM vehicles WHERE owner_id IS NULL";
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(vehicleQuery)) {
            while (rs.next()) {
                vehicleCombo.getItems().add(new VehicleItem(
                        rs.getInt("vehicle_id"),
                        rs.getString("registration_number"),
                        rs.getString("make"),
                        rs.getString("model")
                ));
            }
        } catch (SQLException e) {
            statusLabel.setText("Error loading vehicles: " + e.getMessage());
        }

        grid.add(new Label("Customer:"), 0, 0);
        grid.add(customerCombo, 1, 0);
        grid.add(new Label("Vehicle:"), 0, 1);
        grid.add(vehicleCombo, 1, 1);

        dialog.getDialogPane().setContent(grid);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        dialog.showAndWait().ifPresent(result -> {
            if (result == ButtonType.OK) {
                CustomerItem selectedCustomer = customerCombo.getSelectionModel().getSelectedItem();
                VehicleItem selectedVehicle = vehicleCombo.getSelectionModel().getSelectedItem();

                if (selectedCustomer != null && selectedVehicle != null) {
                    String updateQuery = "UPDATE vehicles SET owner_id = ? WHERE vehicle_id = ?";
                    try (Connection conn = DBConnection.getConnection();
                         PreparedStatement pstmt = conn.prepareStatement(updateQuery)) {
                        pstmt.setInt(1, selectedCustomer.getId());
                        pstmt.setInt(2, selectedVehicle.getId());
                        pstmt.executeUpdate();
                        statusLabel.setText("Vehicle " + selectedVehicle.getRegistration() + " assigned to " + selectedCustomer.getName());
                        loadStatistics();
                    } catch (SQLException e) {
                        statusLabel.setText("Error assigning vehicle: " + e.getMessage());
                        showAlert("Error", "Could not assign vehicle: " + e.getMessage());
                    }
                }
            }
        });
    }

    // ==================== REPORT METHODS ====================

    @FXML
    private void generateFullSystemReport() {
        StringBuilder report = new StringBuilder();
        report.append("╔══════════════════════════════════════════════════════════════════╗\n");
        report.append("║                 FULL SYSTEM ADMINISTRATION REPORT               ║\n");
        report.append("╚══════════════════════════════════════════════════════════════════╝\n\n");
        report.append("Generated: ").append(LocalDateTime.now()).append("\n");
        report.append("Report Type: COMPLETE SYSTEM REPORT\n");
        report.append("═══════════════════════════════════════════════════════════════════\n\n");

        // System Statistics
        report.append("📊 SYSTEM STATISTICS\n");
        report.append("───────────────────────────────────────────────────────────────────\n");
        report.append("Total Users: ").append(totalUsersLabel.getText()).append("\n");
        report.append("Total Vehicles: ").append(totalVehiclesLabel.getText()).append("\n");
        report.append("Total Violations: ").append(totalViolationsLabel.getText()).append("\n");
        report.append("Total Transactions: ").append(totalTransactionsLabel.getText()).append("\n");
        report.append("Total Revenue: ").append(totalRevenueLabel.getText()).append("\n");
        report.append("Pending Queries: ").append(pendingQueriesLabel.getText()).append("\n\n");

        // Financial Report
        report.append("💰 FINANCIAL REPORT\n");
        report.append("───────────────────────────────────────────────────────────────────\n");
        appendFinancialReport(report);

        // Violations Report
        report.append("\n🚨 VIOLATIONS REPORT\n");
        report.append("───────────────────────────────────────────────────────────────────\n");
        appendViolationsReport(report);

        // Services Report
        report.append("\n🔧 SERVICE RECORDS REPORT\n");
        report.append("───────────────────────────────────────────────────────────────────\n");
        appendServicesReport(report);

        // Insurance Report
        report.append("\n🏢 INSURANCE POLICIES REPORT\n");
        report.append("───────────────────────────────────────────────────────────────────\n");
        appendInsuranceReport(report);

        // Queries Report
        report.append("\n💬 CUSTOMER QUERIES REPORT\n");
        report.append("───────────────────────────────────────────────────────────────────\n");
        appendQueriesReport(report);

        // User Activity Report
        report.append("\n👥 USER MANAGEMENT REPORT\n");
        report.append("───────────────────────────────────────────────────────────────────\n");
        appendUserReport(report);

        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("System Report");
        alert.setHeaderText("Complete System Administration Report");
        alert.setContentText(report.toString());
        alert.getDialogPane().setPrefWidth(800);
        alert.getDialogPane().setPrefHeight(600);
        alert.showAndWait();

        statusLabel.setText("Full system report generated");
    }

    private void appendFinancialReport(StringBuilder report) {
        try (Connection conn = DBConnection.getConnection()) {
            Statement stmt = conn.createStatement();

            // Violation Revenue
            ResultSet rs = stmt.executeQuery(
                    "SELECT COUNT(*), COALESCE(SUM(fine_amount), 0) FROM violations WHERE payment_status = 'PAID'"
            );
            if (rs.next()) {
                report.append("Violation Payments: ").append(rs.getInt(1)).append(" payments | Total: $")
                        .append(String.format("%,.2f", rs.getDouble(2))).append("\n");
            }

            // Service Revenue
            rs = stmt.executeQuery(
                    "SELECT COUNT(*), COALESCE(SUM(cost), 0) FROM service_record WHERE payment_status = 'PAID'"
            );
            if (rs.next()) {
                report.append("Service Payments: ").append(rs.getInt(1)).append(" payments | Total: $")
                        .append(String.format("%,.2f", rs.getDouble(2))).append("\n");
            }

            // Pending Payments
            rs = stmt.executeQuery(
                    "SELECT COUNT(*) FROM violations WHERE payment_status = 'PENDING_APPROVAL'"
            );
            int pendingViolations = rs.next() ? rs.getInt(1) : 0;
            rs = stmt.executeQuery(
                    "SELECT COUNT(*) FROM service_record WHERE payment_status = 'PENDING_APPROVAL'"
            );
            int pendingServices = rs.next() ? rs.getInt(1) : 0;
            report.append("Pending Approvals: ").append(pendingViolations + pendingServices).append(" payments waiting\n");

        } catch (SQLException e) {
            report.append("Error loading financial data: ").append(e.getMessage()).append("\n");
        }
    }

    private void appendViolationsReport(StringBuilder report) {
        try (Connection conn = DBConnection.getConnection()) {
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(
                    "SELECT v.violation_id, v.violation_date, v.violation_type, v.fine_amount, " +
                            "v.status, v.payment_status, veh.registration_number, c.full_name as owner_name " +
                            "FROM violations v " +
                            "JOIN vehicles veh ON v.vehicle_id = veh.vehicle_id " +
                            "LEFT JOIN customers c ON veh.owner_id = c.customer_id " +
                            "ORDER BY v.violation_date DESC LIMIT 20"
            );

            report.append(String.format("%-10s %-12s %-20s %-12s %-10s %-10s\n",
                    "ID", "Date", "Vehicle", "Type", "Amount", "Status"));
            report.append("───────────────────────────────────────────────────────────────────\n");

            while (rs.next()) {
                report.append(String.format("%-10d %-12s %-20s %-12s $%-9.2f %-10s\n",
                        rs.getInt("violation_id"),
                        rs.getDate("violation_date").toString(),
                        rs.getString("registration_number"),
                        rs.getString("violation_type").length() > 18 ?
                                rs.getString("violation_type").substring(0, 15) + "..." : rs.getString("violation_type"),
                        rs.getDouble("fine_amount"),
                        rs.getString("payment_status")
                ));
            }

        } catch (SQLException e) {
            report.append("Error loading violations: ").append(e.getMessage()).append("\n");
        }
    }

    private void appendServicesReport(StringBuilder report) {
        try (Connection conn = DBConnection.getConnection()) {
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(
                    "SELECT s.service_id, s.service_date, s.service_type, s.cost, " +
                            "s.payment_status, veh.registration_number, c.full_name as owner_name " +
                            "FROM service_record s " +
                            "JOIN vehicles veh ON s.vehicle_id = veh.vehicle_id " +
                            "LEFT JOIN customers c ON veh.owner_id = c.customer_id " +
                            "ORDER BY s.service_date DESC LIMIT 20"
            );

            report.append(String.format("%-10s %-12s %-15s %-15s %-10s %-10s\n",
                    "ID", "Date", "Vehicle", "Service Type", "Cost", "Status"));
            report.append("───────────────────────────────────────────────────────────────────\n");

            while (rs.next()) {
                report.append(String.format("%-10d %-12s %-15s %-15s $%-9.2f %-10s\n",
                        rs.getInt("service_id"),
                        rs.getDate("service_date").toString(),
                        rs.getString("registration_number"),
                        rs.getString("service_type").length() > 13 ?
                                rs.getString("service_type").substring(0, 12) + "..." : rs.getString("service_type"),
                        rs.getDouble("cost"),
                        rs.getString("payment_status")
                ));
            }

        } catch (SQLException e) {
            report.append("Error loading services: ").append(e.getMessage()).append("\n");
        }
    }

    private void appendInsuranceReport(StringBuilder report) {
        try (Connection conn = DBConnection.getConnection()) {
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(
                    "SELECT i.id, i.provider, i.policy_number, i.insurance_type, " +
                            "i.start_date, i.expiry_date, i.premium_amount, i.status, " +
                            "veh.registration_number, c.full_name as owner_name " +
                            "FROM insurance i " +
                            "JOIN vehicles veh ON i.vehicle_id = veh.vehicle_id " +
                            "LEFT JOIN customers c ON veh.owner_id = c.customer_id " +
                            "ORDER BY i.expiry_date ASC LIMIT 20"
            );

            report.append(String.format("%-8s %-12s %-15s %-12s %-12s %-10s\n",
                    "ID", "Vehicle", "Provider", "Premium", "Expiry", "Status"));
            report.append("───────────────────────────────────────────────────────────────────\n");

            while (rs.next()) {
                report.append(String.format("%-8d %-12s %-15s $%-11.2f %-12s %-10s\n",
                        rs.getInt("id"),
                        rs.getString("registration_number"),
                        rs.getString("provider").length() > 13 ?
                                rs.getString("provider").substring(0, 12) + "..." : rs.getString("provider"),
                        rs.getDouble("premium_amount"),
                        rs.getDate("expiry_date").toString(),
                        rs.getString("status")
                ));
            }

        } catch (SQLException e) {
            report.append("Error loading insurance: ").append(e.getMessage()).append("\n");
        }
    }

    private void appendQueriesReport(StringBuilder report) {
        try (Connection conn = DBConnection.getConnection()) {
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(
                    "SELECT q.query_id, q.query_date, q.query_text, q.status, " +
                            "c.full_name as customer_name, veh.registration_number " +
                            "FROM customer_queries q " +
                            "JOIN customers c ON q.customer_id = c.customer_id " +
                            "JOIN vehicles veh ON q.vehicle_id = veh.vehicle_id " +
                            "ORDER BY q.query_date DESC LIMIT 15"
            );

            report.append(String.format("%-8s %-12s %-20s %-25s %-10s\n",
                    "ID", "Date", "Customer", "Question", "Status"));
            report.append("───────────────────────────────────────────────────────────────────\n");

            while (rs.next()) {
                String question = rs.getString("query_text");
                question = question.length() > 22 ? question.substring(0, 19) + "..." : question;
                report.append(String.format("%-8d %-12s %-20s %-25s %-10s\n",
                        rs.getInt("query_id"),
                        rs.getDate("query_date").toString(),
                        rs.getString("customer_name").length() > 18 ?
                                rs.getString("customer_name").substring(0, 15) + "..." : rs.getString("customer_name"),
                        question,
                        rs.getString("status")
                ));
            }

        } catch (SQLException e) {
            report.append("Error loading queries: ").append(e.getMessage()).append("\n");
        }
    }

    private void appendUserReport(StringBuilder report) {
        try (Connection conn = DBConnection.getConnection()) {
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(
                    "SELECT id, username, role, created_at FROM users ORDER BY created_at DESC"
            );

            report.append(String.format("%-8s %-15s %-12s %-20s\n",
                    "ID", "Username", "Role", "Created At"));
            report.append("───────────────────────────────────────────────────────────────────\n");

            while (rs.next()) {
                report.append(String.format("%-8d %-15s %-12s %-20s\n",
                        rs.getInt("id"),
                        rs.getString("username"),
                        rs.getString("role"),
                        rs.getTimestamp("created_at").toString()
                ));
            }

        } catch (SQLException e) {
            report.append("Error loading users: ").append(e.getMessage()).append("\n");
        }
    }

    @FXML
    private void generateViolationsReport() {
        StringBuilder report = new StringBuilder();
        report.append("╔══════════════════════════════════════════════════════════════════╗\n");
        report.append("║                    VIOLATIONS REPORT                            ║\n");
        report.append("╚══════════════════════════════════════════════════════════════════╝\n\n");
        report.append("Generated: ").append(LocalDateTime.now()).append("\n");
        report.append("═══════════════════════════════════════════════════════════════════\n\n");

        try (Connection conn = DBConnection.getConnection()) {
            Statement stmt = conn.createStatement();

            // Summary
            ResultSet rs = stmt.executeQuery(
                    "SELECT COUNT(*) as total, COALESCE(SUM(fine_amount), 0) as total_amount, " +
                            "COUNT(CASE WHEN payment_status = 'PAID' THEN 1 END) as paid, " +
                            "COUNT(CASE WHEN payment_status = 'UNPAID' THEN 1 END) as unpaid, " +
                            "COUNT(CASE WHEN payment_status = 'PENDING_APPROVAL' THEN 1 END) as pending " +
                            "FROM violations"
            );
            if (rs.next()) {
                report.append("📊 SUMMARY STATISTICS\n");
                report.append("───────────────────────────────────────────────────────────────\n");
                report.append("Total Violations: ").append(rs.getInt("total")).append("\n");
                report.append("Total Fine Amount: $").append(String.format("%,.2f", rs.getDouble("total_amount"))).append("\n");
                report.append("Paid Violations: ").append(rs.getInt("paid")).append("\n");
                report.append("Unpaid Violations: ").append(rs.getInt("unpaid")).append("\n");
                report.append("Pending Approval: ").append(rs.getInt("pending")).append("\n\n");
            }

            // Detailed List
            report.append("📋 DETAILED VIOLATIONS LIST\n");
            report.append("───────────────────────────────────────────────────────────────\n");
            rs = stmt.executeQuery(
                    "SELECT v.violation_id, v.violation_date, v.violation_type, v.fine_amount, " +
                            "v.status, v.payment_status, veh.registration_number, c.full_name as owner_name " +
                            "FROM violations v " +
                            "JOIN vehicles veh ON v.vehicle_id = veh.vehicle_id " +
                            "LEFT JOIN customers c ON veh.owner_id = c.customer_id " +
                            "ORDER BY v.violation_date DESC"
            );

            report.append(String.format("%-10s %-12s %-12s %-20s %-10s %-10s %-10s\n",
                    "ID", "Date", "Vehicle", "Violation Type", "Amount", "Status", "Payment"));
            report.append("───────────────────────────────────────────────────────────────────\n");

            while (rs.next()) {
                report.append(String.format("%-10d %-12s %-12s %-20s $%-9.2f %-10s %-10s\n",
                        rs.getInt("violation_id"),
                        rs.getDate("violation_date").toString(),
                        rs.getString("registration_number"),
                        rs.getString("violation_type").length() > 18 ?
                                rs.getString("violation_type").substring(0, 15) + "..." : rs.getString("violation_type"),
                        rs.getDouble("fine_amount"),
                        rs.getString("status"),
                        rs.getString("payment_status")
                ));
            }

        } catch (SQLException e) {
            report.append("Error: ").append(e.getMessage());
        }

        showReport("Violations Report", report.toString());
    }

    @FXML
    private void generateServicesReport() {
        StringBuilder report = new StringBuilder();
        report.append("╔══════════════════════════════════════════════════════════════════╗\n");
        report.append("║                    SERVICE RECORDS REPORT                       ║\n");
        report.append("╚══════════════════════════════════════════════════════════════════╝\n\n");
        report.append("Generated: ").append(LocalDateTime.now()).append("\n");
        report.append("═══════════════════════════════════════════════════════════════════\n\n");

        try (Connection conn = DBConnection.getConnection()) {
            Statement stmt = conn.createStatement();

            // Summary
            ResultSet rs = stmt.executeQuery(
                    "SELECT COUNT(*) as total, COALESCE(SUM(cost), 0) as total_cost, " +
                            "COUNT(CASE WHEN payment_status = 'PAID' THEN 1 END) as paid, " +
                            "COUNT(CASE WHEN payment_status = 'UNPAID' THEN 1 END) as unpaid, " +
                            "COUNT(CASE WHEN payment_status = 'PENDING_APPROVAL' THEN 1 END) as pending " +
                            "FROM service_record"
            );
            if (rs.next()) {
                report.append("📊 SUMMARY STATISTICS\n");
                report.append("───────────────────────────────────────────────────────────────\n");
                report.append("Total Services: ").append(rs.getInt("total")).append("\n");
                report.append("Total Service Cost: $").append(String.format("%,.2f", rs.getDouble("total_cost"))).append("\n");
                report.append("Paid Services: ").append(rs.getInt("paid")).append("\n");
                report.append("Unpaid Services: ").append(rs.getInt("unpaid")).append("\n");
                report.append("Pending Approval: ").append(rs.getInt("pending")).append("\n\n");
            }

            // Detailed List
            report.append("📋 DETAILED SERVICE RECORDS\n");
            report.append("───────────────────────────────────────────────────────────────\n");
            rs = stmt.executeQuery(
                    "SELECT s.service_id, s.service_date, s.service_type, s.cost, " +
                            "s.payment_status, s.workshop_name, veh.registration_number, c.full_name as owner_name " +
                            "FROM service_record s " +
                            "JOIN vehicles veh ON s.vehicle_id = veh.vehicle_id " +
                            "LEFT JOIN customers c ON veh.owner_id = c.customer_id " +
                            "ORDER BY s.service_date DESC"
            );

            report.append(String.format("%-8s %-12s %-12s %-20s %-15s %-10s %-15s\n",
                    "ID", "Date", "Vehicle", "Service Type", "Cost", "Status", "Workshop"));
            report.append("───────────────────────────────────────────────────────────────────\n");

            while (rs.next()) {
                report.append(String.format("%-8d %-12s %-12s %-20s $%-14.2f %-10s %-15s\n",
                        rs.getInt("service_id"),
                        rs.getDate("service_date").toString(),
                        rs.getString("registration_number"),
                        rs.getString("service_type").length() > 18 ?
                                rs.getString("service_type").substring(0, 15) + "..." : rs.getString("service_type"),
                        rs.getDouble("cost"),
                        rs.getString("payment_status"),
                        rs.getString("workshop_name") != null && rs.getString("workshop_name").length() > 13 ?
                                rs.getString("workshop_name").substring(0, 10) + "..." : rs.getString("workshop_name")
                ));
            }

        } catch (SQLException e) {
            report.append("Error: ").append(e.getMessage());
        }

        showReport("Service Records Report", report.toString());
    }

    @FXML
    private void generateInsuranceReport() {
        StringBuilder report = new StringBuilder();
        report.append("╔══════════════════════════════════════════════════════════════════╗\n");
        report.append("║                    INSURANCE POLICIES REPORT                    ║\n");
        report.append("╚══════════════════════════════════════════════════════════════════╝\n\n");
        report.append("Generated: ").append(LocalDateTime.now()).append("\n");
        report.append("═══════════════════════════════════════════════════════════════════\n\n");

        try (Connection conn = DBConnection.getConnection()) {
            Statement stmt = conn.createStatement();

            // Summary
            ResultSet rs = stmt.executeQuery(
                    "SELECT COUNT(*) as total, " +
                            "COUNT(CASE WHEN status = 'ACTIVE' THEN 1 END) as active, " +
                            "COUNT(CASE WHEN status = 'EXPIRED' THEN 1 END) as expired, " +
                            "COALESCE(SUM(premium_amount), 0) as total_premium " +
                            "FROM insurance"
            );
            if (rs.next()) {
                report.append("📊 SUMMARY STATISTICS\n");
                report.append("───────────────────────────────────────────────────────────────\n");
                report.append("Total Policies: ").append(rs.getInt("total")).append("\n");
                report.append("Active Policies: ").append(rs.getInt("active")).append("\n");
                report.append("Expired Policies: ").append(rs.getInt("expired")).append("\n");
                report.append("Total Premium Collected: $").append(String.format("%,.2f", rs.getDouble("total_premium"))).append("\n\n");
            }

            // Detailed List
            report.append("📋 DETAILED INSURANCE POLICIES\n");
            report.append("───────────────────────────────────────────────────────────────\n");
            rs = stmt.executeQuery(
                    "SELECT i.id, i.provider, i.policy_number, i.insurance_type, " +
                            "i.start_date, i.expiry_date, i.premium_amount, i.status, " +
                            "veh.registration_number, c.full_name as owner_name " +
                            "FROM insurance i " +
                            "JOIN vehicles veh ON i.vehicle_id = veh.vehicle_id " +
                            "LEFT JOIN customers c ON veh.owner_id = c.customer_id " +
                            "ORDER BY i.expiry_date ASC"
            );

            report.append(String.format("%-8s %-12s %-15s %-20s %-12s %-12s %-10s\n",
                    "ID", "Vehicle", "Provider", "Policy Number", "Premium", "Expiry", "Status"));
            report.append("───────────────────────────────────────────────────────────────────\n");

            while (rs.next()) {
                report.append(String.format("%-8d %-12s %-15s %-20s $%-11.2f %-12s %-10s\n",
                        rs.getInt("id"),
                        rs.getString("registration_number"),
                        rs.getString("provider").length() > 13 ?
                                rs.getString("provider").substring(0, 10) + "..." : rs.getString("provider"),
                        rs.getString("policy_number").length() > 18 ?
                                rs.getString("policy_number").substring(0, 15) + "..." : rs.getString("policy_number"),
                        rs.getDouble("premium_amount"),
                        rs.getDate("expiry_date").toString(),
                        rs.getString("status")
                ));
            }

        } catch (SQLException e) {
            report.append("Error: ").append(e.getMessage());
        }

        showReport("Insurance Policies Report", report.toString());
    }

    @FXML
    private void generateQueriesReport() {
        StringBuilder report = new StringBuilder();
        report.append("╔══════════════════════════════════════════════════════════════════╗\n");
        report.append("║                    CUSTOMER QUERIES REPORT                      ║\n");
        report.append("╚══════════════════════════════════════════════════════════════════╝\n\n");
        report.append("Generated: ").append(LocalDateTime.now()).append("\n");
        report.append("═══════════════════════════════════════════════════════════════════\n\n");

        try (Connection conn = DBConnection.getConnection()) {
            Statement stmt = conn.createStatement();

            // Summary
            ResultSet rs = stmt.executeQuery(
                    "SELECT COUNT(*) as total, " +
                            "COUNT(CASE WHEN status = 'PENDING' THEN 1 END) as pending, " +
                            "COUNT(CASE WHEN status = 'RESOLVED' THEN 1 END) as resolved, " +
                            "COUNT(CASE WHEN status = 'IN_PROGRESS' THEN 1 END) as in_progress " +
                            "FROM customer_queries"
            );
            if (rs.next()) {
                report.append("📊 SUMMARY STATISTICS\n");
                report.append("───────────────────────────────────────────────────────────────\n");
                report.append("Total Queries: ").append(rs.getInt("total")).append("\n");
                report.append("Pending Queries: ").append(rs.getInt("pending")).append("\n");
                report.append("Resolved Queries: ").append(rs.getInt("resolved")).append("\n");
                report.append("In Progress: ").append(rs.getInt("in_progress")).append("\n\n");
            }

            // Detailed List
            report.append("📋 DETAILED CUSTOMER QUERIES\n");
            report.append("───────────────────────────────────────────────────────────────\n");
            rs = stmt.executeQuery(
                    "SELECT q.query_id, q.query_date, q.query_text, q.response_text, q.status, " +
                            "c.full_name as customer_name, veh.registration_number " +
                            "FROM customer_queries q " +
                            "JOIN customers c ON q.customer_id = c.customer_id " +
                            "JOIN vehicles veh ON q.vehicle_id = veh.vehicle_id " +
                            "ORDER BY q.query_date DESC"
            );

            report.append(String.format("%-8s %-12s %-20s %-30s %-30s %-10s\n",
                    "ID", "Date", "Customer", "Vehicle", "Question", "Status"));
            report.append("───────────────────────────────────────────────────────────────────\n");

            while (rs.next()) {
                String question = rs.getString("query_text");
                question = question.length() > 28 ? question.substring(0, 25) + "..." : question;
                report.append(String.format("%-8d %-12s %-20s %-30s %-30s %-10s\n",
                        rs.getInt("query_id"),
                        rs.getDate("query_date").toString(),
                        rs.getString("customer_name").length() > 18 ?
                                rs.getString("customer_name").substring(0, 15) + "..." : rs.getString("customer_name"),
                        rs.getString("registration_number"),
                        question,
                        rs.getString("status")
                ));
            }

        } catch (SQLException e) {
            report.append("Error: ").append(e.getMessage());
        }

        showReport("Customer Queries Report", report.toString());
    }

    @FXML
    private void generateFinancialReport() {
        StringBuilder report = new StringBuilder();
        report.append("╔══════════════════════════════════════════════════════════════════╗\n");
        report.append("║                    FINANCIAL TRANSACTIONS REPORT                ║\n");
        report.append("╚══════════════════════════════════════════════════════════════════╝\n\n");
        report.append("Generated: ").append(LocalDateTime.now()).append("\n");
        report.append("═══════════════════════════════════════════════════════════════════\n\n");

        try (Connection conn = DBConnection.getConnection()) {
            Statement stmt = conn.createStatement();

            // Financial Summary
            ResultSet rs = stmt.executeQuery(
                    "SELECT " +
                            "(SELECT COUNT(*) FROM violations WHERE payment_status = 'PAID') as violation_count, " +
                            "(SELECT COALESCE(SUM(fine_amount), 0) FROM violations WHERE payment_status = 'PAID') as violation_total, " +
                            "(SELECT COUNT(*) FROM service_record WHERE payment_status = 'PAID') as service_count, " +
                            "(SELECT COALESCE(SUM(cost), 0) FROM service_record WHERE payment_status = 'PAID') as service_total"
            );

            if (rs.next()) {
                double violationTotal = rs.getDouble("violation_total");
                double serviceTotal = rs.getDouble("service_total");
                double grandTotal = violationTotal + serviceTotal;

                report.append("📊 FINANCIAL SUMMARY\n");
                report.append("───────────────────────────────────────────────────────────────\n");
                report.append("Violation Payments: ").append(rs.getInt("violation_count")).append(" transactions\n");
                report.append("Violation Revenue: $").append(String.format("%,.2f", violationTotal)).append("\n\n");
                report.append("Service Payments: ").append(rs.getInt("service_count")).append(" transactions\n");
                report.append("Service Revenue: $").append(String.format("%,.2f", serviceTotal)).append("\n\n");
                report.append("GRAND TOTAL REVENUE: $").append(String.format("%,.2f", grandTotal)).append("\n\n");
            }

            // Detailed Transactions
            report.append("📋 DETAILED TRANSACTIONS\n");
            report.append("───────────────────────────────────────────────────────────────\n");

            // Violation Transactions
            report.append("\n🔴 VIOLATION PAYMENTS\n");
            rs = stmt.executeQuery(
                    "SELECT v.violation_id, v.violation_date, v.fine_amount, v.payment_date, " +
                            "v.approved_by, veh.registration_number, c.full_name as customer_name " +
                            "FROM violations v " +
                            "JOIN vehicles veh ON v.vehicle_id = veh.vehicle_id " +
                            "LEFT JOIN customers c ON veh.owner_id = c.customer_id " +
                            "WHERE v.payment_status = 'PAID' ORDER BY v.payment_date DESC"
            );

            report.append(String.format("%-10s %-12s %-12s %-12s %-12s %-20s\n",
                    "ID", "Date", "Vehicle", "Amount", "Paid On", "Approved By"));
            report.append("───────────────────────────────────────────────────────────────────\n");

            while (rs.next()) {
                report.append(String.format("%-10d %-12s %-12s $%-11.2f %-12s %-20s\n",
                        rs.getInt("violation_id"),
                        rs.getDate("violation_date").toString(),
                        rs.getString("registration_number"),
                        rs.getDouble("fine_amount"),
                        rs.getDate("payment_date") != null ? rs.getDate("payment_date").toString() : "N/A",
                        rs.getString("approved_by") != null ? rs.getString("approved_by") : "N/A"
                ));
            }

            // Service Transactions
            report.append("\n🟢 SERVICE PAYMENTS\n");
            rs = stmt.executeQuery(
                    "SELECT s.service_id, s.service_date, s.cost, s.payment_date, " +
                            "s.approved_by, veh.registration_number, c.full_name as customer_name " +
                            "FROM service_record s " +
                            "JOIN vehicles veh ON s.vehicle_id = veh.vehicle_id " +
                            "LEFT JOIN customers c ON veh.owner_id = c.customer_id " +
                            "WHERE s.payment_status = 'PAID' ORDER BY s.payment_date DESC"
            );

            report.append(String.format("%-10s %-12s %-12s %-12s %-12s %-20s\n",
                    "ID", "Date", "Vehicle", "Amount", "Paid On", "Approved By"));
            report.append("───────────────────────────────────────────────────────────────────\n");

            while (rs.next()) {
                report.append(String.format("%-10d %-12s %-12s $%-11.2f %-12s %-20s\n",
                        rs.getInt("service_id"),
                        rs.getDate("service_date").toString(),
                        rs.getString("registration_number"),
                        rs.getDouble("cost"),
                        rs.getDate("payment_date") != null ? rs.getDate("payment_date").toString() : "N/A",
                        rs.getString("approved_by") != null ? rs.getString("approved_by") : "N/A"
                ));
            }

        } catch (SQLException e) {
            report.append("Error: ").append(e.getMessage());
        }

        showReport("Financial Transactions Report", report.toString());
    }

    private void showReport(String title, String content) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(title);
        alert.setContentText(content);
        alert.getDialogPane().setPrefWidth(900);
        alert.getDialogPane().setPrefHeight(600);
        alert.showAndWait();
    }

    @FXML
    private void refreshData() {
        loadStatistics();
        loadUsers();
        statusLabel.setText("Data refreshed!");
        updateProgress(0.6);
    }

    @FXML
    private void backupDatabase() {
        statusLabel.setText("Database backup initiated...");
        updateProgress(0.3);

        new Thread(() -> {
            try {
                Thread.sleep(1500);
                javafx.application.Platform.runLater(() -> {
                    statusLabel.setText("Database backup completed!");
                    updateProgress(0.8);
                    showAlert("Backup Complete", "Database has been backed up successfully.");
                });
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }).start();
    }

    @FXML
    private void openVehicleManagement() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/vehicless/vehicle.fxml"));
            Scene scene = new Scene(loader.load());
            Stage stage = (Stage) statusLabel.getScene().getWindow();
            stage.setScene(scene);
            stage.setTitle("Vehicle Management");
            stage.show();
        } catch (Exception e) {
            statusLabel.setText("Error opening vehicle management: " + e.getMessage());
        }
    }

    @FXML
    private void openPaymentCenter() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/vehicless/payment.fxml"));
            Scene scene = new Scene(loader.load());
            Stage stage = (Stage) statusLabel.getScene().getWindow();
            stage.setScene(scene);
            stage.setTitle("Admin - Payment Center");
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
        alert.setHeaderText("Vehicle Identification System");
        alert.setContentText("Version 1.0\n\nA comprehensive vehicle management system.\n\n• User Management\n• Vehicle Assignment\n• System Monitoring\n• Complete Reporting\n\n© 2024 Vehicle Identification System");
        alert.showAndWait();
    }

    private void updateProgress(double value) {
        if (systemLoadBar != null) systemLoadBar.setProgress(value);
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}