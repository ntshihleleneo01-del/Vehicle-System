package com.example.vehicless.controller;

import javafx.animation.FadeTransition;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.effect.DropShadow;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class LoginController {

    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private Label messageLabel;
    @FXML private Button loginButton;

    private String loggedInRole;
    private String loggedInUsername;
    private int loggedInUserId;

    @FXML
    public void initialize() {
        DropShadow dropShadow = new DropShadow();
        dropShadow.setRadius(15);
        dropShadow.setOffsetX(3);
        dropShadow.setOffsetY(3);
        dropShadow.setColor(javafx.scene.paint.Color.rgb(0, 0, 0, 0.3));
        loginButton.setEffect(dropShadow);

        // Enter key shortcut
        usernameField.setOnKeyPressed(event -> {
            if (event.getCode().toString().equals("ENTER")) handleLogin();
        });
        passwordField.setOnKeyPressed(event -> {
            if (event.getCode().toString().equals("ENTER")) handleLogin();
        });
    }

    @FXML
    private void handleLogin() {
        String username = usernameField.getText().trim();
        String password = passwordField.getText().trim();

        if (username.isEmpty() || password.isEmpty()) {
            messageLabel.setText("Please enter username and password");
            return;
        }

        try (Connection conn = DBConnection.getConnection()) {
            if (conn == null) {
                messageLabel.setText("Database connection failed!");
                return;
            }

            String sql = "SELECT id, username, role FROM users WHERE username = ? AND password = ?";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, username);
            pstmt.setString(2, password);

            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                loggedInUserId = rs.getInt("id");
                loggedInRole = rs.getString("role");
                loggedInUsername = rs.getString("username");
                loadDashboard();
            } else {
                messageLabel.setText("Invalid username or password");
                usernameField.clear();
                passwordField.clear();
                usernameField.requestFocus();
            }

        } catch (Exception e) {
            messageLabel.setText("Login error: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @FXML
    private void handleSignup() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/vehicless/signup.fxml"));
            Scene scene = new Scene(loader.load());
            Stage stage = (Stage) loginButton.getScene().getWindow();
            stage.setScene(scene);
            stage.setTitle("Create Account");
            stage.setResizable(false);
            stage.show();
        } catch (Exception e) {
            messageLabel.setText("Error opening signup: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void loadDashboard() {
        try {
            String fxmlFile;
            String title;

            switch (loggedInRole) {
                case "ADMIN":
                    fxmlFile = "/com/example/vehicless/admin.fxml";
                    title = "Admin Dashboard - " + loggedInUsername;
                    break;
                case "CUSTOMER":
                    fxmlFile = "/com/example/vehicless/customer.fxml";
                    title = "Customer Dashboard - " + loggedInUsername + " - ID:" + loggedInUserId;
                    break;
                case "POLICE":
                    fxmlFile = "/com/example/vehicless/police.fxml";
                    title = "Police Dashboard - " + loggedInUsername;
                    break;
                case "WORKSHOP":
                    fxmlFile = "/com/example/vehicless/workshop.fxml";
                    title = "Workshop Dashboard - " + loggedInUsername;
                    break;
                case "INSURANCE":
                    fxmlFile = "/com/example/vehicless/insurance.fxml";
                    title = "Insurance Dashboard - " + loggedInUsername;
                    break;
                default:
                    messageLabel.setText("Unknown role: " + loggedInRole);
                    return;
            }

            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlFile));
            Scene scene = new Scene(loader.load());

            // For Customer dashboard, pass the customer ID to the controller
            if ("CUSTOMER".equals(loggedInRole)) {
                CustomerController controller = loader.getController();
                controller.setCustomerId(loggedInUserId);
            }

            Stage stage = (Stage) loginButton.getScene().getWindow();
            stage.setScene(scene);
            stage.setTitle(title);
            stage.setMaximized(true);
            stage.show();

        } catch (Exception e) {
            messageLabel.setText("Error loading dashboard: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @FXML
    private void handleExit() {
        System.exit(0);
    }
}