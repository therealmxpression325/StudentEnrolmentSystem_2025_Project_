package za.ac.mycput.studentenrolmentsystem.client.GUI;

import za.ac.mycput.studentenrolmentsystem.Domain.*;
import za.ac.mycput.studentenrolmentsystem.Shared.*;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.*;
import java.net.Socket;
import java.util.List;

/**
 *
 * @author Likho
 */


public class Student extends JFrame {

    private User loggedIn;

    // Colors
    private final Color PRIMARY_COLOR = new Color(41, 128, 185);
    private final Color SECONDARY_COLOR = new Color(52, 152, 219);
    private final Color SUCCESS_COLOR = new Color(46, 204, 113);
    private final Color WARNING_COLOR = new Color(230, 126, 34);
    private final Color DANGER_COLOR = new Color(231, 76, 60);
    private final Color CONTENT_BG = new Color(248, 249, 250);

    // Table models and components
    private DefaultTableModel coursesTableModel;
    private DefaultTableModel enrollmentsTableModel;
    private DefaultTableModel pendingTableModel;
    private JTable coursesTable;
    private JTable enrollmentsTable;
    private JTable pendingTable;
    private JPanel statsPanel;
    private JLabel registrationStatusLabel;

    public Student(User user) {
        this.loggedIn = user;
        initializeUI();
        checkStudentRegistration(); // Check if student is registered on startup
    }

    private void initializeUI() {
        setTitle("Student Dashboard - " + loggedIn.getUsername());
        setSize(1200, 800);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        createLayout();
    }

    private void createLayout() {
        // Main container
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(CONTENT_BG);

        // Header
        JPanel header = createHeader();
        mainPanel.add(header, BorderLayout.NORTH);

        // Content area with tabs
        JTabbedPane tabbedPane = new JTabbedPane(JTabbedPane.TOP);
        tabbedPane.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        tabbedPane.setBackground(Color.WHITE);

        tabbedPane.addTab("🎓 My Dashboard", createStudentDashboard());
        tabbedPane.addTab("📚 Available Courses", createCoursesTab());
        tabbedPane.addTab("📝 My Enrollments", createEnrollmentsTab());
        tabbedPane.addTab("⏳ Pending Requests", createPendingTab());
        tabbedPane.addTab("👤 Student Registration", createRegistrationTab());

        mainPanel.add(tabbedPane, BorderLayout.CENTER);
        add(mainPanel);
    }

