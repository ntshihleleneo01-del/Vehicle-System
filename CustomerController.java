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

public class CustomerController {

    // Welcome Label
    @FXML private Label welcomeLabel;

    @FXML private ListView<String> vehicleListView;
    @FXML private TextArea vehicleDetailsArea;

    // Service Table
    @FXML private TableView<ServiceRecordDisplay> serviceTable;
    @FXML private TableColumn<ServiceRecordDisplay, Integer> colServiceId;
    @FXML private TableColumn<ServiceRecordDisplay, Integer> colServiceVehicleId;
    @FXML private TableColumn<ServiceRecordDisplay, LocalDate> colServiceDate;
    @FXML private TableColumn<ServiceRecordDisplay, String> colServiceType;
    @FXML private TableColumn<ServiceRecordDisplay, String> colServiceDesc;
    @FXML private TableColumn<ServiceRecordDisplay, Double> colServiceCost;
    @FXML private TableColumn<ServiceRecordDisplay, String> colServicePaymentStatus;
    @FXML private TableColumn<ServiceRecordDisplay, String> colWorkshop;

    // Violation Table
    @FXML private TableView<ViolationDisplay> violationTable;
    @FXML private TableColumn<ViolationDisplay, Integer> colViolationId;
    @FXML private TableColumn<ViolationDisplay, Integer> colViolationVehicleId;
    @FXML private TableColumn<ViolationDisplay, LocalDate> colViolationDate;
    @FXML private TableColumn<ViolationDisplay, String> colViolationType;
    @FXML private TableColumn<ViolationDisplay, Double> colFineAmount;
    @FXML private TableColumn<ViolationDisplay, String> colViolationStatus;
    @FXML private TableColumn<ViolationDisplay, String> colViolationPaymentStatus;
    @FXML private TableColumn<ViolationDisplay, String> colLocation;

    // Insurance Table
    @FXML private TableView<InsuranceDisplay> insuranceTable;
    @FXML private TableColumn<InsuranceDisplay, Integer> colInsuranceId;
    @FXML private TableColumn<InsuranceDisplay, Integer> colInsuranceVehicleId;
    @FXML private TableColumn<InsuranceDisplay, String> colProvider;
    @FXML private TableColumn<InsuranceDisplay, String> colPolicyNumber;
    @FXML private TableColumn<InsuranceDisplay, String> colInsuranceType;
    @FXML private TableColumn<InsuranceDisplay, LocalDate> colStartDate;
    @FXML private TableColumn<InsuranceDisplay, LocalDate> colExpiryDate;
    @FXML private TableColumn<InsuranceDisplay, Double> colPremiumAmount;
    @FXML private TableColumn<InsuranceDisplay, String> colInsuranceStatus;

    // Queries Table
    @FXML private TableView<QueryDisplay> queriesTable;
    @FXML private TableColumn<QueryDisplay, Integer> colQueryId;
    @FXML private TableColumn<QueryDisplay, Integer> colQueryCustomerId;
    @FXML private TableColumn<QueryDisplay, Integer> colQueryVehicleId;
    @FXML private TableColumn<QueryDisplay, LocalDate> colQueryDate;
    @FXML private TableColumn<QueryDisplay, String> colQueryText;
    @FXML private TableColumn<QueryDisplay, String> colResponseText;
    @FXML private TableColumn<QueryDisplay, String> colQueryStatus;

    @FXML private TextArea newQueryArea;
    @FXML private Label statusLabel;

    private ObservableList<String> vehicleRegNumbers = FXCollections.observableArrayList();
    private ObservableList<ServiceRecordDisplay> serviceList = FXCollections.observableArrayList();
    private ObservableList<ViolationDisplay> violationList = FXCollections.observableArrayList();
    private ObservableList<InsuranceDisplay> insuranceList = FXCollections.observableArrayList();
    private ObservableList<QueryDisplay> queriesList = FXCollections.observableArrayList();

    private int currentCustomerId = -1;
    private int currentVehicleId = 0;
    private String currentVehicleReg = "";
    private String customerFullName = "";
    private String customerEmail = "";
    private String customerPhone = "";
    private String customerAddress = "";

    // ==================== DISPLAY CLASSES ====================

