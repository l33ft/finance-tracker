package com.financetracker.util;

import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.ButtonType;

import java.util.Optional;

/**
 * Utility class with static factory methods for creating JavaFX dialogs.
 */
public final class AlertUtil {

    private static final String APP_TITLE = "Finance Tracker";

    // Prevent instantiation
    private AlertUtil() {}

    public static void showError(String header, String content) {
        show(AlertType.ERROR, header, content);
    }

    public static void showInfo(String header, String content) {
        show(AlertType.INFORMATION, header, content);
    }

    public static void showWarning(String header, String content) {
        show(AlertType.WARNING, header, content);
    }

    /**
     * Shows a YES/NO confirmation dialog.
     */
    public static boolean showConfirmation(String header, String content) {
        Alert alert = new Alert(AlertType.CONFIRMATION);
        alert.setTitle(APP_TITLE);
        alert.setHeaderText(header);
        alert.setContentText(content);
        Optional<ButtonType> result = alert.showAndWait();
        return result.isPresent() && result.get() == ButtonType.OK;
    }

    // Internal helper
    private static void show(AlertType type, String header, String content) {
        Alert alert = new Alert(type);
        alert.setTitle(APP_TITLE);
        alert.setHeaderText(header);
        alert.setContentText(content);
        alert.showAndWait();
    }
}
