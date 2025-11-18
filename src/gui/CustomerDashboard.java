package gui;

import dao.BookingDAO;
import dao.LocationDAO;
import models.Booking;
import models.Location;
import models.User;
import utils.FareCalculator;
import utils.UIConstants;
import utils.UIConstants.*;
import java.awt.*;
import java.awt.event.*;
import javax.swing.border.EmptyBorder;
import java.text.SimpleDateFormat;
import java.util.List;

public class CustomerDashboard extends Frame {
    private User currentUser;
    private BookingDAO bookingDAO;
    private LocationDAO locationDAO;
    private Choice pickupLocationChoice;
    private Choice dropLocationChoice;
    private Label fareLabel;
    private Label messageLabel;
    private List<Location> locations;
    private List<Booking> bookingHistory;
    private TextArea historyArea;
    
    public CustomerDashboard(User user) {
        this.currentUser = user;
        this.bookingDAO = new BookingDAO();
        this.locationDAO = new LocationDAO();
        this.locations = locationDAO.getAllLocations();
        setupUI();
        loadBookingHistory();
    }
    
    private void setupUI() {
        setTitle("Customer Dashboard - " + currentUser.getName());
        setSize(1000, 700);
        setLayout(new GridBagLayout());
        setBackground(UIConstants.BACKGROUND_COLOR);
        GridBagConstraints gbc = new GridBagConstraints();
        
        // Add window closing event
        addWindowListener(new WindowAdapter() {
            public void windowClosing(WindowEvent we) {
                dispose();
                new LoginFrame();
            }
        });
        
        // Header Panel with welcome message
        Panel headerPanel = new Panel();
        headerPanel.setBackground(UIConstants.PRIMARY_COLOR);
        
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        gbc.insets = new Insets(20, 20, 20, 20);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        Label welcomeLabel = new Label("Welcome, " + currentUser.getName() + "!");
        welcomeLabel.setFont(UIConstants.TITLE_FONT);
        welcomeLabel.setForeground(Color.WHITE);
        headerPanel.add(welcomeLabel);
        
        add(headerPanel, gbc);
        
        // Booking Panel with custom styling
        Panel bookingPanel = new Panel(new GridBagLayout()) {
            @Override
            public void paint(Graphics g) {
                Graphics2D g2d = (Graphics2D) g;
                g2d.setColor(Color.WHITE);
                g2d.fillRoundRect(0, 0, getWidth()-1, getHeight()-1, 20, 20);
                super.paint(g);
            }
        };
        bookingPanel.setBackground(Color.WHITE);
        GridBagConstraints bookingGbc = new GridBagConstraints();
        bookingGbc.insets = new Insets(10, 15, 10, 15);
        
        // Pickup location
        bookingGbc.gridx = 0;
        bookingGbc.gridy = 0;
        bookingPanel.add(new Label("Pickup Location:"), bookingGbc);
        
        bookingGbc.gridx = 1;
        pickupLocationChoice = new CustomChoice();
        pickupLocationChoice.setFont(UIConstants.NORMAL_FONT);
        for (Location loc : locations) {
            pickupLocationChoice.add(loc.toString());
        }
        pickupLocationChoice.addItemListener(e -> updateFare());
        bookingPanel.add(pickupLocationChoice, bookingGbc);
        
        // Drop location
        bookingGbc.gridx = 0;
        bookingGbc.gridy = 1;
        bookingPanel.add(new Label("Drop Location:"), bookingGbc);
        
        bookingGbc.gridx = 1;
        dropLocationChoice = new CustomChoice();
        dropLocationChoice.setFont(UIConstants.NORMAL_FONT);
        for (Location loc : locations) {
            dropLocationChoice.add(loc.toString());
        }
        dropLocationChoice.addItemListener(e -> updateFare());
        bookingPanel.add(dropLocationChoice, bookingGbc);
        
        // Fare display
        bookingGbc.gridx = 0;
        bookingGbc.gridy = 2;
        bookingGbc.gridwidth = 2;
        fareLabel = new Label("Estimated Fare: Rs. 0");
        fareLabel.setFont(UIConstants.HEADING_FONT);
        fareLabel.setForeground(UIConstants.PRIMARY_COLOR);
        bookingPanel.add(fareLabel, bookingGbc);
        
        // Book button
        bookingGbc.gridy = 3;
        CustomButton bookButton = new CustomButton("Book Cab");
        bookButton.setFont(UIConstants.HEADING_FONT);
        bookButton.addActionListener(e -> handleBooking());
        bookingPanel.add(bookButton, bookingGbc);
        
        // Message label
        bookingGbc.gridy = 4;
        messageLabel = new Label("");
        messageLabel.setForeground(Color.RED);
        bookingPanel.add(messageLabel, bookingGbc);
        
        // Add booking panel to main frame with margins
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.gridwidth = 1;
        gbc.weightx = 0.5;
        gbc.fill = GridBagConstraints.BOTH;
        gbc.insets = new Insets(20, 20, 20, 10);
        add(bookingPanel, gbc);
        
        // Booking history panel with custom styling
        Panel historyPanel = new Panel(new BorderLayout()) {
            @Override
            public void paint(Graphics g) {
                Graphics2D g2d = (Graphics2D) g;
                g2d.setColor(Color.WHITE);
                g2d.fillRoundRect(0, 0, getWidth()-1, getHeight()-1, 20, 20);
                super.paint(g);
            }
        };
        historyPanel.setBackground(Color.WHITE);
        
        Label historyLabel = new Label("Booking History");
        historyLabel.setFont(UIConstants.HEADING_FONT);
        historyLabel.setForeground(UIConstants.SECONDARY_COLOR);
        Panel historyHeaderPanel = new Panel();
        historyHeaderPanel.add(historyLabel);
        historyHeaderPanel.setBackground(Color.WHITE);
        historyPanel.add(historyHeaderPanel, BorderLayout.NORTH);
        
        historyArea = new TextArea("", 20, 40, TextArea.SCROLLBARS_VERTICAL_ONLY);
        historyArea.setEditable(false);
        historyArea.setFont(UIConstants.NORMAL_FONT);
        historyArea.setBackground(Color.WHITE);
        historyArea.setForeground(UIConstants.TEXT_COLOR);
        historyPanel.add(historyArea, BorderLayout.CENTER);
        
        // Add history panel to main frame with margins
        gbc.gridx = 1;
        gbc.weightx = 0.5;
        gbc.insets = new Insets(20, 10, 20, 20);
        add(historyPanel, gbc);
        
        // Logout button
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.gridwidth = 2;
        gbc.weightx = 0;
        gbc.insets = new Insets(20, 10, 20, 10);
        CustomButton logoutButton = new CustomButton("Logout");
        logoutButton.setBackground(UIConstants.SECONDARY_COLOR);
        logoutButton.addActionListener(e -> {
            dispose();
            new LoginFrame();
        });
        add(logoutButton, gbc);
        
        // Initialize fare display
        updateFare();
        
        // Center the frame on screen
        setLocationRelativeTo(null);
        setVisible(true);
    }
    
