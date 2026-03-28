package za.ac.mycput.studentenrolmentsystem.client.GUI;

/**
 *
 * @author Likho
 */

import za.ac.mycput.studentenrolmentsystem.Domain.User;
import za.ac.mycput.studentenrolmentsystem.Shared.Request;
import za.ac.mycput.studentenrolmentsystem.Shared.Response;

import javax.swing.*;
import java.awt.*;
import java.io.*;
import java.net.Socket;

public class LoginGUI extends JFrame {
    private JTextField usernameField;
    private JPasswordField passwordField;
    private JButton loginButton;
    private JComboBox<String> roleComboBox;

    // Modern color scheme
    private final Color PRIMARY_COLOR = new Color(41, 128, 185);
    private final Color SECONDARY_COLOR = new Color(52, 152, 219);
    private final Color ACCENT_COLOR = new Color(46, 204, 113);
    private final Color BACKGROUND_COLOR = new Color(248, 249, 250);
    private final Color TEXT_COLOR = new Color(52, 73, 94);

    public LoginGUI() {
        setTitle("Student Enrolment System - Login");
        setSize(1000, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);
        
        initializeComponents();
        setupLayout();
    }

    private void initializeComponents() {
        // Username field
        usernameField = new JTextField();
        styleTextField(usernameField);
        
        // Password field
        passwordField = new JPasswordField();
        styleTextField(passwordField);
        
        // Role selector - use lowercase to match your database
        roleComboBox = new JComboBox<>(new String[]{"student", "admin"});
        roleComboBox.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        roleComboBox.setBackground(Color.WHITE);
        roleComboBox.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(206, 212, 218), 1),
            BorderFactory.createEmptyBorder(8, 10, 8, 10)
        ));

        // Login button
        loginButton = new JButton("SIGN IN");
        loginButton.setFont(new Font("Segoe UI", Font.BOLD, 14));
        loginButton.setBackground(PRIMARY_COLOR);
        loginButton.setForeground(Color.WHITE);
        loginButton.setBorder(BorderFactory.createEmptyBorder(12, 30, 12, 30));
        loginButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        loginButton.setFocusPainted(false);

        // Add hover effect
        loginButton.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                loginButton.setBackground(SECONDARY_COLOR);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                loginButton.setBackground(PRIMARY_COLOR);
            }
        });

        // Add action listeners
        loginButton.addActionListener(e -> attemptLogin());
        passwordField.addActionListener(e -> attemptLogin());
    }

    private void styleTextField(JTextField field) {
        field.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        field.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(206, 212, 218), 1),
            BorderFactory.createEmptyBorder(8, 12, 8, 12)
        ));
        field.setBackground(Color.WHITE);
    }

    private void setupLayout() {
        // Main panel with background
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(BACKGROUND_COLOR);

        // Left panel with branding
        JPanel leftPanel = new JPanel(new BorderLayout());
        leftPanel.setBackground(PRIMARY_COLOR);
        leftPanel.setPreferredSize(new Dimension(400, 600));

        // Branding content
        JPanel brandingContent = new JPanel();
        brandingContent.setOpaque(false);
        brandingContent.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridwidth = GridBagConstraints.REMAINDER;
        gbc.anchor = GridBagConstraints.CENTER;
        gbc.insets = new Insets(10, 20, 10, 20);

        JLabel iconLabel = new JLabel("🎓");
        iconLabel.setFont(new Font("Segoe UI", Font.PLAIN, 64));
        iconLabel.setForeground(Color.WHITE);

        JLabel titleLabel = new JLabel("Student Enrolment");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 28));
        titleLabel.setForeground(Color.WHITE);

        JLabel subtitleLabel = new JLabel("Management System");
        subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 18));
        subtitleLabel.setForeground(new Color(236, 240, 241));

        JLabel descriptionLabel = new JLabel("<html><center>Streamline your academic journey with our comprehensive enrolment platform</center></html>");
        descriptionLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        descriptionLabel.setForeground(new Color(236, 240, 241));

        brandingContent.add(iconLabel, gbc);
        brandingContent.add(Box.createVerticalStrut(20), gbc);
        brandingContent.add(titleLabel, gbc);
        brandingContent.add(subtitleLabel, gbc);
        brandingContent.add(Box.createVerticalStrut(30), gbc);
        brandingContent.add(descriptionLabel, gbc);

        leftPanel.add(brandingContent, BorderLayout.CENTER);

        // Right panel with login form
        JPanel rightPanel = new JPanel();
        rightPanel.setLayout(new GridBagLayout());
        rightPanel.setOpaque(false);
        rightPanel.setBorder(BorderFactory.createEmptyBorder(60, 60, 60, 60));
        rightPanel.setBackground(BACKGROUND_COLOR);

        GridBagConstraints constraints = new GridBagConstraints();
        constraints.gridwidth = GridBagConstraints.REMAINDER;
        constraints.fill = GridBagConstraints.HORIZONTAL;
        constraints.insets = new Insets(8, 0, 8, 0);

        JLabel loginTitle = new JLabel("Welcome Back");
        loginTitle.setFont(new Font("Segoe UI", Font.BOLD, 24));
        loginTitle.setForeground(TEXT_COLOR);
        constraints.insets = new Insets(0, 0, 30, 0);
        rightPanel.add(loginTitle, constraints);

        JLabel loginSubtitle = new JLabel("Sign in to your account");
        loginSubtitle.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        loginSubtitle.setForeground(new Color(108, 117, 125));
        constraints.insets = new Insets(0, 0, 30, 0);
        rightPanel.add(loginSubtitle, constraints);

        // Form fields
        constraints.insets = new Insets(5, 0, 15, 0);
        
        JLabel userLabel = new JLabel("USERNAME");
        userLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        userLabel.setForeground(TEXT_COLOR);
        rightPanel.add(userLabel, constraints);
        rightPanel.add(usernameField, constraints);

        JLabel passLabel = new JLabel("PASSWORD");
        passLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        passLabel.setForeground(TEXT_COLOR);
        rightPanel.add(passLabel, constraints);
        rightPanel.add(passwordField, constraints);

        JLabel roleLabel = new JLabel("ROLE");
        roleLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        roleLabel.setForeground(TEXT_COLOR);
        rightPanel.add(roleLabel, constraints);
        rightPanel.add(roleComboBox, constraints);

        constraints.insets = new Insets(20, 0, 15, 0);
        rightPanel.add(loginButton, constraints);

        // Add panels to main layout
        mainPanel.add(leftPanel, BorderLayout.WEST);
        mainPanel.add(rightPanel, BorderLayout.CENTER);

        setContentPane(mainPanel);
    }

    private void attemptLogin() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword()).trim();
        String role = roleComboBox.getSelectedItem().toString();

        if (username.isEmpty() || password.isEmpty()) {
            showError("Please enter both username and password.");
            return;
        }

        // Show loading state
        loginButton.setText("SIGNING IN...");
        loginButton.setEnabled(false);

        new SwingWorker<Boolean, Void>() {
            private String message;
            private User loggedInUser;
            
            @Override
            protected Boolean doInBackground() throws Exception {
                try (Socket socket = new Socket("localhost", 12345)) {
                    ObjectOutputStream out = new ObjectOutputStream(socket.getOutputStream());
                    ObjectInputStream in = new ObjectInputStream(socket.getInputStream());

                    User user = new User(username, password, role);
                    out.writeObject(new Request("LOGIN", user));
                    out.flush();

                    Response response = (Response) in.readObject();

                    if (response.isSuccess()) {
                        loggedInUser = (User) response.getData();
                        
                        // Check if student is registered 
                        if (loggedInUser.getRole().equalsIgnoreCase("student")) {
                            return checkStudentRegistration(loggedInUser.getUsername());
                        }
                        return true;
                    } else {
                        message = response.getMessage();
                        return false;
                    }
                } catch (Exception ex) {
                    message = "Connection failed: " + ex.getMessage();
                    return false;
                }
            }

            @Override
            protected void done() {
                loginButton.setText("SIGN IN");
                loginButton.setEnabled(true);
                
                try {
                    if (get()) {
                        // Login successful
                        dispose();
                        SwingUtilities.invokeLater(() -> {
                            if (loggedInUser.getRole().equalsIgnoreCase("admin")) {
                                new Admin(loggedInUser).setVisible(true);
                            } else {
                                new Student(loggedInUser).setVisible(true);
                            }
                        });
                    } else {
                        showError(message);
                    }
                } catch (Exception ex) {
                    showError("An error occurred during login.");
                }
            }
        }.execute();
    }

    private boolean checkStudentRegistration(String studentId) {
        try (Socket checkSocket = new Socket("localhost", 12345)) {
            ObjectOutputStream checkOut = new ObjectOutputStream(checkSocket.getOutputStream());
            ObjectInputStream checkIn = new ObjectInputStream(checkSocket.getInputStream());
            
            checkOut.writeObject(new Request("GET_STUDENT_BY_ID", studentId));
            Response checkRes = (Response) checkIn.readObject();
            
            if (!checkRes.isSuccess() || checkRes.getData() == null) {
                SwingUtilities.invokeLater(() -> {
                    JOptionPane.showMessageDialog(this, 
                        "Welcome! Please complete your student registration in the next screen.", 
                        "Registration Required", JOptionPane.INFORMATION_MESSAGE);
                });
            }
            return true;
        } catch (Exception ex) {
            System.out.println("Could not check student registration status: " + ex.getMessage());
            return true; 
        }
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Login Error", 
            JOptionPane.ERROR_MESSAGE);
    }

    public static void main(String[] args) {
       //No look n feel
        SwingUtilities.invokeLater(() -> {
            new LoginGUI().setVisible(true);
        });
    }
}