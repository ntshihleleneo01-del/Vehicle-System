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

public class PaymentController {

    // Pending Payments Table
    @FXML private TableView<PendingPayment> pendingTable;
    @FXML private TableColumn<PendingPayment, Integer> colPendingId;
    @FXML private TableColumn<PendingPayment, String> colPendingType;
    @FXML private TableColumn<PendingPayment, LocalDate> colPendingDate;
    @FXML private TableColumn<PendingPayment, String> colPendingVehicle;
    @FXML private TableColumn<PendingPayment, String> colPendingOwner;
    @FXML private TableColumn<PendingPayment, Double> colPendingAmount;
    @FXML private TableColumn<PendingPayment, String> colPendingMethod;
    @FXML private TableColumn<PendingPayment, String> colPendingStatus;
    @FXML private TableColumn<PendingPayment, Void> colApproveAction;
    @FXML private Label pendingCountLabel;

    // History Table
    @FXML private TableView<PaymentHistory> historyTable;
    @FXML private TableColumn<PaymentHistory, Integer> colHistoryId;
    @FXML private TableColumn<PaymentHistory, String> colHistoryType;
    @FXML private TableColumn<PaymentHistory, LocalDate> colHistoryDate;
    @FXML private TableColumn<PaymentHistory, String> colHistoryVehicle;
    @FXML private TableColumn<PaymentHistory, String> colHistoryOwner;
    @FXML private TableColumn<PaymentHistory, Double> colHistoryAmount;
    @FXML private TableColumn<PaymentHistory, LocalDate> colHistoryPaymentDate;
    @FXML private TableColumn<PaymentHistory, String> colHistoryApprovedBy;

    // Reports
    @FXML private Label totalViolationsAmount;
    @FXML private Label totalServicesAmount;
    @FXML private Label grandTotalAmount;

    @FXML private ProgressBar progressBar;
    @FXML private Label statusLabel;

    private ObservableList<PendingPayment> pendingList = FXCollections.observableArrayList();
    private ObservableList<PaymentHistory> historyList = FXCollections.observableArrayList();
    private String currentUserRole = "";
    private String currentUsername = "";

    // Pending Payment Class
    public static class PendingPayment {
        private int id;
        private String type;
        private LocalDate date;
        private String vehicle;
        private String owner;
        private double amount;
        private String paymentMethod;
        private String status;

        public PendingPayment(int id, String type, LocalDate date, String vehicle, String owner,
                              double amount, String paymentMethod, String status) {
            this.id = id;
            this.type = type;
            this.date = date;
            this.vehicle = vehicle;
            this.owner = owner;
            this.amount = amount;
            this.paymentMethod = paymentMethod;
            this.status = status;
        }

        public int getId() { return id; }
        public String getType() { return type; }
        public LocalDate getDate() { return date; }
        public String getVehicle() { return vehicle; }
        public String getOwner() { return owner; }
        public double getAmount() { return amount; }
        public String getPaymentMethod() { return paymentMethod; }
        public String getStatus() { return status; }
    }

    // Payment History Class
    public static class PaymentHistory {
        private int id;
        private String type;
        private LocalDate violationDate;
        private String vehicle;
        private String owner;
        private double amount;
        private LocalDate paymentDate;
        private String approvedBy;

        public PaymentHistory(int id, String type, LocalDate violationDate, String vehicle, String owner,
                              double amount, LocalDate paymentDate, String approvedBy) {
            this.id = id;
            this.type = type;
            this.violationDate = violationDate;
            this.vehicle = vehicle;
            this.owner = owner;
            this.amount = amount;
            this.paymentDate = paymentDate;
            this.approvedBy = approvedBy;
        }

        public int getId() { return id; }
        public String getType() { return type; }
        public LocalDate getViolationDate() { return violationDate; }
        public String getVehicle() { return vehicle; }
        public String getOwner() { return owner; }
        public double getAmount() { return amount; }
        public LocalDate getPaymentDate() { return paymentDate; }
        public String getApprovedBy() { return approvedBy; }
    }

