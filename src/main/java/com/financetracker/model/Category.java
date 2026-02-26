package com.financetracker.model;

/**
 * Enum of predefined transaction categories.
 */
public enum Category {

    // Income categories
    SALARY("Salary", TransactionType.INCOME),
    FREELANCE("Freelance", TransactionType.INCOME),
    INVESTMENT("Investment", TransactionType.INCOME),
    GIFT("Gift", TransactionType.INCOME),
    OTHER_INCOME("Other Income", TransactionType.INCOME),

    // Expense categories
    FOOD("Food & Groceries", TransactionType.EXPENSE),
    TRANSPORT("Transport", TransactionType.EXPENSE),
    HOUSING("Housing & Rent", TransactionType.EXPENSE),
    UTILITIES("Utilities & Bills", TransactionType.EXPENSE),
    ENTERTAINMENT("Entertainment", TransactionType.EXPENSE),
    HEALTH("Health & Medical", TransactionType.EXPENSE),
    EDUCATION("Education", TransactionType.EXPENSE),
    CLOTHING("Clothing", TransactionType.EXPENSE),
    TRAVEL("Travel", TransactionType.EXPENSE),
    SAVINGS("Savings", TransactionType.EXPENSE),
    OTHER_EXPENSE("Other Expense", TransactionType.EXPENSE);


    private final String displayName;
    private final TransactionType type;

    Category(String displayName, TransactionType type) {
        this.displayName = displayName;
        this.type = type;
    }

    public String getDisplayName() { return displayName; }
    public TransactionType getType() { return type; }

    @Override
    public String toString() { return displayName; }
}
