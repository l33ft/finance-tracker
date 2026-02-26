package com.financetracker.model;

import java.time.LocalDate;

/**
 * Represents a single financial transaction (income or expense).
 */
public class Transaction {

    private int             id;
    private int             userId;        // owner
    private String          ownerUsername; // display-only, populated by DAO join
    private TransactionType type;
    private Category        category;
    private double          amount;
    private LocalDate       date;
    private String          description;
    private Visibility      visibility;

    /** Full constructor used when loading from the database. */
    public Transaction(int id, int userId, String ownerUsername,
                       TransactionType type, Category category,
                       double amount, LocalDate date,
                       String description, Visibility visibility) {
        this.id            = id;
        this.userId        = userId;
        this.ownerUsername = ownerUsername;
        this.type          = type;
        this.category      = category;
        this.amount        = amount;
        this.date          = date;
        this.description   = description;
        this.visibility    = visibility;
    }

    /** Constructor for creating a new transaction (ID assigned by DB). */
    public Transaction(int userId, TransactionType type, Category category,
                       double amount, LocalDate date,
                       String description, Visibility visibility) {
        this(0, userId, "", type, category, amount, date, description, visibility);
    }

    //Getters & Setters

    public int    getId()                   { return id; }
    public void   setId(int id)             { this.id = id; }

    public int    getUserId()               { return userId; }
    public void   setUserId(int userId)     { this.userId = userId; }

    public String getOwnerUsername()                    { return ownerUsername; }
    public void   setOwnerUsername(String ownerUsername){ this.ownerUsername = ownerUsername; }

    public TransactionType getType()                    { return type; }
    public void            setType(TransactionType t)  { this.type = t; }

    public Category getCategory()                       { return category; }
    public void     setCategory(Category category)      { this.category = category; }

    public double   getAmount()                         { return amount; }
    public void     setAmount(double amount)            { this.amount = amount; }

    public LocalDate getDate()                          { return date; }
    public void      setDate(LocalDate date)            { this.date = date; }

    public String   getDescription()                    { return description; }
    public void     setDescription(String description)  { this.description = description; }

    public Visibility getVisibility()                       { return visibility; }
    public void       setVisibility(Visibility visibility)  { this.visibility = visibility; }

    @Override
    public String toString() {
        return "Transaction{id=" + id + ", type=" + type +
               ", category=" + category + ", amount=" + amount +
               ", date=" + date + ", visibility=" + visibility + "}";
    }
}
