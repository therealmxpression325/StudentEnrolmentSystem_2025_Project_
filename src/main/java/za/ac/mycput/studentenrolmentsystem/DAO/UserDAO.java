package za.ac.mycput.studentenrolmentsystem.DAO;

import za.ac.mycput.studentenrolmentsystem.Domain.User;
import za.ac.mycput.studentenrolmentsystem.Connection.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;


/**
 *
 * @author Paul
 */

public class UserDAO {

    public boolean addUser(User user) {
        String sql = "INSERT INTO APP_USER(USERNAME, PASSWORD, ROLES) VALUES (?, ?, ?)";
        try (Connection conn = DBConnection.getConnection(); 
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, user.getUsername());
            ps.setString(2, user.getPassword());
            ps.setString(3, user.getRole());

            int result = ps.executeUpdate();
            if (result > 0) {
                System.out.println("User added: " + user);
                return true;
            }

        } catch (SQLException e) {
            System.err.println("Error adding user: " + e.getMessage());
        }
        return false;
    }

    public List<User> getAllUsers() {
        List<User> users = new ArrayList<>();
        String sql = "SELECT * FROM APP_USER ORDER BY USERNAME";

        try (Connection conn = DBConnection.getConnection(); 
             Statement stmt = conn.createStatement(); 
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                User u = new User(
                        rs.getString("USERNAME"),
                        rs.getString("PASSWORD"),
                        rs.getString("ROLES")
                );
                users.add(u);
            }
            System.out.println("Loaded " + users.size() + " users.");
        } catch (SQLException e) {
            System.err.println("Error loading users: " + e.getMessage());
        }
        return users;
    }

    public User getUserByUsername(String username) {
        String sql = "SELECT * FROM APP_USER WHERE USERNAME = ?";
        try (Connection conn = DBConnection.getConnection(); 
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, username);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                return new User(
                        rs.getString("USERNAME"),
                        rs.getString("PASSWORD"),
                        rs.getString("ROLES")
                );
            }

        } catch (SQLException e) {
            System.err.println("Error getting user: " + e.getMessage());
        }
        return null;
    }

    public boolean deleteUser(String username) {
        String sql = "DELETE FROM APP_USER WHERE USERNAME = ?";
        try (Connection conn = DBConnection.getConnection(); 
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, username);
            int affectedRows = ps.executeUpdate();

            if (affectedRows > 0) {
                System.out.println("User deleted: " + username);
                return true;
            } else {
                System.out.println("No user found with username: " + username);
            }

        } catch (SQLException e) {
            System.err.println("Error deleting user: " + e.getMessage());
        }
        return false;
    }

    public boolean login(String username, String password) {
        String sql = "SELECT * FROM APP_USER WHERE USERNAME = ? AND PASSWORD = ?";
        try (Connection conn = DBConnection.getConnection(); 
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, username);
            ps.setString(2, password);
            ResultSet rs = ps.executeQuery();

            return rs.next();

        } catch (SQLException e) {
            System.err.println("Error during login: " + e.getMessage());
        }
        return false;
    }

}