    public static class ServiceRecordDisplay {
        private int serviceId;
        private int vehicleId;
        private LocalDate serviceDate;
        private String serviceType;
        private String description;
        private double cost;
        private String paymentStatus;
        private String workshopName;

        public ServiceRecordDisplay(int serviceId, int vehicleId, LocalDate serviceDate, String serviceType,
                                    String description, double cost, String paymentStatus, String workshopName) {
            this.serviceId = serviceId;
            this.vehicleId = vehicleId;
            this.serviceDate = serviceDate;
            this.serviceType = serviceType;
            this.description = description;
            this.cost = cost;
            this.paymentStatus = paymentStatus;
            this.workshopName = workshopName;
        }

        public int getServiceId() { return serviceId; }
        public int getVehicleId() { return vehicleId; }
        public LocalDate getServiceDate() { return serviceDate; }
        public String getServiceType() { return serviceType; }
        public String getDescription() { return description; }
        public double getCost() { return cost; }
        public String getPaymentStatus() { return paymentStatus; }
        public String getWorkshopName() { return workshopName; }
    }

    public static class ViolationDisplay {
        private int violationId;
        private int vehicleId;
        private LocalDate violationDate;
        private String violationType;
        private double fineAmount;
        private String status;
        private String paymentStatus;
        private String location;

        public ViolationDisplay(int violationId, int vehicleId, LocalDate violationDate, String violationType,
                                double fineAmount, String status, String paymentStatus, String location) {
            this.violationId = violationId;
            this.vehicleId = vehicleId;
            this.violationDate = violationDate;
            this.violationType = violationType;
            this.fineAmount = fineAmount;
            this.status = status;
            this.paymentStatus = paymentStatus;
            this.location = location;
        }

        public int getViolationId() { return violationId; }
        public int getVehicleId() { return vehicleId; }
        public LocalDate getViolationDate() { return violationDate; }
        public String getViolationType() { return violationType; }
        public double getFineAmount() { return fineAmount; }
        public String getStatus() { return status; }
        public String getPaymentStatus() { return paymentStatus; }
        public String getLocation() { return location; }
    }

    public static class InsuranceDisplay {
        private int insuranceId;
        private int vehicleId;
        private String provider;
        private String policyNumber;
        private String insuranceType;
        private LocalDate startDate;
        private LocalDate expiryDate;
        private double premiumAmount;
        private String status;

        public InsuranceDisplay(int insuranceId, int vehicleId, String provider, String policyNumber, String insuranceType,
                                LocalDate startDate, LocalDate expiryDate, double premiumAmount, String status) {
            this.insuranceId = insuranceId;
            this.vehicleId = vehicleId;
            this.provider = provider;
            this.policyNumber = policyNumber;
            this.insuranceType = insuranceType;
            this.startDate = startDate;
            this.expiryDate = expiryDate;
            this.premiumAmount = premiumAmount;
            this.status = status;
        }

        public int getInsuranceId() { return insuranceId; }
        public int getVehicleId() { return vehicleId; }
        public String getProvider() { return provider; }
        public String getPolicyNumber() { return policyNumber; }
        public String getInsuranceType() { return insuranceType; }
        public LocalDate getStartDate() { return startDate; }
        public LocalDate getExpiryDate() { return expiryDate; }
        public double getPremiumAmount() { return premiumAmount; }
        public String getStatus() { return status; }
    }

    public static class QueryDisplay {
        private int queryId;
        private int customerId;
        private int vehicleId;
        private LocalDate queryDate;
        private String queryText;
        private String responseText;
        private String status;

        public QueryDisplay(int queryId, int customerId, int vehicleId, LocalDate queryDate,
                            String queryText, String responseText, String status) {
            this.queryId = queryId;
            this.customerId = customerId;
            this.vehicleId = vehicleId;
            this.queryDate = queryDate;
            this.queryText = queryText;
            this.responseText = responseText;
            this.status = status;
        }

        public int getQueryId() { return queryId; }
        public int getCustomerId() { return customerId; }
        public int getVehicleId() { return vehicleId; }
        public LocalDate getQueryDate() { return queryDate; }
        public String getQueryText() { return queryText; }
        public String getResponseText() { return responseText; }
        public String getStatus() { return status; }
    }

    // ==================== INITIALIZATION ====================

    public void setCustomerId(int customerId) {
        this.currentCustomerId = customerId;
        loadCustomerProfile();
        loadCustomerVehicles();
    }

