package za.ac.mycput.studentenrolmentsystem.DAO;

import za.ac.mycput.studentenrolmentsystem.Connection.DBConnection;
import za.ac.mycput.studentenrolmentsystem.Domain.Enrolment;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;


/**
 *
 * @author Paul
 */

public class EnrolmentDAO {
    
    public boolean addEnrolment(Enrolment e) {
        String sql = "INSERT INTO ENROLLMENT (STUDENT_ID, COURSE_ID, STATUS) VALUES (?, ?, 'APPROVED')";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, e.getStudent_id());
            ps.setString(2, e.getCourse_id());
            
            int result = ps.executeUpdate();
            if (result > 0) {
                System.out.println("Enrollment added: " + e);
                return true;
            }

        } catch (SQLException ex) {
            System.err.println("Error adding enrollment: " + ex.getMessage());
        }
        return false;
    }

    public boolean addPendingEnrolment(Enrolment e) {
        String sql = "INSERT INTO ENROLLMENT (STUDENT_ID, COURSE_ID, STATUS) VALUES (?, ?, 'PENDING')";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, e.getStudent_id());
            ps.setString(2, e.getCourse_id());
            
            int result = ps.executeUpdate();
            if (result > 0) {
                System.out.println("Pending enrollment added: " + e.getStudent_id() + " -> " + e.getCourse_id() + " [PENDING]");
                return true;
            }

        } catch (SQLException ex) {
            System.err.println("Error adding pending enrollment: " + ex.getMessage());
            ex.printStackTrace();
        }
        return false;
    }

    public boolean approveEnrollment(String studentId, String courseId) {
        String sql = "UPDATE ENROLLMENT SET STATUS = 'APPROVED' WHERE STUDENT_ID = ? AND COURSE_ID = ? AND STATUS = 'PENDING'";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, studentId);
            ps.setString(2, courseId);
            
            int result = ps.executeUpdate();
            if (result > 0) {
                System.out.println("Enrollment approved: " + studentId + " - " + courseId);
                return true;
            } else {
                System.out.println("No pending enrollment found to approve: " + studentId + " - " + courseId);
            }

        } catch (SQLException e) {
            System.err.println("Error approving enrollment: " + e.getMessage());
        }
        return false;
    }

    public boolean declineEnrollment(String studentId, String courseId) {
        String sql = "DELETE FROM ENROLLMENT WHERE STUDENT_ID = ? AND COURSE_ID = ? AND STATUS = 'PENDING'";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, studentId);
            ps.setString(2, courseId);
            
            int result = ps.executeUpdate();
            if (result > 0) {
                System.out.println("Enrollment declined: " + studentId + " - " + courseId);
                return true;
            }

        } catch (SQLException e) {
            System.err.println("Error declining enrollment: " + e.getMessage());
        }
        return false;
    }

    public List<Enrolment> getEnrolmentsByStudent(String studentId) {
        List<Enrolment> list = new ArrayList<>();
        String sql = "SELECT * FROM ENROLLMENT WHERE STUDENT_ID = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, studentId);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                list.add(new Enrolment(
                    rs.getString("STUDENT_ID"),
                    rs.getString("COURSE_ID"),
                    rs.getString("STATUS")
                ));
            }

        } catch (SQLException e) {
            System.err.println("Error getting enrollments by student: " + e.getMessage());
        }
        return list;
    }

    public List<Enrolment> getEnrolmentsByCourse(String courseId) {
        List<Enrolment> list = new ArrayList<>();
        String sql = "SELECT * FROM ENROLLMENT WHERE COURSE_ID = ? AND STATUS = 'APPROVED'";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, courseId);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                list.add(new Enrolment(
                    rs.getString("STUDENT_ID"),
                    rs.getString("COURSE_ID"),
                    rs.getString("STATUS")
                ));
            }

        } catch (SQLException e) {
            System.err.println("Error getting enrollments by course: " + e.getMessage());
        }
        return list;
    }

    public List<Enrolment> getPendingEnrollments() {
        List<Enrolment> list = new ArrayList<>();
        String sql = "SELECT * FROM ENROLLMENT WHERE STATUS = 'PENDING'";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                list.add(new Enrolment(
                    rs.getString("STUDENT_ID"),
                    rs.getString("COURSE_ID"),
                    rs.getString("STATUS")
                ));
            }
            System.out.println("Found " + list.size() + " pending enrollments");

        } catch (SQLException e) {
            System.err.println("Error getting pending enrollments: " + e.getMessage());
        }
        return list;
    }
    
    public boolean isEnrolled(String studentId, String courseId) {
        String sql = "SELECT * FROM ENROLLMENT WHERE STUDENT_ID = ? AND COURSE_ID = ? AND STATUS = 'APPROVED'";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, studentId);
            ps.setString(2, courseId);
            ResultSet rs = ps.executeQuery();

            return rs.next();

        } catch (SQLException e) {
            System.err.println("Error checking enrollment: " + e.getMessage());
        }
        return false;
    }

    public boolean isPendingEnrollment(String studentId, String courseId) {
        String sql = "SELECT * FROM ENROLLMENT WHERE STUDENT_ID = ? AND COURSE_ID = ? AND STATUS = 'PENDING'";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, studentId);
            ps.setString(2, courseId);
            ResultSet rs = ps.executeQuery();

            return rs.next();

        } catch (SQLException e) {
            System.err.println("Error checking pending enrollment: " + e.getMessage());
        }
        return false;
    }
    
    public boolean removeEnrolment(String studentId, String courseId) {
        String sql = "DELETE FROM ENROLLMENT WHERE STUDENT_ID = ? AND COURSE_ID = ?";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, studentId);
            ps.setString(2, courseId);
            
            int result = ps.executeUpdate();
            if (result > 0) {
                System.out.println("Enrollment removed: " + studentId + " - " + courseId);
                return true;
            }

        } catch (SQLException e) {
            System.err.println("Error removing enrollment: " + e.getMessage());
        }
        return false;
    }
}