package za.ac.mycput.studentenrolmentsystem.client.GUI;

import za.ac.mycput.studentenrolmentsystem.Domain.*;
import za.ac.mycput.studentenrolmentsystem.Shared.*;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.*;
import java.net.Socket;
import java.util.List;

/**
 *
 * @author Likho
 */

public class Admin extends JFrame {
    private User loggedIn;
    private CardLayout cardLayout;
    private JPanel mainContentPanel;
    
    // Colors
    private final Color PRIMARY_COLOR = new Color(41, 128, 185);
    private final Color SECONDARY_COLOR = new Color(52, 152, 219);
    private final Color SUCCESS_COLOR = new Color(46, 204, 113);
    private final Color WARNING_COLOR = new Color(230, 126, 34);
    private final Color DANGER_COLOR = new Color(231, 76, 60);
    private final Color SIDEBAR_COLOR = new Color(52, 73, 94);
    private final Color CONTENT_BG = new Color(248, 249, 250);

    public Admin(User user) {
        this.loggedIn = user;
        initializeUI();
    }

    private void initializeUI() {
        setTitle("Admin Dashboard - Student Enrolment System");
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        createLayout();
    }

    private void createLayout() {
        // Main container with sidebar and content
        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        splitPane.setDividerLocation(250);
        splitPane.setDividerSize(1);
        splitPane.setEnabled(false);

        // Sidebar
        JPanel sidebar = createSidebar();
        splitPane.setLeftComponent(sidebar);

        // Main content area
        mainContentPanel = new JPanel();
        cardLayout = new CardLayout();
        mainContentPanel.setLayout(cardLayout);
        mainContentPanel.setBackground(CONTENT_BG);

        // Create different views
        mainContentPanel.add(createDashboardView(), "dashboard");
        mainContentPanel.add(createStudentManagementView(), "students");
        mainContentPanel.add(createCourseManagementView(), "courses");
        mainContentPanel.add(createEnrollmentManagementView(), "enrollments");
        mainContentPanel.add(createUserManagementView(), "users");

        splitPane.setRightComponent(mainContentPanel);
        add(splitPane);
    }

