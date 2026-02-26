package com.financetracker.model;

/**
 * Enum representing the type of financial transaction.
 * INCOME – money coming in (salary, bonus, etc.)
 * EXPENSE – money going out (bills, food, etc.)
 */
public enum TransactionType {
    INCOME("Income"),
    EXPENSE("Expense");

    private final String displayName;

    TransactionType(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    @Override
    public String toString() {
        return displayName;
    }
}
