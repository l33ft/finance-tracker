package com.financetracker.controller;

import com.financetracker.service.AuthService;
import com.financetracker.service.AuthService.AuthException;
import com.financetracker.util.AlertUtil;
import com.financetracker.util.ViewLoader;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.io.IOException;
import java.sql.SQLException;

/**
 * Controller for the registration screen.
 */
public class RegisterController {

    @FXML private TextField     usernameField;
    @FXML private TextField     emailField;
    @FXML private PasswordField passwordField;
    @FXML private PasswordField confirmPasswordField;
    @FXML private Button        registerButton;
    @FXML private Hyperlink     loginLink;

    private final AuthService authService = new AuthService();

    /**
     * Triggered when the user clicks "Create Account".
     */
    @FXML
    private void handleRegister(ActionEvent event) {
        try {
            authService.register(
                usernameField.getText(),
                emailField.getText(),
                passwordField.getText(),
                confirmPasswordField.getText()
            );

            AlertUtil.showInfo("Account Created",
                "Your account has been created successfully!\nPlease sign in.");

            navigateToLogin();

        } catch (AuthException e) {
            AlertUtil.showError("Registration Failed", e.getMessage());
        } catch (SQLException e) {
            AlertUtil.showError("Database Error",
                "An error occurred while saving your account.\n" + e.getMessage());
        }
    }

    /** Navigates back to the login screen. */
    @FXML
    private void handleGoToLogin(ActionEvent event) {
        navigateToLogin();
    }

    private void navigateToLogin() {
        try {
            Stage stage = (Stage) registerButton.getScene().getWindow();
            ViewLoader.loadScene(stage, "login.fxml", "Finance Tracker – Sign In");
        } catch (IOException e) {
            AlertUtil.showError("Navigation Error",
                "Could not load the login screen.\n" + e.getMessage());
        }
    }
}
