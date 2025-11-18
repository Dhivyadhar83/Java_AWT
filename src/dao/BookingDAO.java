package dao;

import models.Booking;
import utils.DatabaseConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class BookingDAO {
    public Booking createBooking(Booking booking) {
    String query = "INSERT INTO bookings (customer_id, pickup_location_id, drop_location_id, status, fare, booking_time) " +
              "VALUES (?, ?, ?, ?::booking_status, ?, ?)";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query, Statement.RETURN_GENERATED_KEYS)) {
            
            pstmt.setInt(1, booking.getCustomerId());
            pstmt.setInt(2, booking.getPickupLocationId());
            pstmt.setInt(3, booking.getDropLocationId());
            pstmt.setString(4, booking.getStatus().name());
            pstmt.setDouble(5, booking.getFare());
            pstmt.setTimestamp(6, booking.getBookingTime());
            
            int affectedRows = pstmt.executeUpdate();
            if (affectedRows == 0) {
                throw new SQLException("Creating booking failed, no rows affected.");
            }
            
            try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    booking.setId(generatedKeys.getInt(1));
                    return booking;
                } else {
                    throw new SQLException("Creating booking failed, no ID obtained.");
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }
    
    public boolean updateBookingStatus(int bookingId, Booking.BookingStatus status, Integer driverId) {
    String query = "UPDATE bookings SET status = ?::booking_status, driver_id = ?" +
                      (status == Booking.BookingStatus.COMPLETED ? ", completion_time = CURRENT_TIMESTAMP" : "") +
                      " WHERE id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            
            pstmt.setString(1, status.name());
            if (driverId != null) {
                pstmt.setInt(2, driverId);
            } else {
                pstmt.setNull(2, Types.INTEGER);
            }
            pstmt.setInt(3, bookingId);
            
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    public List<Booking> getBookingsByCustomerId(int customerId) {
        return getBookingsByUserId(customerId, "customer_id");
    }
    
    public List<Booking> getBookingsByDriverId(int driverId) {
        return getBookingsByUserId(driverId, "driver_id");
    }
    
    private List<Booking> getBookingsByUserId(int userId, String userType) {
        List<Booking> bookings = new ArrayList<>();
        String query = "SELECT * FROM bookings WHERE " + userType + " = ? ORDER BY booking_time DESC";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            
            pstmt.setInt(1, userId);
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                bookings.add(extractBookingFromResultSet(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return bookings;
    }
    
    public List<Booking> getPendingBookings() {
        List<Booking> bookings = new ArrayList<>();
        String query = "SELECT * FROM bookings WHERE status = 'PENDING' ORDER BY booking_time";
        
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
            
            while (rs.next()) {
                bookings.add(extractBookingFromResultSet(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return bookings;
    }
    
    private Booking extractBookingFromResultSet(ResultSet rs) throws SQLException {
        return new Booking(
            rs.getInt("id"),
            rs.getInt("customer_id"),
            rs.getObject("driver_id") != null ? rs.getInt("driver_id") : null,
            rs.getInt("pickup_location_id"),
            rs.getInt("drop_location_id"),
            Booking.BookingStatus.valueOf(rs.getString("status")),
            rs.getDouble("fare"),
            rs.getTimestamp("booking_time"),
            rs.getTimestamp("completion_time")
        );
    }
}