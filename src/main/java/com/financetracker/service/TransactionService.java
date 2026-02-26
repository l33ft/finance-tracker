package com.financetracker.service;

import com.financetracker.dao.TransactionDAO;
import com.financetracker.model.*;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * Service layer for transaction management.
 */
public class TransactionService {

    private final TransactionDAO transactionDAO;

    public TransactionService() {
        this.transactionDAO = new TransactionDAO();
    }


    /**
     * Validates and saves a new transaction.
     */
    public Transaction addTransaction(int userId, TransactionType type,
                                       Category category, String amountStr,
                                       LocalDate date, String description,
                                       Visibility visibility)
            throws TransactionException, SQLException {

        double amount = parseAndValidateAmount(amountStr);
        validateCategory(type, category);
        validateDate(date);

        Transaction t = new Transaction(userId, type, category, amount,
                date, description == null ? "" : description.trim(), visibility);
        return transactionDAO.save(t);
    }

    /**
     * Validates and updates an existing transaction.
     */
    public void updateTransaction(Transaction transaction, TransactionType type,
                                   Category category, String amountStr,
                                   LocalDate date, String description,
                                   Visibility visibility)
            throws TransactionException, SQLException {

        double amount = parseAndValidateAmount(amountStr);
        validateCategory(type, category);
        validateDate(date);

        transaction.setType(type);
        transaction.setCategory(category);
        transaction.setAmount(amount);
        transaction.setDate(date);
        transaction.setDescription(description == null ? "" : description.trim());
        transaction.setVisibility(visibility);
        transactionDAO.update(transaction);
    }

    /**
     * Deletes a transaction, enforcing that only the owner can delete it.
     */
    public void deleteTransaction(Transaction transaction, int requestingUserId)
            throws TransactionException, SQLException {

        if (transaction.getUserId() != requestingUserId) {
            throw new TransactionException(
                "You can only delete your own transactions.");
        }
        transactionDAO.delete(transaction.getId(), requestingUserId);
    }

    /**
     * Retrieves all transactions visible to the user.
     */
    public List<Transaction> getTransactions(int userId, Integer year,
                                              Integer month, Category category)
            throws SQLException {
        return transactionDAO.findVisible(userId, year, month, category);
    }

    /**
     * Calculates the total income for the given list of transactions.
     */
    public double getTotalIncome(List<Transaction> transactions) {
        return transactions.stream()
                .filter(t -> t.getType() == TransactionType.INCOME)
                .mapToDouble(Transaction::getAmount)
                .sum();
    }

    /**
     * Calculates the total expenses for the given list of transactions.
     */
    public double getTotalExpense(List<Transaction> transactions) {
        return transactions.stream()
                .filter(t -> t.getType() == TransactionType.EXPENSE)
                .mapToDouble(Transaction::getAmount)
                .sum();
    }

    /**
     * Calculates the net balance (income − expenses) for the given list.
     */
    public double getBalance(List<Transaction> transactions) {
        return getTotalIncome(transactions) - getTotalExpense(transactions);
    }

    /**
     * Aggregates expense totals by category for use in a PieChart.
     */
    public Map<Category, Double> getExpensesByCategory(List<Transaction> transactions) {
        Map<Category, Double> result = new EnumMap<>(Category.class);

        transactions.stream()
                .filter(t -> t.getType() == TransactionType.EXPENSE)
                .forEach(t -> result.merge(t.getCategory(), t.getAmount(), Double::sum));

        return result;
    }

    // Validation helpers

    private double parseAndValidateAmount(String amountStr) throws TransactionException {
        if (amountStr == null || amountStr.isBlank()) {
            throw new TransactionException("Amount cannot be empty.");
        }
        try {
            double amount = Double.parseDouble(amountStr.trim().replace(',', '.'));
            if (amount <= 0) {
                throw new TransactionException("Amount must be a positive number.");
            }
            if (amount > 999_999_999) {
                throw new TransactionException("Amount is too large.");
            }
            return Math.round(amount * 100.0) / 100.0; // round to 2 decimal places
        } catch (NumberFormatException e) {
            throw new TransactionException(
                "Invalid amount format. Please enter a numeric value (e.g. 42.50).");
        }
    }

    private void validateCategory(TransactionType type, Category category)
            throws TransactionException {
        if (category == null) {
            throw new TransactionException("Please select a category.");
        }
        if (category.getType() != type) {
            throw new TransactionException(
                "Category '" + category.getDisplayName() +
                "' does not match transaction type " + type.getDisplayName() + ".");
        }
    }

    private void validateDate(LocalDate date) throws TransactionException {
        if (date == null) {
            throw new TransactionException("Please select a date.");
        }
        if (date.isAfter(LocalDate.now())) {
            throw new TransactionException("Transaction date cannot be in the future.");
        }
    }

    /**
     * Checked exception for transaction-related business rule violations.
     */
    public static class TransactionException extends Exception {
        public TransactionException(String message) {
            super(message);
        }
    }
}
