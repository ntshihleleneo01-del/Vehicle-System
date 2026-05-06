package com.example.vehicless.controller;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class SignupController {

    @FXML private TextField username;
    @FXML private PasswordField password;
    @FXML private ComboBox<String> roleBox;
    @FXML private Label message;

    @FXML
    public void initialize() {
        roleBox.getItems().addAll("ADMIN", "CUSTOMER", "POLICE", "WORKSHOP", "INSURANCE");
        roleBox.setValue("CUSTOMER");
    }

    @FXML
    public void register() {
        String user = username.getText().trim();
        String pass = password.getText().trim();
        String role = roleBox.getValue();

        if (user.isEmpty() || pass.isEmpty()) {
            message.setText("Please fill username and password");
            return;
        }

        try (Connection conn = DBConnection.getConnection()) {
            if (conn == null) {
                message.setText("Database connection failed!");
                return;
            }

            // Check if username already exists
            String checkQuery = "SELECT COUNT(*) FROM users WHERE username = ?";
            PreparedStatement checkStmt = conn.prepareStatement(checkQuery);
            checkStmt.setString(1, user);
            ResultSet rs = checkStmt.executeQuery();
            rs.next();
            if (rs.getInt(1) > 0) {
                message.setText("Username already exists!");
                return;
            }

            // Insert user
            String sql = "INSERT INTO users (username, password, role) VALUES (?, ?, ?) RETURNING id";
            PreparedStatement pst = conn.prepareStatement(sql);
            pst.setString(1, user);
            pst.setString(2, pass);
            pst.setString(3, role.toUpperCase());

            ResultSet generatedKeys = pst.executeQuery();
            int userId = -1;
            if (generatedKeys.next()) {
                userId = generatedKeys.getInt(1);
            }

            if (userId == -1) {
                message.setText("Registration failed!");
                return;
            }

            // If role is CUSTOMER, create customer record with the SAME ID
            if ("CUSTOMER".equals(role)) {
                // Use the same ID for customer_id as user_id for consistency
                String customerSql = "INSERT INTO customers (customer_id, user_id, full_name, email) VALUES (?, ?, ?, ?)";
                PreparedStatement customerStmt = conn.prepareStatement(customerSql);
                customerStmt.setInt(1, userId);  // customer_id = user_id
                customerStmt.setInt(2, userId);  // user_id = user_id
                customerStmt.setString(3, user);
                customerStmt.setString(4, user + "@vehicle.com");

                customerStmt.executeUpdate();
            }

            message.setStyle("-fx-text-fill: #28a745;");
            message.setText("Registration successful! Redirecting to login...");

            // Auto redirect after 2 seconds
            new Thread(() -> {
                try { Thread.sleep(2000); } catch (InterruptedException e) {}
                javafx.application.Platform.runLater(() -> {
                    try {
                        FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/vehicless/login.fxml"));
                        Scene scene = new Scene(loader.load());
                        Stage stage = (Stage) username.getScene().getWindow();
                        stage.setScene(scene);
                        stage.setTitle("Login");
                        stage.show();
                    } catch (Exception e) {
                        message.setText("Error redirecting: " + e.getMessage());
                    }
                });
            }).start();

        } catch (Exception e) {
            message.setStyle("-fx-text-fill: #dc3545;");
            message.setText("Error: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @FXML
    public void goToLogin(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/vehicless/login.fxml"));
            Scene scene = new Scene(loader.load());
            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            stage.setScene(scene);
            stage.setTitle("Login");
            stage.show();
        } catch (Exception e) {
            e.printStackTrace();
            message.setText("Error loading login: " + e.getMessage());
        }
    }
}