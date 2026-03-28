package za.ac.mycput.studentenrolmentsystem.DAO;

import za.ac.mycput.studentenrolmentsystem.Domain.Student;
import za.ac.mycput.studentenrolmentsystem.Connection.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author Paul
 */

public class StudentDAO {
    
    public boolean addStudent(Student student) {
        String sql = "INSERT INTO STUDENT(STUDENT_ID, NAME, SURNAME, EMAIL) VALUES(?,?,?,?)";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
        
            pstmt.setString(1, student.getStudent_id());
            pstmt.setString(2, student.getName());
            pstmt.setString(3, student.getSurname());
            pstmt.setString(4, student.getEmail());
            
            int result = pstmt.executeUpdate();
            if (result > 0) {
                System.out.println("Student added: " + student);
                return true;
            }
        } catch (SQLException e) {
            System.err.println("Error adding student: " + e.getMessage());
        }
        return false;
    }
    
    public List<Student> getAllStudents() {
        List<Student> students = new ArrayList<>();
        String sql = "SELECT * FROM STUDENT ORDER BY STUDENT_ID";

        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                Student s = new Student(
                    rs.getString("STUDENT_ID"),
                    rs.getString("NAME"),
                    rs.getString("SURNAME"),
                    rs.getString("EMAIL")
                );
                students.add(s);
            }
            System.out.println("Loaded " + students.size() + " students.");
        } catch (SQLException e) {
            System.err.println("Error loading students: " + e.getMessage());
        }
        return students;
    }

    public Student getStudentById(String student_id) {
        String sql = "SELECT * FROM STUDENT WHERE STUDENT_ID = ?";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, student_id);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                return new Student(
                    rs.getString("STUDENT_ID"),
                    rs.getString("NAME"),
                    rs.getString("SURNAME"),
                    rs.getString("EMAIL")
                );
            }
        } catch (SQLException e) {
            System.err.println("Error getting student: " + e.getMessage());
        }
        return null;
    }
    
    public boolean deleteStudent(String student_id) {
        String sql = "DELETE FROM STUDENT WHERE STUDENT_ID = ?";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
        
            pstmt.setString(1, student_id);
            int affectedRows = pstmt.executeUpdate();
            
            if (affectedRows > 0) {
                System.out.println("Student deleted: " + student_id);
                return true;
            } else {
                System.out.println("No student with ID: " + student_id);
            }
        } catch (SQLException e) {
            System.err.println("Error deleting student: " + e.getMessage());
        }
        return false;
    }
    
    public boolean updateStudent(Student student) {
        String sql = "UPDATE STUDENT SET NAME = ?, SURNAME = ?, EMAIL = ? WHERE STUDENT_ID = ?";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
        
            pstmt.setString(1, student.getName());
            pstmt.setString(2, student.getSurname());
            pstmt.setString(3, student.getEmail());
            pstmt.setString(4, student.getStudent_id());
           
            int result = pstmt.executeUpdate();
            if (result > 0) {
                System.out.println("Student updated: " + student);
                return true;
            }
        } catch (SQLException e) {
            System.err.println("Error updating student: " + e.getMessage());
        }
        return false;
    }
}