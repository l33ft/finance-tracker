package com.financetracker.dao;

import com.financetracker.model.*;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Data Access Object for Transaction entities.
 */
public class TransactionDAO {

    //Create
    public Transaction save(Transaction transaction) throws SQLException {
        String sql = """
            INSERT INTO transactions
              (user_id, type, category, amount, date, description, visibility)
            VALUES (?, ?, ?, ?, ?, ?, ?)
            """;

        try (PreparedStatement ps = DatabaseConnection.getConnection()
                .prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, transaction.getUserId());
            ps.setString(2, transaction.getType().name());
            ps.setString(3, transaction.getCategory().name());
            ps.setDouble(4, transaction.getAmount());
            ps.setString(5, transaction.getDate().toString());
            ps.setString(6, transaction.getDescription());
            ps.setString(7, transaction.getVisibility().name());
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    transaction.setId(keys.getInt(1));
                }
            }
        }
        return transaction;
    }

    //read
    public List<Transaction> findVisible(int userId,
                                         Integer year, Integer month,
                                         Category category) throws SQLException {

        // Base query joining with users table to get the owner's username
        StringBuilder sql = new StringBuilder("""
            SELECT t.*, u.username AS owner_username
            FROM transactions t
            JOIN users u ON t.user_id = u.id
            WHERE (t.user_id = ? OR t.visibility = 'SHARED')
            """);

        List<Object> params = new ArrayList<>();
        params.add(userId);

        if (year != null) {
            sql.append(" AND strftime('%Y', t.date) = ?");
            params.add(String.format("%04d", year));
        }
        if (month != null) {
            sql.append(" AND strftime('%m', t.date) = ?");
            params.add(String.format("%02d", month));
        }
        if (category != null) {
            sql.append(" AND t.category = ?");
            params.add(category.name());
        }

        sql.append(" ORDER BY t.date DESC");

        return executeQuery(sql.toString(), params);
    }

    public Optional<Transaction> findById(int id) throws SQLException {
        String sql = """
            SELECT t.*, u.username AS owner_username
            FROM transactions t
            JOIN users u ON t.user_id = u.id
            WHERE t.id = ?
            """;

        List<Transaction> results = executeQuery(sql, List.of(id));
        return results.isEmpty() ? Optional.empty() : Optional.of(results.get(0));
    }

    //Update
    public void update(Transaction transaction) throws SQLException {
        String sql = """
            UPDATE transactions
            SET type = ?, category = ?, amount = ?, date = ?,
                description = ?, visibility = ?
            WHERE id = ? AND user_id = ?
            """;

        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql)) {
            ps.setString(1, transaction.getType().name());
            ps.setString(2, transaction.getCategory().name());
            ps.setDouble(3, transaction.getAmount());
            ps.setString(4, transaction.getDate().toString());
            ps.setString(5, transaction.getDescription());
            ps.setString(6, transaction.getVisibility().name());
            ps.setInt(7, transaction.getId());
            ps.setInt(8, transaction.getUserId());  // security: only owner can edit
            ps.executeUpdate();
        }
    }

    //  Delete
    public void delete(int transactionId, int userId) throws SQLException {
        String sql = "DELETE FROM transactions WHERE id = ? AND user_id = ?";

        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, transactionId);
            ps.setInt(2, userId);  // ownership check
            ps.executeUpdate();
        }
    }

    // helpers
    private List<Transaction> executeQuery(String sql, List<Object> params) throws SQLException {
        List<Transaction> results = new ArrayList<>();

        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql)) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    results.add(mapRow(rs));
                }
            }
        }
        return results;
    }

    /**
     * Maps a single {@link ResultSet} row to a {@link Transaction} object.
     */
    private Transaction mapRow(ResultSet rs) throws SQLException {
        return new Transaction(
            rs.getInt("id"),
            rs.getInt("user_id"),
            rs.getString("owner_username"),
            TransactionType.valueOf(rs.getString("type")),
            Category.valueOf(rs.getString("category")),
            rs.getDouble("amount"),
            LocalDate.parse(rs.getString("date")),
            rs.getString("description"),
            Visibility.valueOf(rs.getString("visibility"))
        );
    }
}
