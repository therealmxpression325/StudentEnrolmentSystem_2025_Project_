package za.ac.mycput.studentenrolmentsystem.Server;

import za.ac.mycput.studentenrolmentsystem.Shared.*;
import za.ac.mycput.studentenrolmentsystem.DAO.*;
import za.ac.mycput.studentenrolmentsystem.Domain.*;

import java.util.List;


/**
 *
 * @author Mojalefa
 */

public class RequestHandler {

    private static final UserDAO userDAO = new UserDAO();
    private static final CourseDAO courseDAO = new CourseDAO();
    private static final StudentDAO studentDAO = new StudentDAO();
    private static final EnrolmentDAO enrolmentDAO = new EnrolmentDAO();

    public static Response handle(Request req) {
        String action = req.getAction();
        Object data = req.getPayload();

        try {
            System.out.println("Handling action: " + action);
            
            switch (action) {
                case "LOGIN":
                    User user = (User) data;
                    boolean loggedIn = userDAO.login(user.getUsername(), user.getPassword());
                    if (loggedIn) {
                        User fullUser = userDAO.getUserByUsername(user.getUsername());
                        return new Response(true, "Login successful", fullUser);
                    } else {
                        return new Response(false, "Invalid credentials", null);
                    }

                case "ADD_COURSE":
                    boolean courseAdded = courseDAO.addCourse((Course) data);
                    return new Response(courseAdded, courseAdded ? "Course added successfully" : "Failed to add course", null);

                case "GET_COURSES":
                    List<Course> courses = courseDAO.getAllCourses();
                    return new Response(true, "Courses retrieved", courses);

                case "DELETE_COURSE":
                    boolean courseDeleted = courseDAO.deleteCourse((String) data);
                    return new Response(courseDeleted, courseDeleted ? "Course deleted successfully" : "Failed to delete course", null);

                case "UPDATE_COURSE":
                    boolean courseUpdated = courseDAO.updateCourse((Course) data);
                    return new Response(courseUpdated, courseUpdated ? "Course updated successfully" : "Failed to update course", null);

                case "ADD_STUDENT":
                    Student student = (Student) data;
                    // Check if student already exists
                    if (studentDAO.getStudentById(student.getStudent_id()) != null) {
                        return new Response(false, "Student ID already exists", null);
                    }
                    boolean studentAdded = studentDAO.addStudent(student);
                    return new Response(studentAdded, studentAdded ? "Student registration submitted for approval" : "Failed to register student", null);

                case "GET_STUDENTS":
                    List<Student> students = studentDAO.getAllStudents();
                    return new Response(true, "Students retrieved", students);

                case "DELETE_STUDENT":
                    String studentId = (String) data;
                    // First remove all enrollments for this student
                    List<Enrolment> studentEnrollments = enrolmentDAO.getEnrolmentsByStudent(studentId);
                    for (Enrolment enrolment : studentEnrollments) {
                        enrolmentDAO.removeEnrolment(studentId, enrolment.getCourse_id());
                    }
                    // Then delete the student
                    boolean studentDeleted = studentDAO.deleteStudent(studentId);
                    return new Response(studentDeleted, studentDeleted ? "Student deleted successfully" : "Failed to delete student", null);

                case "UPDATE_STUDENT":
                    boolean studentUpdated = studentDAO.updateStudent((Student) data);
                    return new Response(studentUpdated, studentUpdated ? "Student updated successfully" : "Failed to update student", null);

                case "GET_PENDING_ENROLLMENTS":
                    List<Enrolment> pendingEnrollments = enrolmentDAO.getPendingEnrollments();
                    return new Response(true, "Pending enrollments retrieved", pendingEnrollments);

                case "APPROVE_ENROLLMENT":
                    Enrolment approval = (Enrolment) data;
                    boolean approved = enrolmentDAO.approveEnrollment(approval.getStudent_id(), approval.getCourse_id());
                    return new Response(approved, approved ? "Enrollment approved successfully" : "Failed to approve enrollment", null);

                case "DECLINE_ENROLLMENT":
                    Enrolment decline = (Enrolment) data;
                    boolean declined = enrolmentDAO.declineEnrollment(decline.getStudent_id(), decline.getCourse_id());
                    return new Response(declined, declined ? "Enrollment declined successfully" : "Failed to decline enrollment", null);

                case "ENROLL_STUDENT":
                    Enrolment enrollment = (Enrolment) data;
                    
                    // Check if student exists in STUDENT table
                    Student existingStudent = studentDAO.getStudentById(enrollment.getStudent_id());
                    if (existingStudent == null) {
                        return new Response(false, "Student not registered. Please complete student registration first.", null);
                    }
                    
                    // Check if course exists
                    Course existingCourse = courseDAO.getCourseByID(enrollment.getCourse_id());
                    if (existingCourse == null) {
                        return new Response(false, "Course not found.", null);
                    }
                    
                    // Check if already enrolled (approved)
                    boolean alreadyEnrolled = enrolmentDAO.isEnrolled(enrollment.getStudent_id(), enrollment.getCourse_id());
                    if (alreadyEnrolled) {
                        return new Response(false, "Already enrolled in this course.", null);
                    }
                    
                    // Check if already pending
                    boolean alreadyPending = enrolmentDAO.isPendingEnrollment(enrollment.getStudent_id(), enrollment.getCourse_id());
                    if (alreadyPending) {
                        return new Response(false, "Enrollment request already pending approval.", null);
                    }
                    
                    // Add pending enrollment
                    boolean enrolled = enrolmentDAO.addPendingEnrolment(enrollment);
                    return new Response(enrolled, enrolled ? "Enrollment request submitted" : "Failed to submit request", null);

                case "GET_ENROLLMENTS_BY_STUDENT":
                    String studId = (String) data;
                    List<Enrolment> studentEnrollmentsList = enrolmentDAO.getEnrolmentsByStudent(studId);
                    return new Response(true, "Enrollments retrieved", studentEnrollmentsList);

                case "GET_ENROLLMENTS_BY_COURSE":
                    String courseId = (String) data;
                    List<Enrolment> courseEnrollments = enrolmentDAO.getEnrolmentsByCourse(courseId);
                    return new Response(true, "Enrollments retrieved", courseEnrollments);

                case "REMOVE_ENROLLMENT":
                    Enrolment removal = (Enrolment) data;
                    boolean removed = enrolmentDAO.removeEnrolment(removal.getStudent_id(), removal.getCourse_id());
                    return new Response(removed, removed ? "Enrollment removed successfully" : "Failed to remove enrollment", null);

                case "CHECK_ENROLLMENT":
                    Enrolment check = (Enrolment) data;
                    boolean isEnrolled = enrolmentDAO.isEnrolled(check.getStudent_id(), check.getCourse_id());
                    return new Response(true, "Enrollment status checked", isEnrolled);

                case "GET_COURSE_BY_ID":
                    Course course = courseDAO.getCourseByID((String) data);
                    return new Response(course != null, course != null ? "Course found" : "Course not found", course);

                case "GET_STUDENT_BY_ID":
                    Student stud = studentDAO.getStudentById((String) data);
                    return new Response(stud != null, stud != null ? "Student found" : "Student not found", stud);

                case "ADD_USER":
                    boolean userAdded = userDAO.addUser((User) data);
                    return new Response(userAdded, userAdded ? "User added successfully" : "Failed to add user", null);

                case "DELETE_USER":
                    boolean userDeleted = userDAO.deleteUser((String) data);
                    return new Response(userDeleted, userDeleted ? "User deleted successfully" : "Failed to delete user", null);

                case "GET_USERS":
                    List<User> users = userDAO.getAllUsers();
                    return new Response(true, "Users retrieved", users);

                default:
                    System.err.println("Unknown action: " + action);
                    return new Response(false, "Unknown action: " + action, null);
            }
        } catch (Exception e) {
            System.err.println("Server error handling action " + action + ": " + e.getMessage());
            e.printStackTrace();
            return new Response(false, "Server error: " + e.getMessage(), null);
        }
    }
}