    @FXML
    public void initialize() {
        setupPendingTable();
        setupHistoryTable();

        // Don't try to get window title here - use Platform.runLater
        javafx.application.Platform.runLater(() -> {
            try {
                Stage stage = (Stage) statusLabel.getScene().getWindow();
                String title = stage.getTitle();
                if (title.contains("Police")) {
                    currentUserRole = "POLICE";
                } else if (title.contains("Workshop")) {
                    currentUserRole = "WORKSHOP";
                } else {
                    currentUserRole = "ADMIN";
                }
                currentUsername = currentUserRole;
                statusLabel.setText("Payment Center Ready - " + currentUserRole);
            } catch (Exception e) {
                currentUserRole = "ADMIN";
                statusLabel.setText("Payment Center Ready");
            }
        });

        loadPendingPayments();
        loadPaymentHistory();
        loadFinancialSummary();
        updateProgress(0);
        pendingCountLabel.setText("0 pending");
        totalViolationsAmount.setText("$0.00");
        totalServicesAmount.setText("$0.00");
        grandTotalAmount.setText("$0.00");
    }

    private void setupPendingTable() {
        colPendingId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colPendingType.setCellValueFactory(new PropertyValueFactory<>("type"));
        colPendingDate.setCellValueFactory(new PropertyValueFactory<>("date"));
        colPendingVehicle.setCellValueFactory(new PropertyValueFactory<>("vehicle"));
        colPendingOwner.setCellValueFactory(new PropertyValueFactory<>("owner"));
        colPendingAmount.setCellValueFactory(new PropertyValueFactory<>("amount"));
        colPendingMethod.setCellValueFactory(new PropertyValueFactory<>("paymentMethod"));
        colPendingStatus.setCellValueFactory(new PropertyValueFactory<>("status"));

        colApproveAction.setCellFactory(column -> new TableCell<PendingPayment, Void>() {
            private final Button approveBtn = new Button("Approve");
            {
                approveBtn.setStyle("-fx-background-color: #28a745; -fx-text-fill: white; -fx-cursor: hand; -fx-padding: 5 15; -fx-background-radius: 5;");
                approveBtn.setOnAction(event -> {
                    PendingPayment payment = getTableView().getItems().get(getIndex());
                    approvePayment(payment);
                });
            }
            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);
                } else {
                    setGraphic(approveBtn);
                }
            }
        });

        pendingTable.setItems(pendingList);
    }

    private void setupHistoryTable() {
        colHistoryId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colHistoryType.setCellValueFactory(new PropertyValueFactory<>("type"));
        colHistoryDate.setCellValueFactory(new PropertyValueFactory<>("violationDate"));
        colHistoryVehicle.setCellValueFactory(new PropertyValueFactory<>("vehicle"));
        colHistoryOwner.setCellValueFactory(new PropertyValueFactory<>("owner"));
        colHistoryAmount.setCellValueFactory(new PropertyValueFactory<>("amount"));
        colHistoryPaymentDate.setCellValueFactory(new PropertyValueFactory<>("paymentDate"));
        colHistoryApprovedBy.setCellValueFactory(new PropertyValueFactory<>("approvedBy"));

        historyTable.setItems(historyList);
    }

    private void loadPendingPayments() {
        String violationQuery = "SELECT v.violation_id, v.violation_date, v.violation_type, v.fine_amount, " +
                "v.payment_method, veh.registration_number, COALESCE(c.full_name, 'Unknown') as owner_name " +
                "FROM violations v " +
                "JOIN vehicles veh ON v.vehicle_id = veh.vehicle_id " +
                "LEFT JOIN customers c ON veh.owner_id = c.customer_id " +
                "WHERE v.payment_status = 'PENDING_APPROVAL'";

        String serviceQuery = "SELECT s.service_id, s.service_date, s.service_type, s.cost, " +
                "s.payment_method, veh.registration_number, COALESCE(c.full_name, 'Unknown') as owner_name " +
                "FROM service_record s " +
                "JOIN vehicles veh ON s.vehicle_id = veh.vehicle_id " +
                "LEFT JOIN customers c ON veh.owner_id = c.customer_id " +
                "WHERE s.payment_status = 'PENDING_APPROVAL'";

        pendingList.clear();

        try (Connection conn = DBConnection.getConnection()) {
            if (conn == null) {
                statusLabel.setText("Database connection failed");
                return;
            }

            Statement stmt = conn.createStatement();

            if (currentUserRole.equals("POLICE")) {
                ResultSet rs = stmt.executeQuery(violationQuery);
                while (rs.next()) {
                    pendingList.add(new PendingPayment(
                            rs.getInt("violation_id"),
                            "VIOLATION",
                            rs.getDate("violation_date").toLocalDate(),
                            rs.getString("registration_number"),
                            rs.getString("owner_name"),
                            rs.getDouble("fine_amount"),
                            rs.getString("payment_method") != null ? rs.getString("payment_method") : "N/A",
                            "PENDING"
                    ));
                }
            } else if (currentUserRole.equals("WORKSHOP")) {
                ResultSet rs = stmt.executeQuery(serviceQuery);
                while (rs.next()) {
                    pendingList.add(new PendingPayment(
                            rs.getInt("service_id"),
                            "SERVICE",
                            rs.getDate("service_date").toLocalDate(),
                            rs.getString("registration_number"),
                            rs.getString("owner_name"),
                            rs.getDouble("cost"),
                            rs.getString("payment_method") != null ? rs.getString("payment_method") : "N/A",
                            "PENDING"
                    ));
                }
            } else {
                ResultSet rs = stmt.executeQuery(violationQuery);
                while (rs.next()) {
                    pendingList.add(new PendingPayment(
                            rs.getInt("violation_id"),
                            "VIOLATION",
                            rs.getDate("violation_date").toLocalDate(),
                            rs.getString("registration_number"),
                            rs.getString("owner_name"),
                            rs.getDouble("fine_amount"),
                            rs.getString("payment_method") != null ? rs.getString("payment_method") : "N/A",
                            "PENDING"
                    ));
                }
                rs = stmt.executeQuery(serviceQuery);
                while (rs.next()) {
                    pendingList.add(new PendingPayment(
                            rs.getInt("service_id"),
                            "SERVICE",
                            rs.getDate("service_date").toLocalDate(),
                            rs.getString("registration_number"),
                            rs.getString("owner_name"),
                            rs.getDouble("cost"),
                            rs.getString("payment_method") != null ? rs.getString("payment_method") : "N/A",
                            "PENDING"
                    ));
                }
            }

            pendingCountLabel.setText(pendingList.size() + " pending");
            statusLabel.setText("Loaded " + pendingList.size() + " pending payments");
            updateProgress(0.5);

        } catch (SQLException e) {
            statusLabel.setText("Error loading pending payments: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void approvePayment(PendingPayment payment) {
        if (currentUserRole.equals("POLICE") && !payment.getType().equals("VIOLATION")) {
            showAlert("Permission Denied", "Police can only approve violation payments!");
            return;
        }

        if (currentUserRole.equals("WORKSHOP") && !payment.getType().equals("SERVICE")) {
            showAlert("Permission Denied", "Workshop can only approve service payments!");
            return;
        }

        if (currentUserRole.equals("ADMIN")) {
            showAlert("Permission Denied", "Admin cannot approve payments.");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Approve Payment");
        confirm.setHeaderText("Confirm Payment Approval");
        confirm.setContentText("Approve " + payment.getType() + " payment of $" + payment.getAmount() +
                " for vehicle " + payment.getVehicle() + "?");

        if (confirm.showAndWait().get() == ButtonType.OK) {
            String table = payment.getType().equals("VIOLATION") ? "violations" : "service_record";
            String idColumn = payment.getType().equals("VIOLATION") ? "violation_id" : "service_id";
            String query = "UPDATE " + table + " SET payment_status = 'PAID', " +
                    "approved_by = ?, approved_date = ? WHERE " + idColumn + " = ?";

            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement pstmt = conn.prepareStatement(query)) {

                pstmt.setString(1, currentUserRole);
                pstmt.setDate(2, Date.valueOf(LocalDate.now()));
                pstmt.setInt(3, payment.getId());

                int result = pstmt.executeUpdate();
                if (result > 0) {
                    statusLabel.setText("Payment approved successfully!");
                    updateProgress(0.8);

                    loadPendingPayments();
                    loadPaymentHistory();
                    loadFinancialSummary();
                    updateProgress(1.0);

                    Alert success = new Alert(Alert.AlertType.INFORMATION);
                    success.setTitle("Approved");
                    success.setHeaderText(null);
                    success.setContentText(payment.getType() + " payment has been approved.");
                    success.showAndWait();

                    updateProgress(0.5);
                }

            } catch (SQLException e) {
                statusLabel.setText("Error approving payment: " + e.getMessage());
                showAlert("Error", "Could not approve payment: " + e.getMessage());
            }
        }
    }

    private void loadPaymentHistory() {
        String violationQuery = "SELECT v.violation_id, v.violation_date, v.violation_type, v.fine_amount, " +
                "v.payment_date, v.approved_by, veh.registration_number, COALESCE(c.full_name, 'Unknown') as owner_name " +
                "FROM violations v " +
                "JOIN vehicles veh ON v.vehicle_id = veh.vehicle_id " +
                "LEFT JOIN customers c ON veh.owner_id = c.customer_id " +
                "WHERE v.payment_status = 'PAID' ORDER BY v.payment_date DESC";

        String serviceQuery = "SELECT s.service_id, s.service_date, s.service_type, s.cost, " +
                "s.payment_date, s.approved_by, veh.registration_number, COALESCE(c.full_name, 'Unknown') as owner_name " +
                "FROM service_record s " +
                "JOIN vehicles veh ON s.vehicle_id = veh.vehicle_id " +
                "LEFT JOIN customers c ON veh.owner_id = c.customer_id " +
                "WHERE s.payment_status = 'PAID' ORDER BY s.payment_date DESC";

        historyList.clear();

        try (Connection conn = DBConnection.getConnection()) {
            if (conn == null) return;

            Statement stmt = conn.createStatement();

            if (currentUserRole.equals("POLICE")) {
                ResultSet rs = stmt.executeQuery(violationQuery);
                while (rs.next()) {
                    historyList.add(new PaymentHistory(
                            rs.getInt("violation_id"),
                            "VIOLATION",
                            rs.getDate("violation_date").toLocalDate(),
                            rs.getString("registration_number"),
                            rs.getString("owner_name"),
                            rs.getDouble("fine_amount"),
                            rs.getDate("payment_date") != null ? rs.getDate("payment_date").toLocalDate() : null,
                            rs.getString("approved_by") != null ? rs.getString("approved_by") : "N/A"
                    ));
                }
            } else if (currentUserRole.equals("WORKSHOP")) {
                ResultSet rs = stmt.executeQuery(serviceQuery);
                while (rs.next()) {
                    historyList.add(new PaymentHistory(
                            rs.getInt("service_id"),
                            "SERVICE",
                            rs.getDate("service_date").toLocalDate(),
                            rs.getString("registration_number"),
                            rs.getString("owner_name"),
                            rs.getDouble("cost"),
                            rs.getDate("payment_date") != null ? rs.getDate("payment_date").toLocalDate() : null,
                            rs.getString("approved_by") != null ? rs.getString("approved_by") : "N/A"
                    ));
                }
            } else {
                ResultSet rs = stmt.executeQuery(violationQuery);
                while (rs.next()) {
                    historyList.add(new PaymentHistory(
                            rs.getInt("violation_id"),
                            "VIOLATION",
                            rs.getDate("violation_date").toLocalDate(),
                            rs.getString("registration_number"),
                            rs.getString("owner_name"),
                            rs.getDouble("fine_amount"),
                            rs.getDate("payment_date") != null ? rs.getDate("payment_date").toLocalDate() : null,
                            rs.getString("approved_by") != null ? rs.getString("approved_by") : "N/A"
                    ));
                }
                rs = stmt.executeQuery(serviceQuery);
                while (rs.next()) {
                    historyList.add(new PaymentHistory(
                            rs.getInt("service_id"),
                            "SERVICE",
                            rs.getDate("service_date").toLocalDate(),
                            rs.getString("registration_number"),
                            rs.getString("owner_name"),
                            rs.getDouble("cost"),
                            rs.getDate("payment_date") != null ? rs.getDate("payment_date").toLocalDate() : null,
                            rs.getString("approved_by") != null ? rs.getString("approved_by") : "N/A"
                    ));
                }
            }

        } catch (SQLException e) {
            statusLabel.setText("Error loading payment history: " + e.getMessage());
        }
    }

    private void loadFinancialSummary() {
        double violationsTotal = 0;
        double servicesTotal = 0;

        try (Connection conn = DBConnection.getConnection()) {
            if (conn == null) return;

            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery("SELECT COALESCE(SUM(fine_amount), 0) FROM violations WHERE payment_status = 'PAID'");
            if (rs.next()) violationsTotal = rs.getDouble(1);

            rs = stmt.executeQuery("SELECT COALESCE(SUM(cost), 0) FROM service_record WHERE payment_status = 'PAID'");
            if (rs.next()) servicesTotal = rs.getDouble(1);

        } catch (SQLException e) {
            statusLabel.setText("Error loading summary: " + e.getMessage());
        }

        totalViolationsAmount.setText(String.format("$%,.2f", violationsTotal));
        totalServicesAmount.setText(String.format("$%,.2f", servicesTotal));
        grandTotalAmount.setText(String.format("$%,.2f", violationsTotal + servicesTotal));
    }

    @FXML
    private void generateFullReport() {
        StringBuilder report = new StringBuilder();
        report.append("COMPLETE PAYMENT REPORT\n");
        report.append("================================\n\n");
        report.append("Generated: ").append(LocalDate.now()).append("\n");
        report.append("User: ").append(currentUserRole).append("\n\n");
        report.append("FINANCIAL SUMMARY:\n");
        report.append("Violations Collected: ").append(totalViolationsAmount.getText()).append("\n");
        report.append("Services Collected: ").append(totalServicesAmount.getText()).append("\n");
        report.append("GRAND TOTAL: ").append(grandTotalAmount.getText()).append("\n\n");
        report.append("PAYMENT HISTORY:\n");
        report.append("================================\n");

        for (PaymentHistory p : historyList) {
            report.append("ID: ").append(p.getId())
                    .append(" | Type: ").append(p.getType())
                    .append(" | Vehicle: ").append(p.getVehicle())
                    .append(" | Amount: $").append(p.getAmount())
                    .append(" | Paid: ").append(p.getPaymentDate())
                    .append(" | Approved By: ").append(p.getApprovedBy())
                    .append("\n");
        }

        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Payment Report");
        alert.setHeaderText("Complete Payment Report");
        alert.setContentText(report.toString());
        alert.getDialogPane().setPrefWidth(600);
        alert.getDialogPane().setPrefHeight(500);
        alert.showAndWait();
    }

    @FXML
    private void refreshAll() {
        loadPendingPayments();
        loadPaymentHistory();
        loadFinancialSummary();
        statusLabel.setText("All data refreshed!");
        updateProgress(0.7);
    }

    @FXML
    private void goBack() {
        try {
            Stage stage = (Stage) statusLabel.getScene().getWindow();
            String currentTitle = stage.getTitle();
            FXMLLoader loader;

            if (currentTitle.contains("Police")) {
                loader = new FXMLLoader(getClass().getResource("/com/example/vehicless/police.fxml"));
                stage.setTitle("Police Module");
            } else if (currentTitle.contains("Workshop")) {
                loader = new FXMLLoader(getClass().getResource("/com/example/vehicless/workshop.fxml"));
                stage.setTitle("Workshop Module");
            } else {
                loader = new FXMLLoader(getClass().getResource("/com/example/vehicless/admin.fxml"));
                stage.setTitle("Admin Dashboard");
            }

            Scene scene = new Scene(loader.load());
            stage.setScene(scene);
            stage.show();
        } catch (Exception e) {
            statusLabel.setText("Error going back: " + e.getMessage());
            e.printStackTrace();
        }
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
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Exit");
        confirm.setContentText("Are you sure you want to exit?");
        if (confirm.showAndWait().get() == ButtonType.OK) {
            System.exit(0);
        }
    }

    @FXML
    private void showAbout() {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("About");
        alert.setHeaderText("Payment Management Center");
        alert.setContentText("Version 1.0\n\nCentralized payment management for:\n- Violation Fines (Approved by Police)\n- Service Payments (Approved by Workshop)\n\nAdmin can view all payments but cannot approve.");
        alert.showAndWait();
    }

    private void updateProgress(double value) {
        if (progressBar != null) {
            progressBar.setProgress(value);
        }
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}