    private JPanel createHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(Color.WHITE);
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(222, 226, 230)),
                BorderFactory.createEmptyBorder(15, 25, 15, 25)
        ));

        JLabel title = new JLabel("Student Portal");
        title.setFont(new Font("Segoe UI", Font.BOLD, 20));
        title.setForeground(new Color(52, 73, 94));

        // Registration status indicator
        registrationStatusLabel = new JLabel("Checking registration...");
        registrationStatusLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        registrationStatusLabel.setForeground(WARNING_COLOR);

        JPanel userPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        userPanel.setOpaque(false);

        JLabel welcomeLabel = new JLabel("Welcome, " + loggedIn.getUsername());
        welcomeLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        welcomeLabel.setForeground(new Color(108, 117, 125));

        JButton logoutBtn = new JButton("Logout");
        logoutBtn.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        logoutBtn.setBackground(DANGER_COLOR);
        logoutBtn.setForeground(Color.WHITE);
        logoutBtn.setBorder(BorderFactory.createEmptyBorder(8, 15, 8, 15));
        logoutBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        logoutBtn.addActionListener(e -> {
            dispose();
            new LoginGUI().setVisible(true);
        });

        userPanel.add(registrationStatusLabel);
        userPanel.add(Box.createHorizontalStrut(20));
        userPanel.add(welcomeLabel);
        userPanel.add(logoutBtn);

        header.add(title, BorderLayout.WEST);
        header.add(userPanel, BorderLayout.EAST);

        return header;
    }

    // Updated Student Registration Tab
    private JPanel createRegistrationTab() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(CONTENT_BG);
        panel.setBorder(new EmptyBorder(25, 25, 25, 25));

        // Registration form panel
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(Color.WHITE);
        formPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(222, 226, 230)),
                BorderFactory.createEmptyBorder(30, 30, 30, 30)
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.anchor = GridBagConstraints.WEST;
        gbc.insets = new Insets(5, 5, 15, 15);

        JLabel titleLabel = new JLabel("Student Registration");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
        titleLabel.setForeground(new Color(52, 73, 94));
        gbc.gridwidth = 2;
        gbc.insets = new Insets(0, 0, 20, 0);
        formPanel.add(titleLabel, gbc);

        gbc.gridwidth = 1;
        gbc.insets = new Insets(5, 5, 5, 15);

        // Student ID (now editable)
        gbc.gridy++;
        formPanel.add(new JLabel("Student ID:"), gbc);
        JTextField studentIdField = new JTextField();
        studentIdField.setPreferredSize(new Dimension(250, 30));
        // Set default suggestion but allow editing
        studentIdField.setText(""); // Empty by default
        studentIdField.setToolTipText("Enter your student ID (e.g., ST001, 2024001, etc.)");
        gbc.gridx = 1;
        formPanel.add(studentIdField, gbc);

        // Name
        gbc.gridy++;
        gbc.gridx = 0;
        formPanel.add(new JLabel("First Name:"), gbc);
        JTextField nameField = new JTextField();
        nameField.setPreferredSize(new Dimension(250, 30));
        gbc.gridx = 1;
        formPanel.add(nameField, gbc);

        // Surname
        gbc.gridy++;
        gbc.gridx = 0;
        formPanel.add(new JLabel("Last Name:"), gbc);
        JTextField surnameField = new JTextField();
        surnameField.setPreferredSize(new Dimension(250, 30));
        gbc.gridx = 1;
        formPanel.add(surnameField, gbc);

        // Email
        gbc.gridy++;
        gbc.gridx = 0;
        formPanel.add(new JLabel("Email:"), gbc);
        JTextField emailField = new JTextField();
        emailField.setPreferredSize(new Dimension(250, 30));
        gbc.gridx = 1;
        formPanel.add(emailField, gbc);

        // Register Button
        gbc.gridy++;
        gbc.gridx = 0;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        gbc.insets = new Insets(20, 0, 0, 0);

        JButton registerBtn = createModernButton("Register as Student", SUCCESS_COLOR);
        registerBtn.setPreferredSize(new Dimension(200, 40));
        registerBtn.addActionListener(e -> registerStudent(
                studentIdField.getText().trim(),
                nameField.getText().trim(),
                surnameField.getText().trim(),
                emailField.getText().trim()
        ));

        formPanel.add(registerBtn, gbc);

        // Status message
        gbc.gridy++;
        JLabel statusLabel = new JLabel("Complete your student profile to enroll in courses");
        statusLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        statusLabel.setForeground(new Color(108, 117, 125));
        statusLabel.setHorizontalAlignment(SwingConstants.CENTER);
        formPanel.add(statusLabel, gbc);

        // Add ID suggestion helper
        setupStudentIdField(studentIdField, nameField, surnameField);

        panel.add(formPanel, BorderLayout.NORTH);
        return panel;
    }

    // method to suggest student IDs
    private void setupStudentIdField(JTextField studentIdField, JTextField nameField, JTextField surnameField) {
       
        DocumentListener suggestIdListener = new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                suggestStudentId();
            }
            @Override
            public void removeUpdate(DocumentEvent e) {
                suggestStudentId();
            }
            @Override
            public void changedUpdate(DocumentEvent e) {
                suggestStudentId();
            }
            
            private void suggestStudentId() {
                String firstName = nameField.getText().trim();
                String lastName = surnameField.getText().trim();
                
                if (!firstName.isEmpty() && !lastName.isEmpty() && studentIdField.getText().isEmpty()) {
                    String suggestion = firstName.substring(0, 1).toUpperCase() + 
                                      lastName.substring(0, Math.min(3, lastName.length())).toUpperCase() +
                                      "001";
                    studentIdField.setText(suggestion);
                }
            }
        };
        
        nameField.getDocument().addDocumentListener(suggestIdListener);
        surnameField.getDocument().addDocumentListener(suggestIdListener);
    }

    private JPanel createStudentDashboard() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(CONTENT_BG);
        panel.setBorder(new EmptyBorder(25, 25, 25, 25));

        // Welcome section
        JPanel welcomePanel = new JPanel(new BorderLayout());
        welcomePanel.setBackground(Color.WHITE);
        welcomePanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(222, 226, 230)),
                BorderFactory.createEmptyBorder(25, 25, 25, 25)
        ));

        JLabel welcomeTitle = new JLabel("Welcome to Your Student Dashboard");
        welcomeTitle.setFont(new Font("Segoe UI", Font.BOLD, 24));
        welcomeTitle.setForeground(new Color(52, 73, 94));

        JLabel welcomeText = new JLabel("<html><div style='width: 600px;'>"
                + "Manage your course enrollments, track your academic progress, and explore available courses "
                + "all in one place. Use the tabs above to navigate through different sections of your portal."
                + "<br><br><b>Note:</b> You must complete student registration before enrolling in courses."
                + "</div></html>");
        welcomeText.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        welcomeText.setForeground(new Color(108, 117, 125));
        welcomeText.setBorder(new EmptyBorder(10, 0, 0, 0));

        welcomePanel.add(welcomeTitle, BorderLayout.NORTH);
        welcomePanel.add(welcomeText, BorderLayout.CENTER);

        // Quick stats panel with refresh button
        JPanel statsHeaderPanel = new JPanel(new BorderLayout());
        statsHeaderPanel.setBackground(CONTENT_BG);
        statsHeaderPanel.setBorder(new EmptyBorder(20, 0, 0, 0));

        JLabel statsTitle = new JLabel("Quick Overview");
        statsTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));

        JButton refreshStatsBtn = createModernButton("Refresh Stats", SECONDARY_COLOR);
        refreshStatsBtn.setPreferredSize(new Dimension(120, 35));
        refreshStatsBtn.addActionListener(e -> refreshDashboardStats());

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonPanel.setBackground(CONTENT_BG);
        buttonPanel.add(refreshStatsBtn);

        statsHeaderPanel.add(statsTitle, BorderLayout.WEST);
        statsHeaderPanel.add(buttonPanel, BorderLayout.EAST);

        // Stats cards - initialize with loading state
        statsPanel = new JPanel(new GridLayout(1, 3, 15, 15));
        statsPanel.setBackground(CONTENT_BG);
        statsPanel.add(createQuickStat("Enrolled Courses", "Loading...", PRIMARY_COLOR));
        statsPanel.add(createQuickStat("Pending Requests", "Loading...", WARNING_COLOR));
        statsPanel.add(createQuickStat("Available Courses", "Loading...", SUCCESS_COLOR));

        panel.add(welcomePanel, BorderLayout.NORTH);
        panel.add(statsHeaderPanel, BorderLayout.CENTER);
        panel.add(statsPanel, BorderLayout.SOUTH);

        // Load initial stats
        refreshDashboardStats();

        return panel;
    }

    // FIXED: Added missing createQuickStat method
    private JPanel createQuickStat(String title, String value, Color color) {
        JPanel card = new JPanel();
        card.setLayout(new BorderLayout());
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(222, 226, 230)),
                BorderFactory.createEmptyBorder(20, 20, 20, 20)
        ));

        JLabel valueLabel = new JLabel(value);
        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 28));
        valueLabel.setForeground(color);
        valueLabel.setHorizontalAlignment(SwingConstants.CENTER);

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        titleLabel.setForeground(new Color(108, 117, 125));
        titleLabel.setHorizontalAlignment(SwingConstants.CENTER);

        card.add(valueLabel, BorderLayout.CENTER);
        card.add(titleLabel, BorderLayout.SOUTH);

        return card;
    }

    // FIXED: Added missing refreshDashboardStats method
    private void refreshDashboardStats() {
        new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() throws Exception {
                try (Socket socket = new Socket("localhost", 12345)) {
                    ObjectOutputStream out = new ObjectOutputStream(socket.getOutputStream());
                    ObjectInputStream in = new ObjectInputStream(socket.getInputStream());

                    // Get enrolled courses count
                    out.writeObject(new Request("GET_ENROLLMENTS_BY_STUDENT", loggedIn.getUsername()));
                    Response enrollmentsRes = (Response) in.readObject();
                    int enrolledCount = (int) (enrollmentsRes.isSuccess()
                            ? ((List<?>) enrollmentsRes.getData()).stream()
                                    .filter(e -> ((Enrolment) e).getStatus().equals("APPROVED"))
                                    .count() : 0);

                    // Get pending enrollments count
                    out.writeObject(new Request("GET_PENDING_ENROLLMENTS", null));
                    Response pendingRes = (Response) in.readObject();
                    int pendingCount = (int) (pendingRes.isSuccess()
                            ? ((List<?>) pendingRes.getData()).stream()
                                    .filter(e -> ((Enrolment) e).getStudent_id().equals(loggedIn.getUsername()))
                                    .count() : 0);

                    // Get available courses count
                    out.writeObject(new Request("GET_COURSES", null));
                    Response coursesRes = (Response) in.readObject();
                    int availableCount = coursesRes.isSuccess() ? ((List<?>) coursesRes.getData()).size() : 0;

                    // Update UI
                    SwingUtilities.invokeLater(() -> {
                        statsPanel.removeAll();

                        statsPanel.add(createQuickStat("Enrolled Courses", String.valueOf(enrolledCount), PRIMARY_COLOR));
                        statsPanel.add(createQuickStat("Pending Requests", String.valueOf(pendingCount), WARNING_COLOR));
                        statsPanel.add(createQuickStat("Available Courses", String.valueOf(availableCount), SUCCESS_COLOR));

                        statsPanel.revalidate();
                        statsPanel.repaint();
                    });

                } catch (Exception e) {
                    e.printStackTrace();
                }
                return null;
            }
        }.execute();
    }

    private JPanel createCoursesTab() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(CONTENT_BG);
        panel.setBorder(new EmptyBorder(25, 25, 25, 25));

        JLabel title = new JLabel("Available Courses");
        title.setFont(new Font("Segoe UI", Font.BOLD, 20));
        title.setBorder(new EmptyBorder(0, 0, 15, 0));

        // Buttons panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        buttonPanel.setBackground(CONTENT_BG);

        JButton enrollBtn = createModernButton("Enroll in Selected Course", SUCCESS_COLOR);
        JButton refreshBtn = createModernButton("Refresh", SECONDARY_COLOR);

        buttonPanel.add(enrollBtn);
        buttonPanel.add(refreshBtn);

        // Table
        String[] columns = {"Course ID", "Course Name", "Instructor", "Duration (weeks)"};
        coursesTableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        coursesTable = new JTable(coursesTableModel);
        coursesTable.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        coursesTable.setRowHeight(30);
        coursesTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane scrollPane = new JScrollPane(coursesTable);

        panel.add(title, BorderLayout.NORTH);
        panel.add(buttonPanel, BorderLayout.CENTER);
        panel.add(scrollPane, BorderLayout.SOUTH);

        // Button actions
        enrollBtn.addActionListener(e -> enrollInCourse());
        refreshBtn.addActionListener(e -> refreshCourses());

        // Load initial data
        refreshCourses();

        return panel;
    }

    // FIXED: Added missing refreshCourses method
    private void refreshCourses() {
        new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() throws Exception {
                try (Socket socket = new Socket("localhost", 12345)) {
                    ObjectOutputStream out = new ObjectOutputStream(socket.getOutputStream());
                    ObjectInputStream in = new ObjectInputStream(socket.getInputStream());

                    out.writeObject(new Request("GET_COURSES", null));
                    Response res = (Response) in.readObject();

                    SwingUtilities.invokeLater(() -> {
                        coursesTableModel.setRowCount(0);
                        if (res.isSuccess()) {
                            List<Course> courses = (List<Course>) res.getData();
                            for (Course course : courses) {
                                coursesTableModel.addRow(new Object[]{
                                    course.getCourse_id(),
                                    course.getCourse_name(),
                                    "Instructor", // You might want to add instructor field to Course class
                                    "12" // Default duration
                                });
                            }
                        }
                    });
                } catch (Exception e) {
                    e.printStackTrace();
                }
                return null;
            }
        }.execute();
    }

    private JPanel createEnrollmentsTab() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(CONTENT_BG);
        panel.setBorder(new EmptyBorder(25, 25, 25, 25));

        JLabel title = new JLabel("My Enrollments");
        title.setFont(new Font("Segoe UI", Font.BOLD, 20));
        title.setBorder(new EmptyBorder(0, 0, 15, 0));

        // Buttons panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        buttonPanel.setBackground(CONTENT_BG);

        JButton refreshBtn = createModernButton("Refresh", SECONDARY_COLOR);

        buttonPanel.add(refreshBtn);

        // Table
        String[] columns = {"Course ID", "Course Name", "Status", "Progress"};
        enrollmentsTableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        enrollmentsTable = new JTable(enrollmentsTableModel);
        enrollmentsTable.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        enrollmentsTable.setRowHeight(30);
        enrollmentsTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane scrollPane = new JScrollPane(enrollmentsTable);

        panel.add(title, BorderLayout.NORTH);
        panel.add(buttonPanel, BorderLayout.CENTER);
        panel.add(scrollPane, BorderLayout.SOUTH);

        // Button actions
        refreshBtn.addActionListener(e -> refreshEnrollments());

        // Load initial data
        refreshEnrollments();

        return panel;
    }

    private void refreshEnrollments() {
        new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() throws Exception {
                try (Socket socket = new Socket("localhost", 12345)) {
                    ObjectOutputStream out = new ObjectOutputStream(socket.getOutputStream());
                    ObjectInputStream in = new ObjectInputStream(socket.getInputStream());

                    out.writeObject(new Request("GET_ENROLLMENTS_BY_STUDENT", loggedIn.getUsername()));
                    Response res = (Response) in.readObject();

                    SwingUtilities.invokeLater(() -> {
                        enrollmentsTableModel.setRowCount(0);
                        if (res.isSuccess()) {
                            List<Enrolment> enrollments = (List<Enrolment>) res.getData();
                            for (Enrolment enrollment : enrollments) {
                                // Get course details for each enrollment
                                String courseName = getCourseName(enrollment.getCourse_id());
                                enrollmentsTableModel.addRow(new Object[]{
                                    enrollment.getCourse_id(),
                                    courseName,
                                    enrollment.getStatus(),
                                    "0%" // Default progress
                                });
                            }
                        }
                    });
                } catch (Exception e) {
                    e.printStackTrace();
                }
                return null;
            }
        }.execute();
    }

    private JPanel createPendingTab() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(CONTENT_BG);
        panel.setBorder(new EmptyBorder(25, 25, 25, 25));

        JLabel title = new JLabel("Pending Enrollment Requests");
        title.setFont(new Font("Segoe UI", Font.BOLD, 20));
        title.setBorder(new EmptyBorder(0, 0, 15, 0));

        // Buttons panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        buttonPanel.setBackground(CONTENT_BG);

        JButton refreshBtn = createModernButton("Refresh", SECONDARY_COLOR);

        buttonPanel.add(refreshBtn);

        // Table
        String[] columns = {"Course ID", "Course Name", "Request Date", "Status"};
        pendingTableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        pendingTable = new JTable(pendingTableModel);
        pendingTable.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        pendingTable.setRowHeight(30);
        pendingTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane scrollPane = new JScrollPane(pendingTable);

        panel.add(title, BorderLayout.NORTH);
        panel.add(buttonPanel, BorderLayout.CENTER);
        panel.add(scrollPane, BorderLayout.SOUTH);

        // Button actions
        refreshBtn.addActionListener(e -> refreshPendingRequests());

        // Load initial data
        refreshPendingRequests();

        return panel;
    }

    private void refreshPendingRequests() {
        new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() throws Exception {
                try (Socket socket = new Socket("localhost", 12345)) {
                    ObjectOutputStream out = new ObjectOutputStream(socket.getOutputStream());
                    ObjectInputStream in = new ObjectInputStream(socket.getInputStream());

                    out.writeObject(new Request("GET_ENROLLMENTS_BY_STUDENT", loggedIn.getUsername()));
                    Response res = (Response) in.readObject();

                    SwingUtilities.invokeLater(() -> {
                        pendingTableModel.setRowCount(0);
                        if (res.isSuccess()) {
                            List<Enrolment> enrollments = (List<Enrolment>) res.getData();
                            for (Enrolment enrollment : enrollments) {
                                if (enrollment.getStatus().equals("PENDING")) {
                                  String courseName = getCourseName(enrollment.getCourse_id());
                                    pendingTableModel.addRow(new Object[]{
                                        enrollment.getCourse_id(),
                                        courseName,
                                        "Today", // Placeholder
                                        enrollment.getStatus()
                                    });
                                }
                            }
                        }
                    });
                } catch (Exception e) {
                    e.printStackTrace();
                }
                return null;
            }
        }.execute();
    }

    // Check student registration status
    private void checkStudentRegistration() {
        new SwingWorker<Boolean, Void>() {
            @Override
            protected Boolean doInBackground() throws Exception {
                return checkRegistrationBeforeEnrollment();
            }
            
            @Override
            protected void done() {
                try {
                    boolean isRegistered = get();
                    SwingUtilities.invokeLater(() -> {
                        if (isRegistered) {
                            registrationStatusLabel.setText("✓ Registered");
                            registrationStatusLabel.setForeground(SUCCESS_COLOR);
                        } else {
                            registrationStatusLabel.setText("✗ Not Registered");
                            registrationStatusLabel.setForeground(DANGER_COLOR);
                        }
                    });
                } catch (Exception e) {
                    SwingUtilities.invokeLater(() -> {
                        registrationStatusLabel.setText("? Status Unknown");
                        registrationStatusLabel.setForeground(WARNING_COLOR);
                    });
                }
            }
        }.execute();
    }

    // UPDATED: Improved registration check method
    private boolean checkRegistrationBeforeEnrollment() {
        try (Socket socket = new Socket("localhost", 12345)) {
            ObjectOutputStream out = new ObjectOutputStream(socket.getOutputStream());
            ObjectInputStream in = new ObjectInputStream(socket.getInputStream());
            
            out.writeObject(new Request("GET_STUDENT_BY_ID", loggedIn.getUsername()));
            Response res = (Response) in.readObject();
            
            return res.isSuccess() && res.getData() != null;
        } catch (Exception e) {
            System.err.println("Error checking registration: " + e.getMessage());
            return false;
        }
    }

    // Updated registerStudent method with validation
    private void registerStudent(String studentId, String name, String surname, String email) {
        if (studentId.isEmpty() || name.isEmpty() || surname.isEmpty() || email.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill in all fields.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (!email.contains("@")) {
            JOptionPane.showMessageDialog(this, "Please enter a valid email address.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Validate student ID format (optional - you can customize this)
        if (studentId.length() < 3) {
            JOptionPane.showMessageDialog(this, "Student ID should be at least 3 characters long.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Use fully qualified class name to avoid conflict
        za.ac.mycput.studentenrolmentsystem.Domain.Student student = 
            new za.ac.mycput.studentenrolmentsystem.Domain.Student(studentId, name, surname, email);
        
        new SwingWorker<Boolean, Void>() {
            @Override
            protected Boolean doInBackground() throws Exception {
                try (Socket socket = new Socket("localhost", 12345)) {
                    ObjectOutputStream out = new ObjectOutputStream(socket.getOutputStream());
                    ObjectInputStream in = new ObjectInputStream(socket.getInputStream());

                    out.writeObject(new Request("ADD_STUDENT", student));
                    Response res = (Response) in.readObject();

                    SwingUtilities.invokeLater(() -> {
                        if (res.isSuccess()) {
                            JOptionPane.showMessageDialog(Student.this, 
                                "Student registration successful! You can now enroll in courses.", 
                                "Success", JOptionPane.INFORMATION_MESSAGE);
                            registrationStatusLabel.setText("✓ Registered");
                            registrationStatusLabel.setForeground(SUCCESS_COLOR);
                        } else {
                            JOptionPane.showMessageDialog(Student.this, 
                                "Registration failed: " + res.getMessage(), 
                                "Error", JOptionPane.ERROR_MESSAGE);
                        }
                    });
                    return res.isSuccess();
                } catch (Exception e) {
                    SwingUtilities.invokeLater(() -> {
                        JOptionPane.showMessageDialog(Student.this, 
                            "Connection error: " + e.getMessage(), 
                            "Error", JOptionPane.ERROR_MESSAGE);
                    });
                    return false;
                }
            }
        }.execute();
    }

    
    private void enrollInCourse() {
        // Check if student is registered 
        if (!checkRegistrationBeforeEnrollment()) {
            JOptionPane.showMessageDialog(this,
                    "You need to complete student registration before enrolling in courses.\n"
                    + "Please go to the 'Student Registration' tab to register.",
                    "Registration Required", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (coursesTable == null || coursesTable.getSelectedRow() == -1) {
            JOptionPane.showMessageDialog(this, "Please select a course to enroll in.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        int selectedRow = coursesTable.getSelectedRow();
        String courseId = (String) coursesTableModel.getValueAt(selectedRow, 0);
        String courseName = (String) coursesTableModel.getValueAt(selectedRow, 1);

        int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to enroll in " + courseName + " (" + courseId + ")?",
                "Confirm Enrollment", JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            Enrolment enrollment = new Enrolment(loggedIn.getUsername(), courseId);
            sendRequest(new Request("ENROLL_STUDENT", enrollment),
                    "Enrollment request submitted successfully!");
            refreshCourses();
            refreshDashboardStats();
        }
    }

    // check if student is registered (UI status)
    private boolean isStudentRegistered() {
        return registrationStatusLabel.getText().equals("✓ Registered");
    }

    
    private String getCourseName(String courseId) {
      
        return courseId + " Course"; // Placeholder
    }

    // Utility methods
    private JButton createModernButton(String text, Color color) {
        JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI", Font.BOLD, 12));
        button.setBackground(color);
        button.setForeground(Color.WHITE);
        button.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setFocusPainted(false);
        return button;
    }

    private void sendRequest(Request req, String successMsg) {
        new SwingWorker<Boolean, Void>() {
            @Override
            protected Boolean doInBackground() throws Exception {
                try (Socket socket = new Socket("localhost", 12345)) {
                    ObjectOutputStream out = new ObjectOutputStream(socket.getOutputStream());
                    ObjectInputStream in = new ObjectInputStream(socket.getInputStream());

                    out.writeObject(req);
                    out.flush();
                    Response res = (Response) in.readObject();

                    SwingUtilities.invokeLater(() -> {
                        if (res.isSuccess()) {
                            JOptionPane.showMessageDialog(Student.this, successMsg, "Success", JOptionPane.INFORMATION_MESSAGE);
                        } else {
                            JOptionPane.showMessageDialog(Student.this, res.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                        }
                    });
                    return res.isSuccess();
                } catch (Exception e) {
                    SwingUtilities.invokeLater(() -> {
                        JOptionPane.showMessageDialog(Student.this, "Connection error: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                    });
                    return false;
                }
            }
        }.execute();
    }
}