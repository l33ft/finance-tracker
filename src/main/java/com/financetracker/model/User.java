package com.financetracker.model;

/**
 * Represents a registered user of the application.
 */
public class User {

    private int    id;
    private String username;
    private String email;
    private String passwordHash;   // BCrypt hash – never the raw password

    /** Full constructor used when loading a user from the database. */
    public User(int id, String username, String email, String passwordHash) {
        this.id           = id;
        this.username     = username;
        this.email        = email;
        this.passwordHash = passwordHash;
    }

    /** Constructor used when creating a new user (ID assigned by DB). */
    public User(String username, String email, String passwordHash) {
        this(0, username, email, passwordHash);
    }

    // Getters & Setters

    public int    getId()           { return id; }
    public void   setId(int id)     { this.id = id; }

    public String getUsername()              { return username; }
    public void   setUsername(String u)      { this.username = u; }

    public String getEmail()                 { return email; }
    public void   setEmail(String e)         { this.email = e; }

    public String getPasswordHash()          { return passwordHash; }
    public void   setPasswordHash(String h)  { this.passwordHash = h; }

    @Override
    public String toString() {
        return "User{id=" + id + ", username='" + username + "', email='" + email + "'}";
    }
}
