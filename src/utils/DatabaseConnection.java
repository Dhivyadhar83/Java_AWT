package utils;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseConnection {
    private static final String URL = "jdbc:postgresql://localhost:5432/cab_booking";
    private static final String USERNAME = "postgres";
    private static final String PASSWORD = "1234";
    
    private static Connection connection = null;
    
    public static Connection getConnection() {
        try {
            if (connection == null || connection.isClosed()) {
                try {
                    Class.forName("org.postgresql.Driver");
                    connection = DriverManager.getConnection(URL, USERNAME, PASSWORD);
                    createTablesIfNotExist();
                } catch (ClassNotFoundException | SQLException e) {
                    e.printStackTrace();
                    System.err.println("Error connecting to database: " + e.getMessage());
                }
            }
        } catch (SQLException e) {
            // If checking isClosed throws, attempt to create a new connection
            try {
                Class.forName("org.postgresql.Driver");
                connection = DriverManager.getConnection(URL, USERNAME, PASSWORD);
                createTablesIfNotExist();
            } catch (ClassNotFoundException | SQLException ex) {
                ex.printStackTrace();
                System.err.println("Error connecting to database: " + ex.getMessage());
            }
        }
        return connection;
    }
    
    private static void createTablesIfNotExist() {
        try {
            Statement stmt = connection.createStatement();
            
            // Create ENUM types first
            stmt.execute("""
                DO $$ 
                BEGIN
                    IF NOT EXISTS (SELECT 1 FROM pg_type WHERE typname = 'user_role') THEN
                        CREATE TYPE user_role AS ENUM ('CUSTOMER', 'DRIVER', 'ADMIN');
                    END IF;
                    IF NOT EXISTS (SELECT 1 FROM pg_type WHERE typname = 'booking_status') THEN
                        CREATE TYPE booking_status AS ENUM ('PENDING', 'ACCEPTED', 'COMPLETED', 'CANCELLED');
                    END IF;
                END $$;
            """);
            
            // Create users table
            stmt.execute("""
                CREATE TABLE IF NOT EXISTS users (
                    id SERIAL PRIMARY KEY,
                    username VARCHAR(50) UNIQUE NOT NULL,
                    password VARCHAR(50) NOT NULL,
                    role user_role NOT NULL,
                    name VARCHAR(100),
                    phone VARCHAR(15)
                )
            """);
            
            // Create locations table
            stmt.execute("""
                CREATE TABLE IF NOT EXISTS locations (
                    id SERIAL PRIMARY KEY,
                    name CHAR(1) UNIQUE NOT NULL
                )
            """);
            
            // Insert default locations if not exist
            stmt.execute("""
                INSERT INTO locations (name) 
                VALUES ('A'), ('B'), ('C'), ('D'), ('E'), ('F'), ('G'), ('H')
                ON CONFLICT (name) DO NOTHING
            """);
            
            // Create distance_matrix table
            stmt.execute("""
                CREATE TABLE IF NOT EXISTS distance_matrix (
                    from_location_id INTEGER REFERENCES locations(id),
                    to_location_id INTEGER REFERENCES locations(id),
                    distance DOUBLE PRECISION NOT NULL,
                    PRIMARY KEY (from_location_id, to_location_id)
                )
            """);
            
            // Create bookings table
            stmt.execute("""
                CREATE TABLE IF NOT EXISTS bookings (
                    id SERIAL PRIMARY KEY,
                    customer_id INTEGER NOT NULL REFERENCES users(id),
                    driver_id INTEGER REFERENCES users(id),
                    pickup_location_id INTEGER NOT NULL REFERENCES locations(id),
                    drop_location_id INTEGER NOT NULL REFERENCES locations(id),
                    status booking_status NOT NULL,
                    fare DOUBLE PRECISION NOT NULL,
                    booking_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                    completion_time TIMESTAMP
                )
            """);
            
            // Populate distance matrix with sample data if empty
            stmt.execute("""
                INSERT INTO distance_matrix (from_location_id, to_location_id, distance)
                SELECT l1.id, l2.id, 
                    CASE 
                        WHEN l1.id = l2.id THEN 0
                        ELSE ROUND((RANDOM() * 9 + 1)::numeric, 2)
                    END
                FROM locations l1 
                CROSS JOIN locations l2
                ON CONFLICT (from_location_id, to_location_id) DO NOTHING
            """);
            
        } catch (SQLException e) {
            e.printStackTrace();
            System.err.println("Error creating tables: " + e.getMessage());
        }
    }
    
    public static void closeConnection() {
        if (connection != null) {
            try {
                connection.close();
                connection = null;
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }
}