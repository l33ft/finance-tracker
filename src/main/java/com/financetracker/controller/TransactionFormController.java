package com.financetracker.controller;

import com.financetracker.model.*;
import com.financetracker.service.TransactionService;
import com.financetracker.service.TransactionService.TransactionException;
import com.financetracker.util.AlertUtil;
import com.financetracker.util.SessionManager;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.net.URL;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.ResourceBundle;
import java.util.stream.Collectors;

/**
 * Controller for the transaction add/edit modal form.
 */
public class TransactionFormController implements Initializable {

    // FXML bindings
    @FXML private Label                    formTitleLabel;
    @FXML private ToggleGroup             typeToggleGroup;
    @FXML private RadioButton             incomeRadio;
    @FXML private RadioButton             expenseRadio;
    @FXML private ComboBox<Category>      categoryComboBox;
    @FXML private TextField               amountField;
    @FXML private DatePicker              datePicker;
    @FXML private TextArea                descriptionArea;
    @FXML private ComboBox<Visibility>    visibilityComboBox;
    @FXML private Button                  saveButton;
    @FXML private Button                  cancelButton;

    // State
    private Transaction existingTransaction; // null when adding
    private Runnable    onSaveCallback;       // refreshes parent table

    private final TransactionService transactionService = new TransactionService();

    //Initializable

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        // Populate visibility combo
        visibilityComboBox.setItems(FXCollections.observableArrayList(Visibility.values()));
        visibilityComboBox.getSelectionModel().selectFirst();

        // When the type radio changes, filter the category list accordingly
        incomeRadio.setOnAction(e -> updateCategoryCombo(TransactionType.INCOME));
        expenseRadio.setOnAction(e -> updateCategoryCombo(TransactionType.EXPENSE));

        // Default to Expense
        expenseRadio.setSelected(true);
        updateCategoryCombo(TransactionType.EXPENSE);
        datePicker.setValue(LocalDate.now());
    }

    /**
     * Populates the form with data when editing an existing transaction.
     */
    public void initData(Transaction transaction, Runnable onSave) {
        this.existingTransaction = transaction;
        this.onSaveCallback      = onSave;

        if (transaction != null) {
            formTitleLabel.setText("Edit Transaction");

            if (transaction.getType() == TransactionType.INCOME) {
                incomeRadio.setSelected(true);
                updateCategoryCombo(TransactionType.INCOME);
            } else {
                expenseRadio.setSelected(true);
                updateCategoryCombo(TransactionType.EXPENSE);
            }

            categoryComboBox.setValue(transaction.getCategory());
            amountField.setText(String.valueOf(transaction.getAmount()));
            datePicker.setValue(transaction.getDate());
            descriptionArea.setText(transaction.getDescription());
            visibilityComboBox.setValue(transaction.getVisibility());
        } else {
            formTitleLabel.setText("Add Transaction");
        }
    }

    // Event handlers

    @FXML
    private void handleSave(ActionEvent event) {
        TransactionType type = incomeRadio.isSelected()
            ? TransactionType.INCOME : TransactionType.EXPENSE;

        try {
            if (existingTransaction == null) {
                // ADD mode
                int userId = SessionManager.getInstance().getCurrentUser().getId();
                transactionService.addTransaction(
                    userId, type,
                    categoryComboBox.getValue(),
                    amountField.getText(),
                    datePicker.getValue(),
                    descriptionArea.getText(),
                    visibilityComboBox.getValue()
                );
                AlertUtil.showInfo("Success", "Transaction added successfully.");
            } else {
                // EDIT mode
                transactionService.updateTransaction(
                    existingTransaction, type,
                    categoryComboBox.getValue(),
                    amountField.getText(),
                    datePicker.getValue(),
                    descriptionArea.getText(),
                    visibilityComboBox.getValue()
                );
                AlertUtil.showInfo("Success", "Transaction updated successfully.");
            }

            if (onSaveCallback != null) onSaveCallback.run();
            closeDialog();

        } catch (TransactionException e) {
            AlertUtil.showError("Validation Error", e.getMessage());
        } catch (SQLException e) {
            AlertUtil.showError("Database Error",
                "Could not save the transaction.\n" + e.getMessage());
        }
    }

    @FXML
    private void handleCancel(ActionEvent event) {
        closeDialog();
    }

    // Helpers

    /**
     * Filters the category combo to show only categories matching the given type.
     */
    private void updateCategoryCombo(TransactionType type) {
        categoryComboBox.setItems(
            FXCollections.observableArrayList(
                Arrays.stream(Category.values())
                    .filter(c -> c.getType() == type)
                    .collect(Collectors.toList())
            )
        );
        categoryComboBox.getSelectionModel().selectFirst();
    }

    private void closeDialog() {
        ((Stage) saveButton.getScene().getWindow()).close();
    }
}