    private JPanel createSidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BorderLayout());
        sidebar.setBackground(SIDEBAR_COLOR);
        sidebar.setPreferredSize(new Dimension(250, getHeight()));

        // Header
        JPanel header = new JPanel();
        header.setLayout(new BorderLayout());
        header.setBackground(SIDEBAR_COLOR.darker());
        header.setBorder(new EmptyBorder(20, 15, 20, 15));

        JLabel title = new JLabel("Enrolment System");
        title.setFont(new Font("Segoe UI", Font.BOLD, 16));
        title.setForeground(Color.WHITE);

        JLabel userInfo = new JLabel("Admin: " + loggedIn.getUsername());
        userInfo.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        userInfo.setForeground(new Color(189, 195, 199));

        header.add(title, BorderLayout.NORTH);
        header.add(userInfo, BorderLayout.SOUTH);

        // Navigation buttons
        JPanel navPanel = new JPanel();
        navPanel.setLayout(new GridLayout(0, 1, 5, 5));
        navPanel.setBackground(SIDEBAR_COLOR);
        navPanel.setBorder(new EmptyBorder(20, 10, 20, 10));

        String[] navItems = {"📊 Dashboard", "👥 Student Management", "📚 Course Management", 
                           "🎓 Enrollment Management", "👤 User Management", "🚪 Logout"};
        String[] cards = {"dashboard", "students", "courses", "enrollments", "users", "logout"};

        for (int i = 0; i < navItems.length; i++) {
            JButton navButton = createNavButton(navItems[i], cards[i]);
            navPanel.add(navButton);
        }

        sidebar.add(header, BorderLayout.NORTH);
        sidebar.add(navPanel, BorderLayout.CENTER);

        return sidebar;
    }

    private JButton createNavButton(String text, String card) {
        JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        button.setForeground(Color.WHITE);
        button.setHorizontalAlignment(SwingConstants.LEFT);
        button.setBorder(BorderFactory.createEmptyBorder(12, 15, 12, 15));
        button.setBackground(SIDEBAR_COLOR);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setFocusPainted(false);

        // Add hover effect
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(PRIMARY_COLOR);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(SIDEBAR_COLOR);
            }
        });

        button.addActionListener(e -> {
            if (card.equals("logout")) {
                int confirm = JOptionPane.showConfirmDialog(this,
                    "Are you sure you want to logout?", "Confirm Logout",
                    JOptionPane.YES_NO_OPTION);
                if (confirm == JOptionPane.YES_OPTION) {
                    dispose();
                    new LoginGUI().setVisible(true);
                }
            } else {
                cardLayout.show(mainContentPanel, card);
                refreshCurrentView(card);
            }
        });

        return button;
    }

    private void refreshCurrentView(String view) {
        switch (view) {
            case "students":
                refreshStudents();
                break;
            case "courses":
                refreshCourses();
                break;
            case "enrollments":
                refreshEnrollments();
                break;
            case "users":
                refreshUsers();
                break;
        }
    }

    // DASHBOARD VIEW 
    private JPanel createDashboardView() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(CONTENT_BG);
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));

        // Header
        JLabel header = new JLabel("Admin Dashboard");
        header.setFont(new Font("Segoe UI", Font.BOLD, 24));
        header.setBorder(new EmptyBorder(0, 0, 20, 0));

        // Stats cards
        JPanel statsPanel = new JPanel(new GridLayout(2, 2, 15, 15));
        statsPanel.setBackground(CONTENT_BG);

        // Create stat cards
        statsPanel.add(createStatCard("Total Students", "Loading...", PRIMARY_COLOR, "👥"));
        statsPanel.add(createStatCard("Total Courses", "Loading...", SUCCESS_COLOR, "📚"));
        statsPanel.add(createStatCard("Pending Enrollments", "Loading...", WARNING_COLOR, "⏳"));
        statsPanel.add(createStatCard("Active Users", "Loading...", SECONDARY_COLOR, "👤"));

        panel.add(header, BorderLayout.NORTH);
        panel.add(statsPanel, BorderLayout.CENTER);

        // Load actual data
        loadDashboardStats(statsPanel);

        return panel;
    }

    private void loadDashboardStats(JPanel statsPanel) {
        new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() throws Exception {
                try (Socket socket = new Socket("localhost", 12345)) {
                    ObjectOutputStream out = new ObjectOutputStream(socket.getOutputStream());
                    ObjectInputStream in = new ObjectInputStream(socket.getInputStream());

                    // Get students count
                    out.writeObject(new Request("GET_STUDENTS", null));
                    Response studentsRes = (Response) in.readObject();
                    int studentCount = studentsRes.isSuccess() ? ((List<?>) studentsRes.getData()).size() : 0;

                    // Get courses count
                    out.writeObject(new Request("GET_COURSES", null));
                    Response coursesRes = (Response) in.readObject();
                    int courseCount = coursesRes.isSuccess() ? ((List<?>) coursesRes.getData()).size() : 0;

                    // Get pending enrollments
                    out.writeObject(new Request("GET_PENDING_ENROLLMENTS", null));
                    Response pendingRes = (Response) in.readObject();
                    int pendingCount = pendingRes.isSuccess() ? ((List<?>) pendingRes.getData()).size() : 0;

                    // Get users count
                    out.writeObject(new Request("GET_USERS", null));
                    Response usersRes = (Response) in.readObject();
                    int userCount = usersRes.isSuccess() ? ((List<?>) usersRes.getData()).size() : 0;

                    // Update UI
                    SwingUtilities.invokeLater(() -> {
                        statsPanel.removeAll();
                        
                        statsPanel.add(createStatCard("Total Students", String.valueOf(studentCount), PRIMARY_COLOR, "👥"));
                        statsPanel.add(createStatCard("Total Courses", String.valueOf(courseCount), SUCCESS_COLOR, "📚"));
                        statsPanel.add(createStatCard("Pending Enrollments", String.valueOf(pendingCount), WARNING_COLOR, "⏳"));
                        statsPanel.add(createStatCard("Active Users", String.valueOf(userCount), SECONDARY_COLOR, "👤"));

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

    private JPanel createStatCard(String title, String value, Color color, String icon) {
        JPanel card = new JPanel();
        card.setLayout(new BorderLayout());
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(222, 226, 230)),
            BorderFactory.createEmptyBorder(20, 20, 20, 20)
        ));

        JLabel iconLabel = new JLabel(icon);
        iconLabel.setFont(new Font("Segoe UI", Font.PLAIN, 24));
        iconLabel.setBorder(new EmptyBorder(0, 0, 10, 0));

        JLabel valueLabel = new JLabel(value);
        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 28));
        valueLabel.setForeground(color);

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        titleLabel.setForeground(new Color(108, 117, 125));

        JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setOpaque(false);
        content.add(iconLabel);
        content.add(valueLabel);
        content.add(titleLabel);

        card.add(content, BorderLayout.CENTER);
        return card;
    }

    // ==================== STUDENT MANAGEMENT VIEW ====================
    private JTable studentsTable;
    private DefaultTableModel studentsTableModel;

    private JPanel createStudentManagementView() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(CONTENT_BG);
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));

        // Header
        JLabel header = new JLabel("Student Management");
        header.setFont(new Font("Segoe UI", Font.BOLD, 24));
        header.setBorder(new EmptyBorder(0, 0, 20, 0));

        // Buttons panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        buttonPanel.setBackground(CONTENT_BG);

        JButton addStudentBtn = createModernButton("Add Student", PRIMARY_COLOR);
        JButton refreshBtn = createModernButton("Refresh", SECONDARY_COLOR);
        JButton deleteStudentBtn = createModernButton("Delete Student", DANGER_COLOR);

        buttonPanel.add(addStudentBtn);
        buttonPanel.add(refreshBtn);
        buttonPanel.add(deleteStudentBtn);

        // Table
        String[] columns = {"Student ID", "Name", "Surname", "Email"};
        studentsTableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // Make table non-editable
            }
        };
        studentsTable = new JTable(studentsTableModel);
        studentsTable.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        studentsTable.setRowHeight(30);
        studentsTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane scrollPane = new JScrollPane(studentsTable);
        scrollPane.setPreferredSize(new Dimension(800, 400));

        panel.add(header, BorderLayout.NORTH);
        panel.add(buttonPanel, BorderLayout.CENTER);
        panel.add(scrollPane, BorderLayout.SOUTH);

        // Button actions
        addStudentBtn.addActionListener(e -> addStudent());
        refreshBtn.addActionListener(e -> refreshStudents());
        deleteStudentBtn.addActionListener(e -> deleteStudent());

        // Load initial data
        refreshStudents();

        return panel;
    }

    private void refreshStudents() {
        new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() throws Exception {
                try (Socket socket = new Socket("localhost", 12345)) {
                    ObjectOutputStream out = new ObjectOutputStream(socket.getOutputStream());
                    ObjectInputStream in = new ObjectInputStream(socket.getInputStream());

                    out.writeObject(new Request("GET_STUDENTS", null));
                    Response res = (Response) in.readObject();

                    SwingUtilities.invokeLater(() -> {
                        studentsTableModel.setRowCount(0);
                        if (res.isSuccess()) {
                            // Use fully qualified class name to avoid ambiguity
                            List<za.ac.mycput.studentenrolmentsystem.Domain.Student> students = 
                             (List<za.ac.mycput.studentenrolmentsystem.Domain.Student>) res.getData();
                            for (za.ac.mycput.studentenrolmentsystem.Domain.Student student : students) {
                              studentsTableModel.addRow(new Object[]{
                              student.getStudent_id(),
                              student.getName(),
                              student.getSurname(),
                              student.getEmail()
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

    private void addStudent() {
        JTextField idField = new JTextField();
        JTextField nameField = new JTextField();
        JTextField surnameField = new JTextField();
        JTextField emailField = new JTextField();

        Object[] message = {
            "Student ID:", idField,
            "Name:", nameField,
            "Surname:", surnameField,
            "Email:", emailField
        };

        int option = JOptionPane.showConfirmDialog(this, message, "Add Student", JOptionPane.OK_CANCEL_OPTION);
        if (option == JOptionPane.OK_OPTION) {
            String id = idField.getText().trim();
            String name = nameField.getText().trim();
            String surname = surnameField.getText().trim();
            String email = emailField.getText().trim();

            if (id.isEmpty() || name.isEmpty() || surname.isEmpty() || email.isEmpty()) {
                JOptionPane.showMessageDialog(this, "All fields are required!", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            // Use fully qualified class name
            za.ac.mycput.studentenrolmentsystem.Domain.Student student = 
                new za.ac.mycput.studentenrolmentsystem.Domain.Student(id, name, surname, email);
            sendRequest(new Request("ADD_STUDENT", student), "Student added successfully!");
            refreshStudents();
        }
    }

    private void deleteStudent() {
        int selectedRow = studentsTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a student to delete.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        String studentId = (String) studentsTableModel.getValueAt(selectedRow, 0);
        int confirm = JOptionPane.showConfirmDialog(this,
            "Are you sure you want to delete student " + studentId + "?",
            "Confirm Delete", JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            sendRequest(new Request("DELETE_STUDENT", studentId), "Student deleted successfully!");
            refreshStudents();
        }
    }

    // COURSE MANAGEMENT VIEW 
    private JTable coursesTable;
    private DefaultTableModel coursesTableModel;

    private JPanel createCourseManagementView() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(CONTENT_BG);
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));

        JLabel header = new JLabel("Course Management");
        header.setFont(new Font("Segoe UI", Font.BOLD, 24));
        header.setBorder(new EmptyBorder(0, 0, 20, 0));

        // Buttons panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        buttonPanel.setBackground(CONTENT_BG);

        JButton addCourseBtn = createModernButton("Add Course", PRIMARY_COLOR);
        JButton refreshBtn = createModernButton("Refresh", SECONDARY_COLOR);
        JButton deleteCourseBtn = createModernButton("Delete Course", DANGER_COLOR);

        buttonPanel.add(addCourseBtn);
        buttonPanel.add(refreshBtn);
        buttonPanel.add(deleteCourseBtn);

        // Table
        String[] columns = {"Course ID", "Course Name"};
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
        scrollPane.setPreferredSize(new Dimension(800, 400));

        panel.add(header, BorderLayout.NORTH);
        panel.add(buttonPanel, BorderLayout.CENTER);
        panel.add(scrollPane, BorderLayout.SOUTH);

        // Button actions
        addCourseBtn.addActionListener(e -> addCourse());
        refreshBtn.addActionListener(e -> refreshCourses());
        deleteCourseBtn.addActionListener(e -> deleteCourse());

        refreshCourses();

        return panel;
    }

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
                          course.getCourse_name()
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

    private void addCourse() {
        JTextField idField = new JTextField();
        JTextField nameField = new JTextField();

        Object[] message = {
            "Course ID:", idField,
            "Course Name:", nameField
        };

        int option = JOptionPane.showConfirmDialog(this, message, "Add Course", JOptionPane.OK_CANCEL_OPTION);
        if (option == JOptionPane.OK_OPTION) {
            String id = idField.getText().trim();
            String name = nameField.getText().trim();

            if (id.isEmpty() || name.isEmpty()) {
                JOptionPane.showMessageDialog(this, "All fields are required!", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            Course course = new Course(id, name);
            sendRequest(new Request("ADD_COURSE", course), "Course added successfully!");
            refreshCourses();
        }
    }

    private void deleteCourse() {
        int selectedRow = coursesTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a course to delete.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        String courseId = (String) coursesTableModel.getValueAt(selectedRow, 0);
        int confirm = JOptionPane.showConfirmDialog(this,
            "Are you sure you want to delete course " + courseId + "?",
            "Confirm Delete", JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            sendRequest(new Request("DELETE_COURSE", courseId), "Course deleted successfully!");
            refreshCourses();
        }
    }

    //  ENROLLMENT MANAGEMENT VIEW 
    private JTable enrollmentsTable;
    private DefaultTableModel enrollmentsTableModel;

    private JPanel createEnrollmentManagementView() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(CONTENT_BG);
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));

        JLabel header = new JLabel("Enrollment Management");
        header.setFont(new Font("Segoe UI", Font.BOLD, 24));
        header.setBorder(new EmptyBorder(0, 0, 20, 0));

        // Buttons panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        buttonPanel.setBackground(CONTENT_BG);

        JButton pendingBtn = createModernButton("View Pending", WARNING_COLOR);
        JButton approveBtn = createModernButton("Approve Selected", SUCCESS_COLOR);
        JButton declineBtn = createModernButton("Decline Selected", DANGER_COLOR);
        JButton refreshBtn = createModernButton("Refresh", SECONDARY_COLOR);

        buttonPanel.add(pendingBtn);
        buttonPanel.add(approveBtn);
        buttonPanel.add(declineBtn);
        buttonPanel.add(refreshBtn);

        // Table
        String[] columns = {"Student ID", "Course ID", "Status"};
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
        scrollPane.setPreferredSize(new Dimension(800, 400));

        panel.add(header, BorderLayout.NORTH);
        panel.add(buttonPanel, BorderLayout.CENTER);
        panel.add(scrollPane, BorderLayout.SOUTH);

        // Button actions
        pendingBtn.addActionListener(e -> showPendingEnrollments());
        approveBtn.addActionListener(e -> approveEnrollment());
        declineBtn.addActionListener(e -> declineEnrollment());
        refreshBtn.addActionListener(e -> refreshEnrollments());

        refreshEnrollments();

        return panel;
    }

    private void refreshEnrollments() {
        // Show all enrollments by default
        showPendingEnrollments();
    }

    private void showPendingEnrollments() {
        new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() throws Exception {
                try (Socket socket = new Socket("localhost", 12345)) {
                    ObjectOutputStream out = new ObjectOutputStream(socket.getOutputStream());
                    ObjectInputStream in = new ObjectInputStream(socket.getInputStream());

                    out.writeObject(new Request("GET_PENDING_ENROLLMENTS", null));
                    Response res = (Response) in.readObject();

                    SwingUtilities.invokeLater(() -> {
                        enrollmentsTableModel.setRowCount(0);
                        if (res.isSuccess()) {
                            List<Enrolment> enrollments = (List<Enrolment>) res.getData();
                            for (Enrolment enrollment : enrollments) {
                            enrollmentsTableModel.addRow(new Object[]{
                            enrollment.getStudent_id(),
                           enrollment.getCourse_id(),
                           enrollment.getStatus()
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

    private void approveEnrollment() {
        int selectedRow = enrollmentsTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select an enrollment to approve.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        String studentId = (String) enrollmentsTableModel.getValueAt(selectedRow, 0);
        String courseId = (String) enrollmentsTableModel.getValueAt(selectedRow, 1);

        Enrolment enrollment = new Enrolment(studentId, courseId);
        sendRequest(new Request("APPROVE_ENROLLMENT", enrollment), "Enrollment approved successfully!");
        refreshEnrollments();
    }

    private void declineEnrollment() {
        int selectedRow = enrollmentsTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select an enrollment to decline.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        String studentId = (String) enrollmentsTableModel.getValueAt(selectedRow, 0);
        String courseId = (String) enrollmentsTableModel.getValueAt(selectedRow, 1);

        Enrolment enrollment = new Enrolment(studentId, courseId);
        sendRequest(new Request("DECLINE_ENROLLMENT", enrollment), "Enrollment declined successfully!");
        refreshEnrollments();
    }

    //USER MANAGEMENT VIEW 
    private JTable usersTable;
    private DefaultTableModel usersTableModel;

    private JPanel createUserManagementView() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(CONTENT_BG);
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));

        JLabel header = new JLabel("User Management");
        header.setFont(new Font("Segoe UI", Font.BOLD, 24));
        header.setBorder(new EmptyBorder(0, 0, 20, 0));

        // Buttons panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        buttonPanel.setBackground(CONTENT_BG);

        JButton addUserBtn = createModernButton("Add User", PRIMARY_COLOR);
        JButton refreshBtn = createModernButton("Refresh", SECONDARY_COLOR);
        JButton deleteUserBtn = createModernButton("Delete User", DANGER_COLOR);

        buttonPanel.add(addUserBtn);
        buttonPanel.add(refreshBtn);
        buttonPanel.add(deleteUserBtn);

        // Table
        String[] columns = {"Username", "Role"};
        usersTableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        usersTable = new JTable(usersTableModel);
        usersTable.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        usersTable.setRowHeight(30);
        usersTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane scrollPane = new JScrollPane(usersTable);
        scrollPane.setPreferredSize(new Dimension(800, 400));

        panel.add(header, BorderLayout.NORTH);
        panel.add(buttonPanel, BorderLayout.CENTER);
        panel.add(scrollPane, BorderLayout.SOUTH);

        // Button actions
        addUserBtn.addActionListener(e -> addUser());
        refreshBtn.addActionListener(e -> refreshUsers());
        deleteUserBtn.addActionListener(e -> deleteUser());

        refreshUsers();

        return panel;
    }

    private void refreshUsers() {
        new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() throws Exception {
                try (Socket socket = new Socket("localhost", 12345)) {
                    ObjectOutputStream out = new ObjectOutputStream(socket.getOutputStream());
                    ObjectInputStream in = new ObjectInputStream(socket.getInputStream());

                    out.writeObject(new Request("GET_USERS", null));
                    Response res = (Response) in.readObject();

                    SwingUtilities.invokeLater(() -> {
                        usersTableModel.setRowCount(0);
                        if (res.isSuccess()) {
                         List<User> users = (List<User>) res.getData();
                         for (User user : users) {
                            usersTableModel.addRow(new Object[]{
                            user.getUsername(),
                            user.getRole()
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

    private void addUser() {
        JTextField usernameField = new JTextField();
        JPasswordField passwordField = new JPasswordField();
        JComboBox<String> roleComboBox = new JComboBox<>(new String[]{"admin", "student"});

        Object[] message = {
            "Username:", usernameField,
            "Password:", passwordField,
            "Role:", roleComboBox
        };

        int option = JOptionPane.showConfirmDialog(this, message, "Add User", JOptionPane.OK_CANCEL_OPTION);
        if (option == JOptionPane.OK_OPTION) {
            String username = usernameField.getText().trim();
            String password = new String(passwordField.getPassword());
            String role = (String) roleComboBox.getSelectedItem();

            if (username.isEmpty() || password.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Username and password are required!", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            User user = new User(username, password, role);
            sendRequest(new Request("ADD_USER", user), "User added successfully!");
            refreshUsers();
        }
    }

    private void deleteUser() {
        int selectedRow = usersTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a user to delete.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        String username = (String) usersTableModel.getValueAt(selectedRow, 0);
        int confirm = JOptionPane.showConfirmDialog(this,
            "Are you sure you want to delete user " + username + "?",
            "Confirm Delete", JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            sendRequest(new Request("DELETE_USER", username), "User deleted successfully!");
            refreshUsers();
        }
    }

    // UTILITY METHODS 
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
                            JOptionPane.showMessageDialog(Admin.this, successMsg, "Success", JOptionPane.INFORMATION_MESSAGE);
                        } else {
                            JOptionPane.showMessageDialog(Admin.this, res.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                        }
                    });
                    return res.isSuccess();
                } catch (Exception e) {
                    SwingUtilities.invokeLater(() -> {
                        JOptionPane.showMessageDialog(Admin.this, "Connection error: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                    });
                    return false;
                }
            }
        }.execute();
    }
}