package gui;

import dao.UserDAO;
import models.User;
import utils.UIConstants;
import utils.UIConstants.*;
import java.awt.*;
import java.awt.event.*;

public class RegistrationFrame extends Frame {
    private CustomTextField usernameField;
    private CustomTextField passwordField;
    private CustomTextField nameField;
    private CustomTextField phoneField;
    private CustomChoice roleChoice;
    private Label messageLabel;
    private UserDAO userDAO;
    
    public RegistrationFrame() {
        userDAO = new UserDAO();
        setupUI();
    }
    
    private void setupUI() {
        setTitle("Register New Account");
        setSize(450, 500);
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
        
        Label titleLabel = new Label("Register New Account");
        titleLabel.setFont(UIConstants.TITLE_FONT);
        titleLabel.setForeground(Color.WHITE);
        headerPanel.add(titleLabel);
        
        add(headerPanel, gbc);
        
        // Name label and field
        gbc.gridy = 1;
        gbc.gridwidth = 1;
        gbc.anchor = GridBagConstraints.EAST;
        add(new Label("Name:"), gbc);
        
        gbc.gridx = 1;
        gbc.anchor = GridBagConstraints.WEST;
        nameField = new CustomTextField(20);
        add(nameField, gbc);
        
        // Username label and field
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.anchor = GridBagConstraints.EAST;
        Label usernameLabel = new Label("Username:");
        usernameLabel.setFont(UIConstants.NORMAL_FONT);
        add(usernameLabel, gbc);
        
        gbc.gridx = 1;
        gbc.anchor = GridBagConstraints.WEST;
        usernameField = new CustomTextField(20);
        add(usernameField, gbc);
        
        // Password label and field
        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.anchor = GridBagConstraints.EAST;
        Label passwordLabel = new Label("Password:");
        passwordLabel.setFont(UIConstants.NORMAL_FONT);
        add(passwordLabel, gbc);
        
        gbc.gridx = 1;
        gbc.anchor = GridBagConstraints.WEST;
        passwordField = new CustomTextField(20);
        passwordField.setEchoChar('*');
        add(passwordField, gbc);
        
        // Phone label and field
        gbc.gridx = 0;
        gbc.gridy = 4;
        gbc.anchor = GridBagConstraints.EAST;
        Label phoneLabel = new Label("Phone:");
        phoneLabel.setFont(UIConstants.NORMAL_FONT);
        add(phoneLabel, gbc);
        
        gbc.gridx = 1;
        gbc.anchor = GridBagConstraints.WEST;
        phoneField = new CustomTextField(20);
        add(phoneField, gbc);
        
        // Role label and choice
        gbc.gridx = 0;
        gbc.gridy = 5;
        gbc.anchor = GridBagConstraints.EAST;
        add(new Label("Role:"), gbc);
        
        gbc.gridx = 1;
        gbc.anchor = GridBagConstraints.WEST;
        roleChoice = new CustomChoice();
        roleChoice.add("Customer");
        roleChoice.add("Driver");
        add(roleChoice, gbc);
        
        // Register button
        gbc.gridx = 0;
        gbc.gridy = 6;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        gbc.insets = new Insets(20, 10, 20, 10);
        CustomButton registerButton = new CustomButton("Register");
        registerButton.setFont(UIConstants.HEADING_FONT);
        registerButton.addActionListener(e -> handleRegistration());
        add(registerButton, gbc);
        
        // Message label
        gbc.gridy = 7;
        messageLabel = new Label("");
        messageLabel.setForeground(Color.RED);
        add(messageLabel, gbc);
        
        // Center the frame on screen
        setLocationRelativeTo(null);
        setVisible(true);
    }
    
    private void handleRegistration() {
        String name = nameField.getText();
        String username = usernameField.getText();
        String password = passwordField.getText();
        String phone = phoneField.getText();
        User.UserRole role = roleChoice.getSelectedItem().equals("Customer") ? 
                           User.UserRole.CUSTOMER : User.UserRole.DRIVER;
        
        if (name.isEmpty() || username.isEmpty() || password.isEmpty() || phone.isEmpty()) {
            messageLabel.setText("All fields are required");
            return;
        }
        
        User newUser = new User(username, password, role, name, phone);
        User createdUser = userDAO.createUser(newUser);
        
        if (createdUser != null) {
            messageLabel.setForeground(UIConstants.SUCCESS_COLOR);
            messageLabel.setText("Registration successful! Please login.");
            // Close the registration window after 2 seconds
            new Thread(() -> {
                try {
                    Thread.sleep(2000);
                    dispose();
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }).start();
        } else {
            String err = userDAO.getLastError();
            if (err != null && !err.isEmpty()) {
                // Show a concise user-friendly message (trim long SQL messages)
                if (err.length() > 150) err = err.substring(0, 150) + "...";
                messageLabel.setText("Registration failed: " + err);
            } else {
                messageLabel.setText("Registration failed. Username might be taken.");
            }
        }
    }
}