package com.financetracker.util;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

/**
 * Utility class for navigating between FXML-based views.
 */
public final class ViewLoader {

    private static final String FXML_BASE_PATH = "/com/financetracker/view/";

    private ViewLoader() {}

    /**
     * Loads an FXML file and replaces the current scene on the given stage.
     */
    public static void loadScene(Stage stage, String fxmlFile, String title) throws IOException {
        FXMLLoader loader = new FXMLLoader(
            ViewLoader.class.getResource(FXML_BASE_PATH + fxmlFile));
        Parent root = loader.load();
        stage.setTitle(title);
        stage.setScene(new Scene(root));
        stage.show();
    }

    /**
     * Loads an FXML file and returns the loader so the caller can obtain
     * the controller.
     */
    public static FXMLLoader getLoader(String fxmlFile) throws IOException {
        FXMLLoader loader = new FXMLLoader(
            ViewLoader.class.getResource(FXML_BASE_PATH + fxmlFile));
        loader.load();
        return loader;
    }
}
