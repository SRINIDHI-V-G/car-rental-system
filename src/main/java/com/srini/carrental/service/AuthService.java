package com.srini.carrental.service;

import com.srini.carrental.config.DatabaseConnection;
import com.srini.carrental.util.PasswordHasher;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public final class AuthService {
    public void registerCustomer(String name, String email, String phone, String address, String password) throws SQLException {
        String sql = "INSERT INTO customers (email, name, phone, address, password_hash) VALUES (?, ?, ?, ?, ?)";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, email.trim().toLowerCase());
            statement.setString(2, name.trim());
            statement.setString(3, phone.trim());
            statement.setString(4, address.trim());
            statement.setString(5, PasswordHasher.hash(password));
            statement.executeUpdate();
        }
    }

    public boolean customerLogin(String email, String password) throws SQLException {
        return login("SELECT password_hash FROM customers WHERE email = ?", email, password);
    }

    public boolean adminLogin(String username, String password) throws SQLException {
        return login("SELECT password_hash FROM admins WHERE username = ?", username, password);
    }

    /** Creates the initial administrator from environment variables, only when the table is empty. */
    public void createInitialAdminIfNeeded() throws SQLException {
        String username = System.getenv("ADMIN_USERNAME");
        String password = System.getenv("ADMIN_PASSWORD");
        if (username == null || username.isBlank() || password == null || password.isBlank()) return;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement count = connection.prepareStatement("SELECT COUNT(*) FROM admins");
             ResultSet result = count.executeQuery()) {
            result.next();
            if (result.getInt(1) != 0) return;
        }
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement insert = connection.prepareStatement("INSERT INTO admins (username, password_hash) VALUES (?, ?)") ) {
            insert.setString(1, username.trim());
            insert.setString(2, PasswordHasher.hash(password));
            insert.executeUpdate();
            System.out.println("Initial administrator created.");
        }
    }

    private boolean login(String sql, String identity, String password) throws SQLException {
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, identity.trim());
            try (ResultSet result = statement.executeQuery()) {
                return result.next() && PasswordHasher.matches(password, result.getString("password_hash"));
            }
        }
    }
}
