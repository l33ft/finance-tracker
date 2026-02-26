package com.financetracker.controller;

import com.financetracker.model.Category;
import com.financetracker.model.Transaction;
import com.financetracker.model.TransactionType;
import com.financetracker.service.TransactionService;
import com.financetracker.service.TransactionService.TransactionException;
import com.financetracker.util.AlertUtil;
import com.financetracker.util.SessionManager;
import com.financetracker.util.ViewLoader;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.ResourceBundle;

/**
 * Controller for the main dashboard ({@code main.fxml}).
 */
public class MainController implements Initializable {

    //Summary labels
    @FXML private Label welcomeLabel;
    @FXML private Label totalIncomeLabel;
    @FXML private Label totalExpenseLabel;
    @FXML private Label balanceLabel;

    // Filter controls
    @FXML private ComboBox<String>   monthComboBox;
    @FXML private ComboBox<Integer>  yearComboBox;
    @FXML private ComboBox<Category> categoryComboBox;

    // Transaction table
    @FXML private TableView<Transaction>          transactionTable;
    @FXML private TableColumn<Transaction, String> dateColumn;
    @FXML private TableColumn<Transaction, String> typeColumn;
    @FXML private TableColumn<Transaction, String> categoryColumn;
    @FXML private TableColumn<Transaction, Double> amountColumn;
    @FXML private TableColumn<Transaction, String> descriptionColumn;
    @FXML private TableColumn<Transaction, String> visibilityColumn;
    @FXML private TableColumn<Transaction, String> ownerColumn;

    //Action buttons
    @FXML private Button addButton;
    @FXML private Button editButton;
    @FXML private Button deleteButton;
    @FXML private Button statisticsButton;
    @FXML private Button logoutButton;

    // Service layer
    private final TransactionService transactionService = new TransactionService();

