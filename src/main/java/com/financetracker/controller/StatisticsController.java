package com.financetracker.controller;

import com.financetracker.model.Category;
import com.financetracker.model.Transaction;
import com.financetracker.service.TransactionService;
import com.financetracker.util.AlertUtil;
import com.financetracker.util.SessionManager;
import com.financetracker.util.ViewLoader;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.chart.*;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.Month;
import java.time.format.TextStyle;
import java.util.*;

/**
 * Controller for the statistics screen.
 */
public class StatisticsController implements Initializable {

    // Filter controls
    @FXML private ComboBox<Integer> yearComboBox;
    @FXML private Button            applyButton;
    @FXML private Button            backButton;

    // Summary labels
    @FXML private Label totalIncomeLabel;
    @FXML private Label totalExpenseLabel;
    @FXML private Label balanceLabel;

    // Charts
    @FXML private PieChart              expensePieChart;
    @FXML private BarChart<String, Number> incomeExpenseBarChart;
    @FXML private CategoryAxis          barChartXAxis;
    @FXML private NumberAxis            barChartYAxis;

    private final TransactionService transactionService = new TransactionService();

    // Initializable

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        int currentYear = LocalDate.now().getYear();
        yearComboBox.setItems(FXCollections.observableArrayList(
            currentYear - 3, currentYear - 2, currentYear - 1, currentYear
        ));
        yearComboBox.setValue(currentYear);

        barChartXAxis.setLabel("Month");
        barChartYAxis.setLabel("Amount");

        loadCharts();
    }

    //Event handlers

    @FXML
    private void handleApply(ActionEvent event) {
        loadCharts();
    }

    @FXML
    private void handleBack(ActionEvent event) {
        try {
            Stage stage = (Stage) backButton.getScene().getWindow();
            String username = SessionManager.getInstance().getCurrentUser().getUsername();
            ViewLoader.loadScene(stage, "main.fxml",
                "Finance Tracker – Welcome, " + username);
        } catch (IOException e) {
            AlertUtil.showError("Navigation Error",
                "Could not return to the dashboard.\n" + e.getMessage());
        }
    }

    // Chart building

    private void loadCharts() {
        int userId = SessionManager.getInstance().getCurrentUser().getId();
        Integer year = yearComboBox.getValue();

        try {
            // Fetch all transactions for the selected year
            List<Transaction> transactions =
                transactionService.getTransactions(userId, year, null, null);

            updateSummaryLabels(transactions);
            buildPieChart(transactions);
            buildBarChart(transactions, year);

        } catch (SQLException e) {
            AlertUtil.showError("Database Error",
                "Could not load statistics.\n" + e.getMessage());
        }
    }

    private void updateSummaryLabels(List<Transaction> transactions) {
        double income  = transactionService.getTotalIncome(transactions);
        double expense = transactionService.getTotalExpense(transactions);
        double balance = income - expense;

        totalIncomeLabel.setText(String.format("+ %.2f", income));
        totalExpenseLabel.setText(String.format("- %.2f", expense));
        balanceLabel.setText(String.format("%.2f", balance));
        balanceLabel.setStyle(balance >= 0
            ? "-fx-text-fill: #27ae60;"
            : "-fx-text-fill: #e74c3c;");
    }

    /**
     * Builds the expense breakdown PieChart.
     */
    private void buildPieChart(List<Transaction> transactions) {
        Map<Category, Double> byCategory =
            transactionService.getExpensesByCategory(transactions);

        ObservableList<PieChart.Data> pieData = FXCollections.observableArrayList();

        byCategory.forEach((category, total) -> {
            String label = category.getDisplayName() + "\n" + String.format("%.2f", total);
            pieData.add(new PieChart.Data(label, total));
        });

        expensePieChart.setData(pieData);
        expensePieChart.setTitle("Expenses by Category");
        expensePieChart.setLegendVisible(true);
        expensePieChart.setLabelsVisible(true);

        if (pieData.isEmpty()) {
            expensePieChart.setTitle("No expense data for selected period");
        }
    }

    /**
     * Builds the monthly income vs. expense {@link BarChart}.
     */
    private void buildBarChart(List<Transaction> allTransactions, Integer year) {
        XYChart.Series<String, Number> incomeSeries  = new XYChart.Series<>();
        XYChart.Series<String, Number> expenseSeries = new XYChart.Series<>();
        incomeSeries.setName("Income");
        expenseSeries.setName("Expense");

        Locale locale = Locale.ENGLISH;

        for (int m = 1; m <= 12; m++) {
            final int month = m;
            String monthLabel = Month.of(m).getDisplayName(TextStyle.SHORT, locale);

            // Filter transactions for this specific month
            List<Transaction> monthTx = allTransactions.stream()
                .filter(t -> t.getDate().getMonthValue() == month)
                .toList();

            double income  = transactionService.getTotalIncome(monthTx);
            double expense = transactionService.getTotalExpense(monthTx);

            incomeSeries.getData().add(new XYChart.Data<>(monthLabel, income));
            expenseSeries.getData().add(new XYChart.Data<>(monthLabel, expense));
        }

        incomeExpenseBarChart.getData().clear();
        incomeExpenseBarChart.getData().addAll(incomeSeries, expenseSeries);
        incomeExpenseBarChart.setTitle("Income vs Expense – " + year);

        // Apply series colours via CSS style classes (set in styles.css)
        incomeSeries.getData().forEach(d ->
            d.getNode().setStyle("-fx-bar-fill: #27ae60;"));
        expenseSeries.getData().forEach(d ->
            d.getNode().setStyle("-fx-bar-fill: #e74c3c;"));
    }
}
