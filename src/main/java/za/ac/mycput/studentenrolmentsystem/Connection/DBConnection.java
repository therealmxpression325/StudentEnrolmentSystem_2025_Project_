package za.ac.mycput.studentenrolmentsystem.Connection;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {

    private static final String URL = "jdbc:derby:StudEnrolmentDB;create=true";
    private static final String USER = "paul";
    private static final String PASSWORD = "paul123";

    private static Connection conn;

    static {
        try {
            // Load Derby driver
            Class.forName("org.apache.derby.jdbc.ClientDriver");
            System.out.println("Derby JDBC driver loaded successfully");
        } catch (ClassNotFoundException e) {
            System.err.println("Failed to load Derby JDBC driver: " + e.getMessage());
        }
    }

    public static Connection getConnection() throws SQLException {
        if (conn == null || conn.isClosed()) {
            try {
                conn = DriverManager.getConnection(URL, USER, PASSWORD);
                System.out.println("Database connection established successfully");
            } catch (SQLException e) {
                System.err.println("Database connection failed: " + e.getMessage());
                System.err.println("URL: " + URL + ", User: " + USER);
                throw e;
            }
        }
        return conn;
    }

   public static void closeConnection() {
        try {
            if (conn != null && !conn.isClosed()) {
                conn.close();
                System.out.println("Database connection closed");
            }
        } catch (SQLException e) {
            System.err.println("Error closing connection: " + e.getMessage());
        }
    }
    
    // Test connection
    public static void main(String[] args) {
        try {
            getConnection();
            System.out.println("Connection test successful!");
            closeConnection();
        } catch (SQLException e) {
            System.err.println("Connection test failed!");
            e.printStackTrace();
        }
    }
}