package com.financetracker.controller;

import com.financetracker.model.User;
import com.financetracker.service.AuthService;
import com.financetracker.service.AuthService.AuthException;
import com.financetracker.util.AlertUtil;
import com.financetracker.util.SessionManager;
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
 * Controller for the login screen.
 */
public class LoginController {

    // FXML bindings
    @FXML private TextField     usernameField;
    @FXML private PasswordField passwordField;
    @FXML private Button        loginButton;
    @FXML private Hyperlink     registerLink;

    //Services
    private final AuthService authService = new AuthService();

    //Event handlers

    /**
     * Triggered when the user clicks "Sign In".
     */
    @FXML
    private void handleLogin(ActionEvent event) {
        String username = usernameField.getText();
        String password = passwordField.getText();

        try {
            User user = authService.login(username, password);
            SessionManager.getInstance().setCurrentUser(user);

            // Navigate to the main dashboard
            Stage stage = (Stage) loginButton.getScene().getWindow();
            ViewLoader.loadScene(stage, "main.fxml",
                "Finance Tracker – Welcome, " + user.getUsername());

        } catch (AuthException e) {
            AlertUtil.showError("Login Failed", e.getMessage());
            passwordField.clear();
        } catch (SQLException e) {
            AlertUtil.showError("Database Error",
                "An error occurred while connecting to the database.\n" + e.getMessage());
        } catch (IOException e) {
            AlertUtil.showError("Navigation Error",
                "Could not load the dashboard.\n" + e.getMessage());
        }
    }

    /**
     * Triggered when the user clicks the "Register".
     */
    @FXML
    private void handleGoToRegister(ActionEvent event) {
        try {
            Stage stage = (Stage) registerLink.getScene().getWindow();
            ViewLoader.loadScene(stage, "register.fxml", "Finance Tracker – Create Account");
        } catch (IOException e) {
            AlertUtil.showError("Navigation Error",
                "Could not load the registration screen.\n" + e.getMessage());
        }
    }
}
