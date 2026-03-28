/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package za.ac.mycput.studentenrolmentsystem.setup;

/**
 *
 * @author Paul
 */
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;

public class AddStatusColumn {
    public static void main(String[] args) {
        String url = "jdbc:derby://localhost:1527/StudEnrolmentDB;create=true";
        String user = "paul";
        String password = "paul123";
        
        try (Connection conn = DriverManager.getConnection(url, user, password);
             Statement stmt = conn.createStatement()) {
            
            // Add STATUS column
            try {
                String alterTableSQL = "ALTER TABLE ENROLLMENT ADD COLUMN STATUS VARCHAR(20) DEFAULT 'PENDING'";
                stmt.execute(alterTableSQL);
                System.out.println("Successfully added STATUS column to ENROLLMENT table");
                
                // Update existing records
                String updateExistingSQL = "UPDATE ENROLLMENT SET STATUS = 'APPROVED' WHERE STATUS IS NULL";
                int updatedRows = stmt.executeUpdate(updateExistingSQL);
                System.out.println("Updated " + updatedRows + " existing enrollments to APPROVED status");
                
            } catch (Exception e) {
                System.out.println("STATUS column might already exist: " + e.getMessage());
            }
            
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}