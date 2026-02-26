package com.financetracker;

import com.financetracker.dao.DatabaseConnection;
import com.financetracker.util.ViewLoader;
import javafx.application.Application;
import javafx.stage.Stage;

import java.sql.SQLException;

public class MainApp extends Application {

    @Override
    public void start(Stage primaryStage) {
        //database initial
        try {
            DatabaseConnection.initializeDatabase();
        } catch (SQLException e) {
            System.err.println("Fatal: could not initialise the database – " + e.getMessage());
            System.exit(1);
        }

        // load login screen
        try {
            primaryStage.setResizable(true);
            primaryStage.setMinWidth(800);
            primaryStage.setMinHeight(600);
            ViewLoader.loadScene(primaryStage, "login.fxml", "Finance Tracker – Sign In");
        } catch (Exception e) {
            System.err.println("Fatal: could not load the login screen – " + e.getMessage());
            e.printStackTrace();
            System.exit(1);
        }

        // close DB connection on window close
        primaryStage.setOnCloseRequest(event -> DatabaseConnection.closeConnection());
    }

    public static void main(String[] args) {
        launch(args);
    }
}
