package gui;

import dao.UserDAO;
import models.User;
import utils.UIConstants;
import utils.UIConstants.*;
import java.awt.*;
import java.awt.event.*;

public class LoginFrame extends Frame {
    private CustomTextField usernameField;
    private CustomTextField passwordField;
    private Label messageLabel;
    private UserDAO userDAO;
    
    public LoginFrame() {
        userDAO = new UserDAO();
        setupUI();
    }
    
    private void setupUI() {
        setTitle("Cab Booking System - Login");
        setSize(450, 400);
        setLayout(new GridBagLayout());
        setBackground(UIConstants.BACKGROUND_COLOR);
        GridBagConstraints gbc = new GridBagConstraints();
        
        // Add window closing event
        addWindowListener(new WindowAdapter() {
            public void windowClosing(WindowEvent we) {
                dispose();
            }
        });
        
        // Header Panel
        Panel headerPanel = new Panel();
        headerPanel.setBackground(UIConstants.PRIMARY_COLOR);
        
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        gbc.insets = new Insets(20, 20, 20, 20);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        Label titleLabel = new Label("Welcome to Cab Booking System");
        titleLabel.setFont(UIConstants.TITLE_FONT);
        titleLabel.setForeground(Color.WHITE);
        headerPanel.add(titleLabel);
        
        add(headerPanel, gbc);
        
        // Username label and field
        gbc.gridy = 1;
        gbc.gridwidth = 1;
        gbc.anchor = GridBagConstraints.EAST;
        add(new Label("Username:"), gbc);
        
        gbc.gridx = 1;
        gbc.anchor = GridBagConstraints.WEST;
        usernameField = new CustomTextField(20);
        add(usernameField, gbc);
        
        // Password label and field
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.anchor = GridBagConstraints.EAST;
        Label passwordLabel = new Label("Password:");
        passwordLabel.setFont(UIConstants.NORMAL_FONT);
        add(passwordLabel, gbc);
        
        gbc.gridx = 1;
        gbc.anchor = GridBagConstraints.WEST;
        passwordField = new CustomTextField(20);
        passwordField.setEchoChar('*');
        add(passwordField, gbc);
        
        // Login button
        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        gbc.insets = new Insets(20, 10, 10, 10);
        CustomButton loginButton = new CustomButton("Login");
        loginButton.setFont(UIConstants.HEADING_FONT);
        loginButton.addActionListener(e -> handleLogin());
        add(loginButton, gbc);
        
        // Register button
        gbc.gridy = 4;
        gbc.insets = new Insets(10, 10, 20, 10);
        CustomButton registerButton = new CustomButton("Register New Account");
        registerButton.setBackground(UIConstants.SECONDARY_COLOR);
        registerButton.addActionListener(e -> showRegistration());
        add(registerButton, gbc);
        
        // Message label
        gbc.gridy = 5;
        messageLabel = new Label("");
        messageLabel.setForeground(Color.RED);
        add(messageLabel, gbc);
        
        // Center the frame on screen
        setLocationRelativeTo(null);
        setVisible(true);
    }
    
    private void handleLogin() {
        String username = usernameField.getText();
        String password = passwordField.getText();
        
        if (username.isEmpty() || password.isEmpty()) {
            messageLabel.setText("Please enter both username and password");
            return;
        }
        
        User user = userDAO.authenticate(username, password);
        if (user != null) {
            switch (user.getRole()) {
                case CUSTOMER:
                    new CustomerDashboard(user);
                    break;
                case DRIVER:
                    new DriverDashboard(user);
                    break;
                case ADMIN:
                    messageLabel.setText("Admin interface not implemented");
                    return;
            }
            dispose();
        } else {
            messageLabel.setText("Invalid username or password");
        }
    }
    
    private void showRegistration() {
        new RegistrationFrame();
    }
    
    public static void main(String[] args) {
        new LoginFrame();
    }
}