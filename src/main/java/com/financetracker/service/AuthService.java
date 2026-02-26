package com.financetracker.service;

import at.favre.lib.crypto.bcrypt.BCrypt;
import com.financetracker.dao.UserDAO;
import com.financetracker.model.User;

import java.sql.SQLException;
import java.util.Optional;

/**
 * Service responsible for user authentication: registration and login.
 * This class sits between the controller layer and the DAO layer,
 * encapsulating all business rules for authentication.
 */
public class AuthService {

    // BCrypt cost factor – 12 is a good balance of security vs. speed
    private static final int BCRYPT_COST = 12;

    private final UserDAO userDAO;

    public AuthService() {
        this.userDAO = new UserDAO();
    }

    // Public API
    public User register(String username, String email,
                         String plainPassword, String confirmPassword)
            throws AuthException, SQLException {

        // Input validation
        validateNotBlank(username, "Username");
        validateNotBlank(email, "Email");
        validateNotBlank(plainPassword, "Password");

        if (username.trim().length() < 3 || username.trim().length() > 30) {
            throw new AuthException("Username must be between 3 and 30 characters.");
        }
        if (!email.trim().matches("^[\\w.+-]+@[\\w-]+\\.[\\w.]+$")) {
            throw new AuthException("Please enter a valid email address.");
        }
        if (plainPassword.length() < 6) {
            throw new AuthException("Password must be at least 6 characters long.");
        }
        if (!plainPassword.equals(confirmPassword)) {
            throw new AuthException("Passwords do not match.");
        }

        //Duplicate checks
        if (userDAO.findByUsername(username.trim()).isPresent()) {
            throw new AuthException("Username '" + username.trim() + "' is already taken.");
        }
        if (userDAO.findByEmail(email.trim()).isPresent()) {
            throw new AuthException("An account with this email already exists.");
        }

        // Hash password and save
        String hash = BCrypt.withDefaults().hashToString(BCRYPT_COST, plainPassword.toCharArray());
        User newUser = new User(username.trim(), email.trim().toLowerCase(), hash);
        return userDAO.save(newUser);
    }

    public User login(String username, String plainPassword)
            throws AuthException, SQLException {

        validateNotBlank(username, "Username");
        validateNotBlank(plainPassword, "Password");

        Optional<User> userOpt = userDAO.findByUsername(username.trim());

        if (userOpt.isEmpty()) {
            throw new AuthException("Invalid username or password.");
        }

        User user = userOpt.get();
        BCrypt.Result result = BCrypt.verifyer()
                .verify(plainPassword.toCharArray(), user.getPasswordHash());

        if (!result.verified) {
            throw new AuthException("Invalid username or password.");
        }

        return user;
    }

    private void validateNotBlank(String value, String fieldName) throws AuthException {
        if (value == null || value.isBlank()) {
            throw new AuthException(fieldName + " cannot be empty.");
        }
    }

    public static class AuthException extends Exception {
        public AuthException(String message) {
            super(message);
        }
    }
}