    @FXML
    public void initialize() {
        setupTables();

        vehicleListView.getSelectionModel().selectedItemProperty().addListener(
                (obs, oldVal, newVal) -> {
                    if (newVal != null) {
                        currentVehicleReg = newVal;
                        getVehicleIdFromReg(newVal);
                        loadVehicleDetails(newVal);
                        loadVehicleServices(newVal);
                        loadVehicleViolations(newVal);
                        loadVehicleInsurance(newVal);
                        loadVehicleQueries();
                    }
                }
        );
    }

    private void getVehicleIdFromReg(String regNumber) {
        String query = "SELECT vehicle_id FROM vehicles WHERE registration_number = ? AND owner_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            pstmt.setString(1, regNumber);
            pstmt.setInt(2, currentCustomerId);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                currentVehicleId = rs.getInt("vehicle_id");
            }
        } catch (SQLException e) {
            statusLabel.setText("Error: " + e.getMessage());
        }
    }

    private void setupTables() {
        // Service Table
        colServiceId.setCellValueFactory(new PropertyValueFactory<>("serviceId"));
        colServiceVehicleId.setCellValueFactory(new PropertyValueFactory<>("vehicleId"));
        colServiceDate.setCellValueFactory(new PropertyValueFactory<>("serviceDate"));
        colServiceType.setCellValueFactory(new PropertyValueFactory<>("serviceType"));
        colServiceDesc.setCellValueFactory(new PropertyValueFactory<>("description"));
        colServiceCost.setCellValueFactory(new PropertyValueFactory<>("cost"));
        colServicePaymentStatus.setCellValueFactory(new PropertyValueFactory<>("paymentStatus"));
        colWorkshop.setCellValueFactory(new PropertyValueFactory<>("workshopName"));
        serviceTable.setItems(serviceList);

        // Violation Table
        colViolationId.setCellValueFactory(new PropertyValueFactory<>("violationId"));
        colViolationVehicleId.setCellValueFactory(new PropertyValueFactory<>("vehicleId"));
        colViolationDate.setCellValueFactory(new PropertyValueFactory<>("violationDate"));
        colViolationType.setCellValueFactory(new PropertyValueFactory<>("violationType"));
        colFineAmount.setCellValueFactory(new PropertyValueFactory<>("fineAmount"));
        colViolationStatus.setCellValueFactory(new PropertyValueFactory<>("status"));
        colViolationPaymentStatus.setCellValueFactory(new PropertyValueFactory<>("paymentStatus"));
        colLocation.setCellValueFactory(new PropertyValueFactory<>("location"));
        violationTable.setItems(violationList);

        // Insurance Table
        colInsuranceId.setCellValueFactory(new PropertyValueFactory<>("insuranceId"));
        colInsuranceVehicleId.setCellValueFactory(new PropertyValueFactory<>("vehicleId"));
        colProvider.setCellValueFactory(new PropertyValueFactory<>("provider"));
        colPolicyNumber.setCellValueFactory(new PropertyValueFactory<>("policyNumber"));
        colInsuranceType.setCellValueFactory(new PropertyValueFactory<>("insuranceType"));
        colStartDate.setCellValueFactory(new PropertyValueFactory<>("startDate"));
        colExpiryDate.setCellValueFactory(new PropertyValueFactory<>("expiryDate"));
        colPremiumAmount.setCellValueFactory(new PropertyValueFactory<>("premiumAmount"));
        colInsuranceStatus.setCellValueFactory(new PropertyValueFactory<>("status"));
        insuranceTable.setItems(insuranceList);

        // Queries Table
        colQueryId.setCellValueFactory(new PropertyValueFactory<>("queryId"));
        colQueryCustomerId.setCellValueFactory(new PropertyValueFactory<>("customerId"));
        colQueryVehicleId.setCellValueFactory(new PropertyValueFactory<>("vehicleId"));
        colQueryDate.setCellValueFactory(new PropertyValueFactory<>("queryDate"));
        colQueryText.setCellValueFactory(new PropertyValueFactory<>("queryText"));
        colResponseText.setCellValueFactory(new PropertyValueFactory<>("responseText"));
        colQueryStatus.setCellValueFactory(new PropertyValueFactory<>("status"));
        queriesTable.setItems(queriesList);
    }

    // ==================== PROFILE METHODS (In Help Menu) ====================

    private void loadCustomerProfile() {
        String query = "SELECT customer_id, full_name, email, phone, address FROM customers WHERE customer_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setInt(1, currentCustomerId);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                customerFullName = rs.getString("full_name");
                customerEmail = rs.getString("email") != null ? rs.getString("email") : "Not provided";
                customerPhone = rs.getString("phone") != null ? rs.getString("phone") : "Not provided";
                customerAddress = rs.getString("address") != null ? rs.getString("address") : "Not provided";
                welcomeLabel.setText("Welcome, " + customerFullName);
            }

        } catch (SQLException e) {
            statusLabel.setText("Error loading profile: " + e.getMessage());
        }
    }

    @FXML
    private void showProfile() {
        StringBuilder profile = new StringBuilder();
        profile.append("╔══════════════════════════════════════════════════════════════════╗\n");
        profile.append("║                      CUSTOMER PROFILE                            ║\n");
        profile.append("╚══════════════════════════════════════════════════════════════════╝\n\n");
        profile.append("Customer ID: ").append(currentCustomerId).append("\n");
        profile.append("Full Name: ").append(customerFullName).append("\n");
        profile.append("Email Address: ").append(customerEmail).append("\n");
        profile.append("Phone Number: ").append(customerPhone).append("\n");
        profile.append("Address: ").append(customerAddress).append("\n");
        profile.append("\n═══════════════════════════════════════════════════════════════════\n");
        profile.append("Account Status: ACTIVE\n");
        profile.append("Member Since: ").append(LocalDate.now().minusMonths(6)).append("\n");

        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("My Profile");
        alert.setHeaderText("Customer Information");
        alert.setContentText(profile.toString());
        alert.getDialogPane().setPrefWidth(500);
        alert.showAndWait();
    }

    @FXML
    private void editProfile() {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Edit Profile");
        dialog.setHeaderText("Update Your Information");

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new javafx.geometry.Insets(20));

        TextField nameField = new TextField(customerFullName);
        TextField emailField = new TextField(customerEmail);
        TextField phoneField = new TextField(customerPhone);
        TextArea addressArea = new TextArea(customerAddress);
        addressArea.setPrefRowCount(3);
        addressArea.setPrefWidth(300);

        grid.add(new Label("Full Name:"), 0, 0);
        grid.add(nameField, 1, 0);
        grid.add(new Label("Email:"), 0, 1);
        grid.add(emailField, 1, 1);
        grid.add(new Label("Phone:"), 0, 2);
        grid.add(phoneField, 1, 2);
        grid.add(new Label("Address:"), 0, 3);
        grid.add(addressArea, 1, 3);

        dialog.getDialogPane().setContent(grid);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        dialog.showAndWait().ifPresent(result -> {
            if (result == ButtonType.OK) {
                updateCustomerProfile(nameField.getText(), emailField.getText(),
                        phoneField.getText(), addressArea.getText());
            }
        });
    }

    private void updateCustomerProfile(String name, String email, String phone, String address) {
        String query = "UPDATE customers SET full_name = ?, email = ?, phone = ?, address = ? WHERE customer_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setString(1, name);
            pstmt.setString(2, email);
            pstmt.setString(3, phone);
            pstmt.setString(4, address);
            pstmt.setInt(5, currentCustomerId);

            int result = pstmt.executeUpdate();
            if (result > 0) {
                statusLabel.setText("Profile updated successfully!");
                loadCustomerProfile(); // Refresh the profile
            } else {
                statusLabel.setText("Failed to update profile.");
            }

        } catch (SQLException e) {
            statusLabel.setText("Error updating profile: " + e.getMessage());
            showAlert("Error", "Could not update profile: " + e.getMessage());
        }
    }

    // ==================== VEHICLE METHODS (Only Customer's Own Vehicles) ====================

    private void loadCustomerVehicles() {
        if (currentCustomerId == -1) {
            statusLabel.setText("Loading your account...");
            return;
        }

        // CRITICAL: Only load vehicles where owner_id matches current customer
        String query = "SELECT vehicle_id, registration_number FROM vehicles WHERE owner_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setInt(1, currentCustomerId);
            ResultSet rs = pstmt.executeQuery();

            vehicleRegNumbers.clear();
            while (rs.next()) {
                vehicleRegNumbers.add(rs.getString("registration_number"));
            }
            vehicleListView.setItems(vehicleRegNumbers);

            if (vehicleRegNumbers.isEmpty()) {
                statusLabel.setText("No vehicles found. Contact admin to assign vehicles.");
            } else {
                statusLabel.setText("Found " + vehicleRegNumbers.size() + " vehicle(s)");
                vehicleListView.getSelectionModel().selectFirst();
            }

        } catch (SQLException e) {
            statusLabel.setText("Error loading vehicles: " + e.getMessage());
        }
    }

    private void loadVehicleDetails(String regNumber) {
        String query = "SELECT v.* FROM vehicles v WHERE v.registration_number = ? AND v.owner_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setString(1, regNumber);
            pstmt.setInt(2, currentCustomerId);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                String details = "VEHICLE DETAILS\n";
                details += "================================\n\n";
                details += "Vehicle ID: " + rs.getInt("vehicle_id") + "\n";
                details += "Registration: " + rs.getString("registration_number") + "\n";
                details += "Make: " + rs.getString("make") + "\n";
                details += "Model: " + rs.getString("model") + "\n";
                details += "Year: " + rs.getInt("year") + "\n";
                details += "Color: " + rs.getString("color") + "\n";
                details += "Status: " + rs.getString("status") + "\n";

                vehicleDetailsArea.setText(details);
            }

        } catch (SQLException e) {
            vehicleDetailsArea.setText("Error: " + e.getMessage());
        }
    }

    // ==================== SERVICE METHODS (Only for Selected Vehicle) ====================

    private void loadVehicleServices(String regNumber) {
        String query = "SELECT s.service_id, s.vehicle_id, s.service_date, s.service_type, s.description, " +
                "s.cost, COALESCE(s.payment_status, 'UNPAID') as payment_status, s.workshop_name FROM service_record s " +
                "JOIN vehicles v ON s.vehicle_id = v.vehicle_id " +
                "WHERE v.registration_number = ? AND v.owner_id = ? ORDER BY s.service_date DESC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setString(1, regNumber);
            pstmt.setInt(2, currentCustomerId);
            ResultSet rs = pstmt.executeQuery();

            serviceList.clear();
            while (rs.next()) {
                serviceList.add(new ServiceRecordDisplay(
                        rs.getInt("service_id"),
                        rs.getInt("vehicle_id"),
                        rs.getDate("service_date").toLocalDate(),
                        rs.getString("service_type"),
                        rs.getString("description"),
                        rs.getDouble("cost"),
                        rs.getString("payment_status"),
                        rs.getString("workshop_name")
                ));
            }

        } catch (SQLException e) {
            serviceList.clear();
        }
    }

    // ==================== VIOLATION METHODS (Only for Selected Vehicle) ====================

    private void loadVehicleViolations(String regNumber) {
        String query = "SELECT v.violation_id, v.vehicle_id, v.violation_date, v.violation_type, v.fine_amount, " +
                "v.status, COALESCE(v.payment_status, 'UNPAID') as payment_status, v.location FROM violations v " +
                "JOIN vehicles veh ON v.vehicle_id = veh.vehicle_id " +
                "WHERE veh.registration_number = ? AND veh.owner_id = ? ORDER BY v.violation_date DESC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setString(1, regNumber);
            pstmt.setInt(2, currentCustomerId);
            ResultSet rs = pstmt.executeQuery();

            violationList.clear();
            while (rs.next()) {
                violationList.add(new ViolationDisplay(
                        rs.getInt("violation_id"),
                        rs.getInt("vehicle_id"),
                        rs.getDate("violation_date").toLocalDate(),
                        rs.getString("violation_type"),
                        rs.getDouble("fine_amount"),
                        rs.getString("status"),
                        rs.getString("payment_status"),
                        rs.getString("location")
                ));
            }

        } catch (SQLException e) {
            violationList.clear();
        }
    }

    // ==================== INSURANCE METHODS (Only for Selected Vehicle) ====================

    private void loadVehicleInsurance(String regNumber) {
        String query = "SELECT i.id, i.vehicle_id, i.provider, i.policy_number, i.insurance_type, " +
                "i.start_date, i.expiry_date, i.premium_amount, i.status FROM insurance i " +
                "JOIN vehicles v ON i.vehicle_id = v.vehicle_id " +
                "WHERE v.registration_number = ? AND v.owner_id = ? ORDER BY i.expiry_date ASC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setString(1, regNumber);
            pstmt.setInt(2, currentCustomerId);
            ResultSet rs = pstmt.executeQuery();

            insuranceList.clear();
            while (rs.next()) {
                insuranceList.add(new InsuranceDisplay(
                        rs.getInt("id"),
                        rs.getInt("vehicle_id"),
                        rs.getString("provider"),
                        rs.getString("policy_number"),
                        rs.getString("insurance_type") != null ? rs.getString("insurance_type") : "N/A",
                        rs.getDate("start_date").toLocalDate(),
                        rs.getDate("expiry_date").toLocalDate(),
                        rs.getDouble("premium_amount"),
                        rs.getString("status")
                ));
            }

        } catch (SQLException e) {
            insuranceList.clear();
        }
    }

    // ==================== QUERY METHODS (Only for Selected Vehicle) ====================

    private void loadVehicleQueries() {
        String query = "SELECT query_id, customer_id, vehicle_id, query_date, query_text, response_text, status " +
                "FROM customer_queries WHERE vehicle_id = ? AND customer_id = ? ORDER BY query_date DESC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setInt(1, currentVehicleId);
            pstmt.setInt(2, currentCustomerId);
            ResultSet rs = pstmt.executeQuery();

            queriesList.clear();
            while (rs.next()) {
                queriesList.add(new QueryDisplay(
                        rs.getInt("query_id"),
                        rs.getInt("customer_id"),
                        rs.getInt("vehicle_id"),
                        rs.getDate("query_date").toLocalDate(),
                        rs.getString("query_text"),
                        rs.getString("response_text") != null ? rs.getString("response_text") : "Awaiting response...",
                        rs.getString("status")
                ));
            }

        } catch (SQLException e) {
            queriesList.clear();
        }
    }

    @FXML
    private void submitQuery() {
        String queryText = newQueryArea.getText().trim();

        if (queryText.isEmpty()) {
            showAlert("Empty Query", "Please type your question before submitting.");
            return;
        }

        if (currentVehicleId == 0) {
            showAlert("No Vehicle Selected", "Please select a vehicle first.");
            return;
        }

        String query = "INSERT INTO customer_queries (customer_id, vehicle_id, query_date, query_text, status) " +
                "VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setInt(1, currentCustomerId);
            pstmt.setInt(2, currentVehicleId);
            pstmt.setDate(3, Date.valueOf(LocalDate.now()));
            pstmt.setString(4, queryText);
            pstmt.setString(5, "PENDING");

            pstmt.executeUpdate();
            statusLabel.setText("Question submitted successfully!");
            newQueryArea.clear();
            loadVehicleQueries();

        } catch (SQLException e) {
            statusLabel.setText("Error submitting query: " + e.getMessage());
            showAlert("Error", "Could not submit your question.");
        }
    }

    @FXML
    private void requestRenewal() {
        if (currentVehicleId == 0) {
            showAlert("No Vehicle Selected", "Please select a vehicle first.");
            return;
        }

        String query = "INSERT INTO customer_queries (customer_id, vehicle_id, query_date, query_text, status) " +
                "VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setInt(1, currentCustomerId);
            pstmt.setInt(2, currentVehicleId);
            pstmt.setDate(3, Date.valueOf(LocalDate.now()));
            pstmt.setString(4, "I would like to request an insurance renewal for my vehicle " + currentVehicleReg);
            pstmt.setString(5, "PENDING");

            pstmt.executeUpdate();
            statusLabel.setText("Renewal request submitted! Workshop will contact you.");
            loadVehicleQueries();

        } catch (SQLException e) {
            statusLabel.setText("Error submitting request: " + e.getMessage());
        }
    }

    @FXML
    private void refreshData() {
        if (currentVehicleReg != null && !currentVehicleReg.isEmpty()) {
            loadVehicleServices(currentVehicleReg);
            loadVehicleViolations(currentVehicleReg);
            loadVehicleInsurance(currentVehicleReg);
            loadVehicleQueries();
            statusLabel.setText("Data refreshed!");
        } else {
            loadCustomerVehicles();
        }
    }

    // ==================== PAYMENT METHODS ====================

    @FXML
    private void payViolation() {
        ViolationDisplay selected = violationTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("No Selection", "Please select a violation to pay");
            return;
        }

        if ("PAID".equals(selected.getPaymentStatus()) || "PENDING_APPROVAL".equals(selected.getPaymentStatus())) {
            showAlert("Already Processed", "This violation has already been paid or is pending approval");
            return;
        }

        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Pay Violation Fine");
        dialog.setHeaderText("Violation: " + selected.getViolationType());

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new javafx.geometry.Insets(20));

        Label amountLabel = new Label("Amount: $" + selected.getFineAmount());
        amountLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 14px;");

        ComboBox<String> paymentMethod = new ComboBox<>();
        paymentMethod.setItems(FXCollections.observableArrayList("Credit Card", "Debit Card", "Mobile Money", "Bank Transfer"));
        paymentMethod.setValue("Credit Card");

        grid.add(amountLabel, 0, 0);
        grid.add(new Label("Payment Method:"), 0, 1);
        grid.add(paymentMethod, 1, 1);

        dialog.getDialogPane().setContent(grid);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        dialog.showAndWait().ifPresent(result -> {
            if (result == ButtonType.OK) {
                processViolationPayment(selected, paymentMethod.getValue());
            }
        });
    }

    private void processViolationPayment(ViolationDisplay violation, String paymentMethod) {
        String query = "UPDATE violations SET payment_status = 'PENDING_APPROVAL', " +
                "payment_method = ?, payment_date = ? WHERE violation_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setString(1, paymentMethod);
            pstmt.setDate(2, Date.valueOf(LocalDate.now()));
            pstmt.setInt(3, violation.getViolationId());

            pstmt.executeUpdate();
            statusLabel.setText("Payment submitted! Waiting for police approval.");
            loadVehicleViolations(currentVehicleReg);

        } catch (SQLException e) {
            statusLabel.setText("Error processing payment: " + e.getMessage());
        }
    }

    @FXML
    private void payService() {
        ServiceRecordDisplay selected = serviceTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("No Selection", "Please select a service to pay");
            return;
        }

        if ("PAID".equals(selected.getPaymentStatus()) || "PENDING_APPROVAL".equals(selected.getPaymentStatus())) {
            showAlert("Already Processed", "This service has already been paid or is pending approval");
            return;
        }

        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Pay Service Bill");
        dialog.setHeaderText("Service: " + selected.getServiceType());

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new javafx.geometry.Insets(20));

        Label amountLabel = new Label("Amount: $" + selected.getCost());
        amountLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 14px;");

        ComboBox<String> paymentMethod = new ComboBox<>();
        paymentMethod.setItems(FXCollections.observableArrayList("Credit Card", "Debit Card", "Mobile Money", "Bank Transfer"));
        paymentMethod.setValue("Credit Card");

        grid.add(amountLabel, 0, 0);
        grid.add(new Label("Payment Method:"), 0, 1);
        grid.add(paymentMethod, 1, 1);

        dialog.getDialogPane().setContent(grid);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        dialog.showAndWait().ifPresent(result -> {
            if (result == ButtonType.OK) {
                processServicePayment(selected, paymentMethod.getValue());
            }
        });
    }

    private void processServicePayment(ServiceRecordDisplay service, String paymentMethod) {
        String query = "UPDATE service_record SET payment_status = 'PENDING_APPROVAL', " +
                "payment_method = ?, payment_date = ? WHERE service_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setString(1, paymentMethod);
            pstmt.setDate(2, Date.valueOf(LocalDate.now()));
            pstmt.setInt(3, service.getServiceId());

            pstmt.executeUpdate();
            statusLabel.setText("Payment submitted! Waiting for workshop approval.");
            loadVehicleServices(currentVehicleReg);

        } catch (SQLException e) {
            statusLabel.setText("Error processing payment: " + e.getMessage());
        }
    }

    // ==================== NAVIGATION METHODS ====================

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
        alert.setHeaderText("Customer Portal");
        alert.setContentText("Version 1.0\n\nCustomer Portal for Vehicle Identification System\n\n• View only your vehicles\n• Track service history\n• View violations\n• Manage insurance\n• Submit queries\n\n© 2024 Vehicle Identification System");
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