    private void updateFare() {
        char pickup = pickupLocationChoice.getSelectedItem().charAt(0);
        char drop = dropLocationChoice.getSelectedItem().charAt(0);
        
        if (pickup == drop) {
            fareLabel.setText("Cannot book for same location");
            return;
        }
        
        int pickupId = locations.stream()
                .filter(l -> l.getName() == pickup)
                .findFirst()
                .get()
                .getId();
        
        int dropId = locations.stream()
                .filter(l -> l.getName() == drop)
                .findFirst()
                .get()
                .getId();
        
        double distance = locationDAO.getDistance(pickupId, dropId);
        double fare = FareCalculator.calculateFare(distance);
        fareLabel.setText(String.format("Estimated Fare: Rs. %.2f", fare));
    }
    
    private void handleBooking() {
        if (pickupLocationChoice.getSelectedItem().equals(dropLocationChoice.getSelectedItem())) {
            messageLabel.setText("Please select different pickup and drop locations");
            return;
        }
        
        char pickup = pickupLocationChoice.getSelectedItem().charAt(0);
        char drop = dropLocationChoice.getSelectedItem().charAt(0);
        
        Location pickupLoc = locations.stream()
                .filter(l -> l.getName() == pickup)
                .findFirst()
                .get();
                
        Location dropLoc = locations.stream()
                .filter(l -> l.getName() == drop)
                .findFirst()
                .get();
        
        double distance = locationDAO.getDistance(pickupLoc.getId(), dropLoc.getId());
        double fare = FareCalculator.calculateFare(distance);
        
        Booking booking = new Booking(
            currentUser.getId(),
            pickupLoc.getId(),
            dropLoc.getId(),
            fare
        );
        
        Booking createdBooking = bookingDAO.createBooking(booking);
        if (createdBooking != null) {
            messageLabel.setForeground(Color.GREEN);
            messageLabel.setText("Booking successful! Please wait for a driver to accept.");
            loadBookingHistory();
        } else {
            messageLabel.setForeground(Color.RED);
            messageLabel.setText("Booking failed. Please try again.");
        }
    }
    
    private void loadBookingHistory() {
        bookingHistory = bookingDAO.getBookingsByCustomerId(currentUser.getId());
        updateHistoryDisplay();
    }
    
    private void updateHistoryDisplay() {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm");
        StringBuilder history = new StringBuilder();
        double totalSpent = 0;
        
        history.append("Your Booking History:\n\n");
        for (Booking booking : bookingHistory) {
            Location pickup = locations.stream()
                    .filter(l -> l.getId() == booking.getPickupLocationId())
                    .findFirst()
                    .get();
                    
            Location drop = locations.stream()
                    .filter(l -> l.getId() == booking.getDropLocationId())
                    .findFirst()
                    .get();
            
            history.append(String.format("Booking ID: %d\n", booking.getId()));
            history.append(String.format("From: %s To: %s\n", pickup, drop));
            history.append(String.format("Status: %s\n", booking.getStatus()));
            history.append(String.format("Fare: Rs. %.2f\n", booking.getFare()));
            history.append(String.format("Booked on: %s\n", 
                sdf.format(booking.getBookingTime())));
            if (booking.getCompletionTime() != null) {
                history.append(String.format("Completed on: %s\n",
                    sdf.format(booking.getCompletionTime())));
            }
            history.append("\n");
            
            if (booking.getStatus() == Booking.BookingStatus.COMPLETED) {
                totalSpent += booking.getFare();
            }
        }
        
        history.append(String.format("\nTotal Money Spent: Rs. %.2f", totalSpent));
        historyArea.setText(history.toString());
    }
}