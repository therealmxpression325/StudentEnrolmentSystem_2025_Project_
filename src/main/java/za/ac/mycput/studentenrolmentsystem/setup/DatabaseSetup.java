// Update your DatabaseSetup.java to ensure proper table creation
package za.ac.mycput.studentenrolmentsystem.setup;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;

/**
 *
 * @author Paul
 */

public class DatabaseSetup {
    public static void main(String[] args) {
        String url = "jdbc:derby:StudEnrolmentDB;create=true";
        String user = "paul";
        String password = "paul123";
        
        try (Connection conn = DriverManager.getConnection(url, user, password);
             Statement stmt = conn.createStatement()) {
            
            System.out.println("Connected to database successfully!");
            
            // Drop tables if they exist
            try { stmt.execute("DROP TABLE ENROLLMENT"); } catch (Exception e) {
                System.out.println("ENROLLMENT table didn't exist or couldn't be dropped: " + e.getMessage());
            }
            try { stmt.execute("DROP TABLE COURSE"); } catch (Exception e) {
                System.out.println("COURSE table didn't exist or couldn't be dropped: " + e.getMessage());
            }
            try { stmt.execute("DROP TABLE STUDENT"); } catch (Exception e) {
                System.out.println("STUDENT table didn't exist or couldn't be dropped: " + e.getMessage());
            }
            try { stmt.execute("DROP TABLE APP_USER"); } catch (Exception e) {
                System.out.println("APP_USER table didn't exist or couldn't be dropped: " + e.getMessage());
            }
            
            // Create APP_USER table
            String createUserTable = 
                "CREATE TABLE APP_USER (" +
                "    USERNAME VARCHAR(50) PRIMARY KEY," +
                "    PASSWORD VARCHAR(50) NOT NULL," +
                "    ROLES VARCHAR(20) NOT NULL" +
                ")";
            
            
            // Create STUDENT table
            String createStudentTable = 
                "CREATE TABLE STUDENT (" +
                "    STUDENT_ID VARCHAR(20) PRIMARY KEY," +
                "    NAME VARCHAR(50) NOT NULL," +
                "    SURNAME VARCHAR(50) NOT NULL," +
                "    EMAIL VARCHAR(100)" +
                ")";
            
            // Enhanced COURSE table with more details
            String createCourseTable = 
                "CREATE TABLE COURSE (" +
                "    COURSE_ID VARCHAR(20) PRIMARY KEY," +
                "    COURSE_NAME VARCHAR(100) NOT NULL," +
                "    INSTRUCTOR VARCHAR(100)," +
                "    CATEGORY VARCHAR(50)," +
                "    DESCRIPTION VARCHAR(500)," +
                "    DURATION INT," + // in weeks
                "    IS_ACTIVE BOOLEAN DEFAULT TRUE" +
                ")";
            
            // Enhanced ENROLLMENT table with progress tracking
            String createEnrollmentTable = 
                "CREATE TABLE ENROLLMENT (" +
                "    STUDENT_ID VARCHAR(20)," +
                "    COURSE_ID VARCHAR(20)," +
                "    STATUS VARCHAR(20) DEFAULT 'PENDING'," +
                "    ENROLLMENT_DATE DATE DEFAULT CURRENT_DATE," +
                "    PROGRESS INT DEFAULT 0," + // percentage progress
                "    PRIMARY KEY (STUDENT_ID, COURSE_ID)," +
                "    FOREIGN KEY (STUDENT_ID) REFERENCES STUDENT(STUDENT_ID) ON DELETE CASCADE," +
                "    FOREIGN KEY (COURSE_ID) REFERENCES COURSE(COURSE_ID) ON DELETE CASCADE" +
                ")";
            
            // Create tables
            stmt.execute(createUserTable);
            System.out.println("Created APP_USER table");
            
            stmt.execute(createStudentTable);
            System.out.println("Created STUDENT table");
            
            stmt.execute(createCourseTable);
            System.out.println("Created COURSE table");
            
            stmt.execute(createEnrollmentTable);
            System.out.println("Created ENROLLMENT table");
            
            // Insert default users
            String insertAdmin = "INSERT INTO APP_USER VALUES ('admin', 'admin123', 'admin')";
            String insertStudent = "INSERT INTO APP_USER VALUES ('student1', 'student123', 'student')";
            String insertStudent2 = "INSERT INTO APP_USER VALUES ('S123', 'password123', 'student')";
            
            // Insert sample students
            String insertStudentUser1 = "INSERT INTO STUDENT VALUES ('student1', 'John', 'Doe', 'john.doe@email.com')";
            String insertStudentUser2 = "INSERT INTO STUDENT VALUES ('S123', 'Jane', 'Smith', 'jane.smith@email.com')";
            
            // Insert enhanced sample courses with more details
            String insertCourse1 = "INSERT INTO COURSE (COURSE_ID, COURSE_NAME, INSTRUCTOR, CATEGORY, DESCRIPTION, DURATION) VALUES " +
                "('ADF3S', 'Application Development Fundamentals', 'Dr. Sarah Johnson', 'Technology', 'Learn fundamental programming concepts and application development basics.', 12)";
            
            String insertCourse2 = "INSERT INTO COURSE (COURSE_ID, COURSE_NAME, INSTRUCTOR, CATEGORY, DESCRIPTION, DURATION) VALUES " +
                "('ADP152S', 'Application Development Practical 2', 'Prof. Michael Chen', 'Technology', 'Advanced application development with practical projects and real-world scenarios.', 16)";
            
            String insertCourse3 = "INSERT INTO COURSE (COURSE_ID, COURSE_NAME, INSTRUCTOR, CATEGORY, DESCRIPTION, DURATION) VALUES " +
                "('INM2', 'Database Management Systems', 'Ms. Emily Davis', 'Data Science', 'Comprehensive database design, implementation and management course.', 14)";
            
            String insertCourse4 = "INSERT INTO COURSE (COURSE_ID, COURSE_NAME, INSTRUCTOR, CATEGORY, DESCRIPTION, DURATION) VALUES " +
                "('MAT101', 'Mathematics 1', 'Dr. Robert Williams', 'Mathematics', 'Fundamental mathematical concepts and problem-solving techniques.', 10)";
            
            // Additional sample courses
            String insertCourse5 = "INSERT INTO COURSE (COURSE_ID, COURSE_NAME, INSTRUCTOR, CATEGORY, DESCRIPTION, DURATION) VALUES " +
                "('BUS201', 'Business Management', 'Prof. David Brown', 'Business', 'Essential business management principles and strategies.', 8)";
            
            String insertCourse6 = "INSERT INTO COURSE (COURSE_ID, COURSE_NAME, INSTRUCTOR, CATEGORY, DESCRIPTION, DURATION) VALUES " +
                "('WEB101', 'Web Development Basics', 'Ms. Lisa Wang', 'Technology', 'Introduction to HTML, CSS, and JavaScript for web development.', 10)";
            
            // Execute inserts
            stmt.execute(insertAdmin);
            stmt.execute(insertStudent);
            stmt.execute(insertStudent2);
            stmt.execute(insertStudentUser1);
            stmt.execute(insertStudentUser2);
            
            stmt.execute(insertCourse1);
            stmt.execute(insertCourse2);
            stmt.execute(insertCourse3);
            stmt.execute(insertCourse4);
            stmt.execute(insertCourse5);
            stmt.execute(insertCourse6);
            
            // Insert some sample enrollments with progress
            String insertEnrollment1 = "INSERT INTO ENROLLMENT (STUDENT_ID, COURSE_ID, STATUS, PROGRESS) VALUES " +
                "('student1', 'ADF3S', 'APPROVED', 65)";
            
            String insertEnrollment2 = "INSERT INTO ENROLLMENT (STUDENT_ID, COURSE_ID, STATUS, PROGRESS) VALUES " +
                "('student1', 'INM2', 'APPROVED', 30)";
            
            String insertEnrollment3 = "INSERT INTO ENROLLMENT (STUDENT_ID, COURSE_ID, STATUS) VALUES " +
                "('S123', 'MAT101', 'PENDING')";
            
            stmt.execute(insertEnrollment1);
            stmt.execute(insertEnrollment2);
            stmt.execute(insertEnrollment3);
            
            System.out.println("Database setup completed successfully!");
            System.out.println("Default users: admin/admin123, student1/student123, S123/password123");
            System.out.println("Sample courses added: 6 courses with detailed information");
            System.out.println("Sample enrollments created with progress tracking");
            
        } catch (Exception e) {
            System.err.println("Database setup failed: " + e.getMessage());
            e.printStackTrace();
        }
    }
}