    // Initializable

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        setupWelcomeLabel();
        setupFilterControls();
        setupTableColumns();
        loadTransactions();
    }

    // Setup helpers

    private void setupWelcomeLabel() {
        String username = SessionManager.getInstance().getCurrentUser().getUsername();
        welcomeLabel.setText("Welcome back, " + username + "!");
    }

    private void setupFilterControls() {
        // Month combo: "All Months" + Jan–Dec
        monthComboBox.setItems(FXCollections.observableArrayList(
            "All Months", "January", "February", "March", "April",
            "May", "June", "July", "August", "September",
            "October", "November", "December"
        ));
        monthComboBox.getSelectionModel().selectFirst();

        // Year combo: current year ± 5
        int currentYear = LocalDate.now().getYear();
        yearComboBox.setItems(FXCollections.observableArrayList(
            null, currentYear - 4, currentYear - 3, currentYear - 2,
            currentYear - 1, currentYear, currentYear + 1
        ));
        yearComboBox.setValue(currentYear);
        yearComboBox.setButtonCell(createYearCell());
        yearComboBox.setCellFactory(lv -> createYearCell());

        // Category combo: "All Categories" + all enum values
        categoryComboBox.setItems(FXCollections.observableArrayList(
            (Category) null));
        categoryComboBox.getItems().addAll(Category.values());
        categoryComboBox.getSelectionModel().selectFirst();
        categoryComboBox.setButtonCell(createCategoryCell());
        categoryComboBox.setCellFactory(lv -> createCategoryCell());
    }

    /** Creates a ListCell that shows "All Years" for a null value. */
    private ListCell<Integer> createYearCell() {
        return new ListCell<>() {
            @Override
            protected void updateItem(Integer item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty ? null : (item == null ? "All Years" : String.valueOf(item)));
            }
        };
    }

    /** Creates a ListCell that shows "All Categories" for a null value. */
    private ListCell<Category> createCategoryCell() {
        return new ListCell<>() {
            @Override
            protected void updateItem(Category item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty ? null : (item == null ? "All Categories" : item.getDisplayName()));
            }
        };
    }

    private void setupTableColumns() {
        dateColumn.setCellValueFactory(data ->
            new javafx.beans.property.SimpleStringProperty(
                data.getValue().getDate().toString()));

        typeColumn.setCellValueFactory(data ->
            new javafx.beans.property.SimpleStringProperty(
                data.getValue().getType().getDisplayName()));

        categoryColumn.setCellValueFactory(data ->
            new javafx.beans.property.SimpleStringProperty(
                data.getValue().getCategory().getDisplayName()));

        amountColumn.setCellValueFactory(new PropertyValueFactory<>("amount"));
        amountColumn.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(Double item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setStyle("");
                } else {
                    Transaction tx = getTableView().getItems().get(getIndex());
                    setText(String.format("%.2f", item));
                    // Colour income green, expense red
                    setStyle(tx.getType() == TransactionType.INCOME
                        ? "-fx-text-fill: #27ae60; -fx-font-weight: bold;"
                        : "-fx-text-fill: #e74c3c; -fx-font-weight: bold;");
                }
            }
        });

        descriptionColumn.setCellValueFactory(new PropertyValueFactory<>("description"));

        visibilityColumn.setCellValueFactory(data ->
            new javafx.beans.property.SimpleStringProperty(
                data.getValue().getVisibility().getDisplayName()));

        ownerColumn.setCellValueFactory(data ->
            new javafx.beans.property.SimpleStringProperty(
                data.getValue().getOwnerUsername()));
    }

    // Data loading

    /** Reloads transactions from the database applying current filters. */
    private void loadTransactions() {
        int userId = SessionManager.getInstance().getCurrentUser().getId();

        // Resolve month index (0 = "All Months")
        int monthIndex = monthComboBox.getSelectionModel().getSelectedIndex();
        Integer month  = monthIndex > 0 ? monthIndex : null;

        Integer  year     = yearComboBox.getValue();
        Category category = categoryComboBox.getValue();

        try {
            List<Transaction> transactions =
                transactionService.getTransactions(userId, year, month, category);

            transactionTable.setItems(FXCollections.observableArrayList(transactions));
            updateSummary(transactions);

        } catch (SQLException e) {
            AlertUtil.showError("Database Error",
                "Could not load transactions.\n" + e.getMessage());
        }
    }

    private void updateSummary(List<Transaction> transactions) {
        double income  = transactionService.getTotalIncome(transactions);
        double expense = transactionService.getTotalExpense(transactions);
        double balance = transactionService.getBalance(transactions);

        totalIncomeLabel.setText(String.format("+ %.2f", income));
        totalExpenseLabel.setText(String.format("- %.2f", expense));
        balanceLabel.setText(String.format("%.2f", balance));

        // Apply colour based on balance sign
        balanceLabel.setStyle(balance >= 0
            ? "-fx-text-fill: #27ae60;"
            : "-fx-text-fill: #e74c3c;");
    }

    // Button handlers
    @FXML
    private void handleApplyFilters(ActionEvent event) {
        loadTransactions();
    }

    @FXML
    private void handleClearFilters(ActionEvent event) {
        monthComboBox.getSelectionModel().selectFirst();
        yearComboBox.setValue(LocalDate.now().getYear());
        categoryComboBox.getSelectionModel().selectFirst();
        loadTransactions();
    }

    @FXML
    private void handleAddTransaction(ActionEvent event) {
        openTransactionForm(null);
    }

    @FXML
    private void handleEditTransaction(ActionEvent event) {
        Transaction selected = transactionTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            AlertUtil.showWarning("No Selection", "Please select a transaction to edit.");
            return;
        }
        int currentUserId = SessionManager.getInstance().getCurrentUser().getId();
        if (selected.getUserId() != currentUserId) {
            AlertUtil.showWarning("Permission Denied",
                "You can only edit your own transactions.");
            return;
        }
        openTransactionForm(selected);
    }

    @FXML
    private void handleDeleteTransaction(ActionEvent event) {
        Transaction selected = transactionTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            AlertUtil.showWarning("No Selection", "Please select a transaction to delete.");
            return;
        }

        boolean confirmed = AlertUtil.showConfirmation(
            "Delete Transaction",
            "Are you sure you want to delete this transaction?\nThis action cannot be undone.");

        if (confirmed) {
            int currentUserId = SessionManager.getInstance().getCurrentUser().getId();
            try {
                transactionService.deleteTransaction(selected, currentUserId);
                loadTransactions();
            } catch (TransactionException e) {
                AlertUtil.showError("Delete Failed", e.getMessage());
            } catch (SQLException e) {
                AlertUtil.showError("Database Error",
                    "Could not delete transaction.\n" + e.getMessage());
            }
        }
    }

    @FXML
    private void handleViewStatistics(ActionEvent event) {
        try {
            Stage stage = (Stage) statisticsButton.getScene().getWindow();
            ViewLoader.loadScene(stage, "statistics.fxml", "Finance Tracker – Statistics");
        } catch (IOException e) {
            AlertUtil.showError("Navigation Error",
                "Could not load the statistics screen.\n" + e.getMessage());
        }
    }

    @FXML
    private void handleLogout(ActionEvent event) {
        boolean confirmed = AlertUtil.showConfirmation(
            "Logout", "Are you sure you want to log out?");

        if (confirmed) {
            SessionManager.getInstance().clearSession();
            try {
                Stage stage = (Stage) logoutButton.getScene().getWindow();
                ViewLoader.loadScene(stage, "login.fxml", "Finance Tracker – Sign In");
            } catch (IOException e) {
                AlertUtil.showError("Navigation Error",
                    "Could not return to the login screen.\n" + e.getMessage());
            }
        }
    }

    //Modal transaction form

    /**
     * Opens the transaction add/edit form as a modal dialog.
     */
    private void openTransactionForm(Transaction transaction) {
        try {
            FXMLLoader loader = new FXMLLoader(
                getClass().getResource("/com/financetracker/view/transaction-form.fxml"));
            Parent root = loader.load();

            TransactionFormController controller = loader.getController();
            controller.initData(transaction, this::loadTransactions);

            Stage dialog = new Stage();
            dialog.setTitle(transaction == null ? "Add Transaction" : "Edit Transaction");
            dialog.setScene(new Scene(root));
            dialog.initModality(Modality.APPLICATION_MODAL);
            dialog.initOwner(addButton.getScene().getWindow());
            dialog.setResizable(false);
            dialog.showAndWait();

        } catch (IOException e) {
            AlertUtil.showError("Error",
                "Could not open the transaction form.\n" + e.getMessage());
        }
    }
}
