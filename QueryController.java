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

public class QueryController {

    @FXML private TableView<QueryDisplay> queryTable;
    @FXML private TableColumn<QueryDisplay, Integer> colQueryId;
    @FXML private TableColumn<QueryDisplay, String> colCustomerName;
    @FXML private TableColumn<QueryDisplay, String> colVehicleReg;
    @FXML private TableColumn<QueryDisplay, LocalDate> colQueryDate;
    @FXML private TableColumn<QueryDisplay, String> colQueryText;
    @FXML private TableColumn<QueryDisplay, String> colQueryStatus;

    @FXML private TextArea questionArea;
    @FXML private TextArea responseArea;
    @FXML private Label statusLabel;
    @FXML private Label selectedQueryLabel;

    private ObservableList<QueryDisplay> queryList = FXCollections.observableArrayList();
    private int selectedQueryId = -1;

    public static class QueryDisplay {
        private int id;
        private String customerName;
        private String vehicleReg;
        private LocalDate queryDate;
        private String queryText;
        private String status;
        private String responseText;

        public QueryDisplay(int id, String customerName, String vehicleReg,
                            LocalDate queryDate, String queryText, String status, String responseText) {
            this.id = id;
            this.customerName = customerName;
            this.vehicleReg = vehicleReg;
            this.queryDate = queryDate;
            this.queryText = queryText;
            this.status = status;
            this.responseText = responseText;
        }

        public int getId() { return id; }
        public String getCustomerName() { return customerName; }
        public String getVehicleReg() { return vehicleReg; }
        public LocalDate getQueryDate() { return queryDate; }
        public String getQueryText() { return queryText; }
        public String getStatus() { return status; }
        public String getResponseText() { return responseText; }
    }

    @FXML
    public void initialize() {
        setupTable();
        loadQueries();

        queryTable.getSelectionModel().selectedItemProperty().addListener(
                (obs, oldSelection, newSelection) -> {
                    if (newSelection != null) {
                        selectedQueryId = newSelection.getId();
                        selectedQueryLabel.setText("Query #" + newSelection.getId() + " from " + newSelection.getCustomerName());
                        questionArea.setText(newSelection.getQueryText());
                        if (newSelection.getResponseText() != null && !newSelection.getResponseText().equals("Awaiting response...")) {
                            responseArea.setText(newSelection.getResponseText());
                        } else {
                            responseArea.clear();
                        }
                    }
                }
        );
    }

    private void setupTable() {
        colQueryId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colCustomerName.setCellValueFactory(new PropertyValueFactory<>("customerName"));
        colVehicleReg.setCellValueFactory(new PropertyValueFactory<>("vehicleReg"));
        colQueryDate.setCellValueFactory(new PropertyValueFactory<>("queryDate"));
        colQueryText.setCellValueFactory(new PropertyValueFactory<>("queryText"));
        colQueryStatus.setCellValueFactory(new PropertyValueFactory<>("status"));

        queryTable.setItems(queryList);

        colQueryStatus.setCellFactory(column -> new TableCell<QueryDisplay, String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setStyle("");
                } else {
                    setText(item);
                    if ("PENDING".equals(item)) {
                        setStyle("-fx-text-fill: #dc3545; -fx-font-weight: bold;");
                    } else if ("RESOLVED".equals(item)) {
                        setStyle("-fx-text-fill: #28a745; -fx-font-weight: bold;");
                    } else if ("IN_PROGRESS".equals(item)) {
                        setStyle("-fx-text-fill: #ffc107; -fx-font-weight: bold;");
                    }
                }
            }
        });
    }

    private void loadQueries() {
        String query = "SELECT q.*, c.full_name as customer_name, v.registration_number " +
                "FROM customer_queries q " +
                "JOIN customers c ON q.customer_id = c.customer_id " +
                "JOIN vehicles v ON q.vehicle_id = v.vehicle_id " +
                "ORDER BY q.query_date DESC";

        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {

            queryList.clear();
            while (rs.next()) {
                queryList.add(new QueryDisplay(
                        rs.getInt("query_id"),
                        rs.getString("customer_name"),
                        rs.getString("registration_number"),
                        rs.getDate("query_date").toLocalDate(),
                        rs.getString("query_text"),
                        rs.getString("status"),
                        rs.getString("response_text") != null ? rs.getString("response_text") : "Awaiting response..."
                ));
            }
            statusLabel.setText("Loaded " + queryList.size() + " queries");

        } catch (SQLException e) {
            statusLabel.setText("Error loading queries: " + e.getMessage());
        }
    }

    @FXML
    private void sendResponse() {
        if (selectedQueryId == -1) {
            showAlert("No Selection", "Please select a query to respond to.");
            return;
        }

        String response = responseArea.getText().trim();
        if (response.isEmpty()) {
            showAlert("Empty Response", "Please enter a response before sending.");
            return;
        }

        String query = "UPDATE customer_queries SET response_text = ?, status = 'RESOLVED', resolved_date = ? WHERE query_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setString(1, response);
            pstmt.setDate(2, Date.valueOf(LocalDate.now()));
            pstmt.setInt(3, selectedQueryId);

            int result = pstmt.executeUpdate();
            if (result > 0) {
                statusLabel.setText("Response sent successfully!");
                loadQueries();
                responseArea.clear();
                selectedQueryLabel.setText("No query selected");
                questionArea.clear();
            }

        } catch (SQLException e) {
            statusLabel.setText("Error sending response: " + e.getMessage());
            showAlert("Database Error", e.getMessage());
        }
    }

    @FXML
    private void markInProgress() {
        if (selectedQueryId == -1) {
            showAlert("No Selection", "Please select a query.");
            return;
        }

        String query = "UPDATE customer_queries SET status = 'IN_PROGRESS' WHERE query_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setInt(1, selectedQueryId);
            pstmt.executeUpdate();
            statusLabel.setText("Query marked as IN_PROGRESS");
            loadQueries();

        } catch (SQLException e) {
            statusLabel.setText("Error updating status: " + e.getMessage());
        }
    }

    @FXML
    private void refreshQueries() {
        loadQueries();
        statusLabel.setText("Queries refreshed!");
    }

    @FXML
    private void goBack() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/vehicless/workshop.fxml"));
            Scene scene = new Scene(loader.load());
            Stage stage = (Stage) statusLabel.getScene().getWindow();
            stage.setScene(scene);
            stage.setTitle("Workshop Dashboard");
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
                stage.setTitle("Login");
                stage.setResizable(false);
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
        alert.setHeaderText("Customer Query Management");
        alert.setContentText("Version 1.0\n\nManage customer questions and inquiries.\n\n• View all customer queries\n• Respond to questions\n• Track query status\n\n© 2024 Vehicle Identification System");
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