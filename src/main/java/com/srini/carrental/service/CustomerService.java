package com.srini.carrental.service;

import com.srini.carrental.config.DatabaseConnection;
import com.srini.carrental.model.BookingReceipt;
import com.srini.carrental.model.Vehicle;
import com.srini.carrental.util.BookingValidator;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public final class CustomerService {
    public List<Vehicle> listVehicles() throws SQLException {
        String sql = "SELECT vehicle_id, model, brand, available, rate_per_day, service_date FROM vehicles ORDER BY vehicle_id";
        List<Vehicle> vehicles = new ArrayList<>();
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {
            while (result.next()) vehicles.add(vehicle(result));
        }
        return vehicles;
    }

    public Vehicle findVehicle(long vehicleId) throws SQLException {
        String sql = "SELECT vehicle_id, model, brand, available, rate_per_day, service_date FROM vehicles WHERE vehicle_id = ?";
        try (Connection connection = DatabaseConnection.getConnection(); PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, vehicleId);
            try (ResultSet result = statement.executeQuery()) { return result.next() ? vehicle(result) : null; }
        }
    }

    public BookingReceipt book(String customerEmail, long vehicleId, LocalDate startDate, LocalDate endDate) throws SQLException {
        long days = BookingValidator.rentalDays(startDate, endDate);
        try (Connection connection = DatabaseConnection.getConnection()) {
            connection.setAutoCommit(false);
            try {
                // Conditional update prevents two concurrent requests from booking the same available vehicle.
                try (PreparedStatement reserve = connection.prepareStatement(
                        "UPDATE vehicles SET available = FALSE WHERE vehicle_id = ? AND available = TRUE")) {
                    reserve.setLong(1, vehicleId);
                    if (reserve.executeUpdate() != 1) throw new IllegalStateException("Vehicle is unavailable or does not exist.");
                }
                BigDecimal rate = vehicleRate(connection, vehicleId);
                BigDecimal total = rate.multiply(BigDecimal.valueOf(days)).setScale(2, RoundingMode.HALF_UP);
                long bookingId;
                try (PreparedStatement insert = connection.prepareStatement(
                        "INSERT INTO bookings (customer_email, vehicle_id, start_date, end_date, total_cost) VALUES (?, ?, ?, ?, ?)", Statement.RETURN_GENERATED_KEYS)) {
                    insert.setString(1, customerEmail);
                    insert.setLong(2, vehicleId);
                    insert.setDate(3, Date.valueOf(startDate));
                    insert.setDate(4, Date.valueOf(endDate));
                    insert.setBigDecimal(5, total);
                    insert.executeUpdate();
                    try (ResultSet keys = insert.getGeneratedKeys()) {
                        if (!keys.next()) throw new SQLException("Booking was created but no ID was returned.");
                        bookingId = keys.getLong(1);
                    }
                }
                connection.commit();
                return new BookingReceipt(bookingId, startDate, endDate, total);
            } catch (Exception exception) {
                connection.rollback();
                if (exception instanceof SQLException) throw (SQLException) exception;
                if (exception instanceof RuntimeException) throw (RuntimeException) exception;
                throw new IllegalStateException("Unable to create booking.", exception);
            } finally { connection.setAutoCommit(true); }
        }
    }

    public void cancelBooking(String customerEmail, long bookingId) throws SQLException {
        try (Connection connection = DatabaseConnection.getConnection()) {
            connection.setAutoCommit(false);
            try {
                long vehicleId;
                try (PreparedStatement find = connection.prepareStatement(
                        "SELECT vehicle_id FROM bookings WHERE booking_id = ? AND customer_email = ? FOR UPDATE")) {
                    find.setLong(1, bookingId);
                    find.setString(2, customerEmail);
                    try (ResultSet result = find.executeQuery()) {
                        if (!result.next()) throw new IllegalArgumentException("Booking not found.");
                        vehicleId = result.getLong("vehicle_id");
                    }
                }
                try (PreparedStatement delete = connection.prepareStatement("DELETE FROM bookings WHERE booking_id = ?")) {
                    delete.setLong(1, bookingId);
                    delete.executeUpdate();
                }
                try (PreparedStatement release = connection.prepareStatement("UPDATE vehicles SET available = TRUE WHERE vehicle_id = ?")) {
                    release.setLong(1, vehicleId);
                    release.executeUpdate();
                }
                connection.commit();
            } catch (Exception exception) {
                connection.rollback();
                if (exception instanceof SQLException) throw (SQLException) exception;
                if (exception instanceof RuntimeException) throw (RuntimeException) exception;
                throw new IllegalStateException("Unable to cancel booking.", exception);
            } finally { connection.setAutoCommit(true); }
        }
    }

    public void extendBooking(String customerEmail, long bookingId, int days) throws SQLException {
        if (days <= 0) throw new IllegalArgumentException("Extension must be at least one day.");
        String sql = "UPDATE bookings SET end_date = DATE_ADD(end_date, INTERVAL ? DAY) WHERE booking_id = ? AND customer_email = ?";
        try (Connection connection = DatabaseConnection.getConnection(); PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, days); statement.setLong(2, bookingId); statement.setString(3, customerEmail);
            if (statement.executeUpdate() != 1) throw new IllegalArgumentException("Booking not found.");
        }
    }

    public void fileComplaint(String customerEmail, long vehicleId, String complaint) throws SQLException {
        if (complaint == null || complaint.isBlank()) throw new IllegalArgumentException("Complaint cannot be empty.");
        String sql = "INSERT INTO complaints (customer_email, vehicle_id, complaint, filed_on) VALUES (?, ?, ?, CURRENT_DATE)";
        try (Connection connection = DatabaseConnection.getConnection(); PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, customerEmail); statement.setLong(2, vehicleId); statement.setString(3, complaint.trim());
            statement.executeUpdate();
        }
    }

    private BigDecimal vehicleRate(Connection connection, long vehicleId) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement("SELECT rate_per_day FROM vehicles WHERE vehicle_id = ?")) {
            statement.setLong(1, vehicleId);
            try (ResultSet result = statement.executeQuery()) {
                if (!result.next()) throw new SQLException("Vehicle disappeared during booking.");
                return result.getBigDecimal("rate_per_day");
            }
        }
    }

    private Vehicle vehicle(ResultSet result) throws SQLException {
        return new Vehicle(result.getLong("vehicle_id"), result.getString("model"), result.getString("brand"),
                result.getBoolean("available"), result.getBigDecimal("rate_per_day"), result.getDate("service_date").toLocalDate());
    }
}
