package za.ac.mycput.studentenrolmentsystem.DAO;
import za.ac.mycput.studentenrolmentsystem.Domain.Course;
import za.ac.mycput.studentenrolmentsystem.Connection.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import za.ac.mycput.studentenrolmentsystem.Domain.Course;


/**
 *
 * @author Paul
 */

public class CourseDAO {
    
    public boolean addCourse(Course course) {
        String sql = "INSERT INTO COURSE(COURSE_ID, COURSE_NAME) VALUES(?,?)";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
        
            pstmt.setString(1, course.getCourse_id());
            pstmt.setString(2, course.getCourse_name());
           
            int result = pstmt.executeUpdate();
            if (result > 0) {
                System.out.println("Course added: " + course);
                return true;
            }
        } catch (SQLException e) {
            System.err.println("Error adding course: " + e.getMessage());
        }
        return false;
    }
    
    public List<Course> getAllCourses() {
        List<Course> courses = new ArrayList<>();
        String sql = "SELECT * FROM COURSE ORDER BY COURSE_ID";

        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                Course c = new Course(
                    rs.getString("COURSE_ID"),
                    rs.getString("COURSE_NAME")
                );
                courses.add(c);
            }
            System.out.println("Loaded " + courses.size() + " courses.");
        } catch (SQLException e) {
            System.err.println("Error loading courses: " + e.getMessage());
        }
        return courses;
    }
    
    public Course getCourseByID(String course_id) {
        String sql = "SELECT * FROM COURSE WHERE COURSE_ID = ?";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, course_id);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                return new Course(
                    rs.getString("COURSE_ID"),
                    rs.getString("COURSE_NAME")
                );
            }
        } catch (SQLException e) {
            System.err.println("Error getting course: " + e.getMessage());
        }
        return null;
    }
    
    public boolean deleteCourse(String course_id) {
        String sql = "DELETE FROM COURSE WHERE COURSE_ID = ?";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
        
            pstmt.setString(1, course_id);
            int affectedRows = pstmt.executeUpdate();
            
            if (affectedRows > 0) {
                System.out.println("Course deleted: " + course_id);
                return true;
            } else {
                System.out.println("No course with ID: " + course_id);
            }
        } catch (SQLException e) {
            System.err.println("Error deleting course: " + e.getMessage());
        }
        return false;
    }
    
    public boolean updateCourse(Course course) {
        String sql = "UPDATE COURSE SET COURSE_NAME = ? WHERE COURSE_ID = ?";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
        
            pstmt.setString(1, course.getCourse_name());
            pstmt.setString(2, course.getCourse_id());
           
            int result = pstmt.executeUpdate();
            return result > 0;
        } catch (SQLException e) {
            System.err.println("Error updating course: " + e.getMessage());
        }
        return false;
    }
}