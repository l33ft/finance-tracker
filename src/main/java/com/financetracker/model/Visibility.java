package com.financetracker.model;

/**
 * Enum representing who can see a transaction.
 * PRIVATE – visible only to the owner.
 * SHARED   – visible to all users in the database (family mode).
 */
public enum Visibility {
    PRIVATE("Private"),
    SHARED("Shared (Family)");

    private final String displayName;

    Visibility(String displayName) {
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
