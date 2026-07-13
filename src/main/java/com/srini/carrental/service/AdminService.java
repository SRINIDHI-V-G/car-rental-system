package com.srini.carrental.service;

import com.srini.carrental.config.DatabaseConnection;
import com.srini.carrental.model.Vehicle;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public final class AdminService {
    public List<String> listCustomers() throws SQLException { return rows("SELECT email, name, phone, address FROM customers ORDER BY name", result ->
            result.getString("name") + " | " + result.getString("email") + " | " + result.getString("phone") + " | " + result.getString("address")); }

    public List<String> bookingHistory() throws SQLException { return rows("SELECT booking_id, customer_email, vehicle_id, start_date, end_date, total_cost FROM bookings ORDER BY booking_id DESC", result ->
            "#" + result.getLong("booking_id") + " | " + result.getString("customer_email") + " | vehicle " + result.getLong("vehicle_id") + " | " + result.getDate("start_date") + " to " + result.getDate("end_date") + " | Rs. " + result.getBigDecimal("total_cost")); }

    public List<String> complaints() throws SQLException { return rows("SELECT complaint_id, customer_email, vehicle_id, complaint, filed_on FROM complaints ORDER BY complaint_id DESC", result ->
            "#" + result.getLong("complaint_id") + " | " + result.getString("customer_email") + " | vehicle " + result.getLong("vehicle_id") + " | " + result.getString("complaint") + " | " + result.getDate("filed_on")); }

    public List<String> overdueCustomers() throws SQLException { return rows("SELECT DISTINCT customer_email FROM bookings WHERE end_date < CURRENT_DATE", result -> result.getString("customer_email")); }

    public void addVehicle(String model, String brand, BigDecimal ratePerDay, LocalDate serviceDate) throws SQLException {
        String sql = "INSERT INTO vehicles (model, brand, available, rate_per_day, service_date) VALUES (?, ?, TRUE, ?, ?)";
        try (Connection connection = DatabaseConnection.getConnection(); PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, model.trim()); statement.setString(2, brand.trim()); statement.setBigDecimal(3, ratePerDay); statement.setDate(4, Date.valueOf(serviceDate));
            statement.executeUpdate();
        }
    }

    public void removeVehicle(long vehicleId) throws SQLException {
        try (Connection connection = DatabaseConnection.getConnection(); PreparedStatement statement = connection.prepareStatement("DELETE FROM vehicles WHERE vehicle_id = ?")) {
            statement.setLong(1, vehicleId);
            if (statement.executeUpdate() != 1) throw new IllegalArgumentException("Vehicle not found.");
        }
    }

    public void addOffer(String details, BigDecimal discountRate, String applicableDays) throws SQLException {
        if (discountRate.signum() < 0 || discountRate.compareTo(BigDecimal.valueOf(100)) > 0) throw new IllegalArgumentException("Discount must be between 0 and 100.");
        try (Connection connection = DatabaseConnection.getConnection(); PreparedStatement statement = connection.prepareStatement("INSERT INTO offers (offer_details, discount_rate, applicable_days) VALUES (?, ?, ?)")) {
            statement.setString(1, details.trim()); statement.setBigDecimal(2, discountRate); statement.setString(3, applicableDays.trim()); statement.executeUpdate();
        }
    }

    private List<String> rows(String sql, RowFormatter formatter) throws SQLException {
        List<String> rows = new ArrayList<>();
        try (Connection connection = DatabaseConnection.getConnection(); PreparedStatement statement = connection.prepareStatement(sql); ResultSet result = statement.executeQuery()) {
            while (result.next()) rows.add(formatter.format(result));
        }
        return rows;
    }

    @FunctionalInterface private interface RowFormatter { String format(ResultSet result) throws SQLException; }
}
