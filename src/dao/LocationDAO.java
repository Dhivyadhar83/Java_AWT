package dao;

import models.Location;
import utils.DatabaseConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class LocationDAO {
    public List<Location> getAllLocations() {
        List<Location> locations = new ArrayList<>();
        String query = "SELECT * FROM locations ORDER BY name";
        
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
            
            while (rs.next()) {
                locations.add(new Location(
                    rs.getInt("id"),
                    rs.getString("name").charAt(0)
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return locations;
    }
    
    public Map<String, Double> getDistanceMatrix() {
        Map<String, Double> distances = new HashMap<>();
        String query = """
            SELECT l1.name as from_loc, l2.name as to_loc, dm.distance 
            FROM distance_matrix dm
            JOIN locations l1 ON dm.from_location_id = l1.id
            JOIN locations l2 ON dm.to_location_id = l2.id
        """;
        
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
            
            while (rs.next()) {
                String key = rs.getString("from_loc") + "-" + rs.getString("to_loc");
                distances.put(key, rs.getDouble("distance"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return distances;
    }
    
    public double getDistance(int fromLocationId, int toLocationId) {
        String query = "SELECT distance FROM distance_matrix WHERE from_location_id = ? AND to_location_id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            
            pstmt.setInt(1, fromLocationId);
            pstmt.setInt(2, toLocationId);
            
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return rs.getDouble("distance");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return -1;
    }
}