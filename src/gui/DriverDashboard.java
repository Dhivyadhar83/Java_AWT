package gui;

import dao.BookingDAO;
import dao.LocationDAO;
import dao.UserDAO;
import models.Booking;
import models.Location;
import models.User;
import utils.UIConstants;
import utils.UIConstants.*;
import java.awt.*;
import java.awt.event.*;
import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Timer;
import java.util.TimerTask;

public class DriverDashboard extends Frame {
    private User currentUser;
    private BookingDAO bookingDAO;
    private LocationDAO locationDAO;
    private UserDAO userDAO;
    private List<Location> locations;
    private List<Booking> pendingBookings;
    private List<Booking> myBookings;
    // Use AWT List components so each booking appears as a selectable row
    private java.awt.List pendingList;
    private java.awt.List myList;
    private Label earningsLabel;
    private Label messageLabel;
    private Timer refreshTimer;
    
    public DriverDashboard(User user) {
        this.currentUser = user;
        this.bookingDAO = new BookingDAO();
        this.locationDAO = new LocationDAO();
        this.userDAO = new UserDAO();
        this.locations = locationDAO.getAllLocations();
        setupUI();
        loadBookings();
        startRefreshTimer();
    }
    
    private void setupUI() {
        setTitle("Driver Dashboard - " + currentUser.getName());
        setSize(1000, 700);
        setLayout(new GridBagLayout());
        setBackground(UIConstants.BACKGROUND_COLOR);
        GridBagConstraints gbc = new GridBagConstraints();
        
        // Add window closing event
        addWindowListener(new WindowAdapter() {
            public void windowClosing(WindowEvent we) {
                stopRefreshTimer();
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
        
        // Earnings for today
        gbc.gridy = 1;
        gbc.insets = new Insets(10, 20, 10, 20);
        earningsLabel = new Label("Today's Earnings: Rs. 0.00");
        earningsLabel.setFont(UIConstants.HEADING_FONT);
        earningsLabel.setForeground(UIConstants.PRIMARY_COLOR);
        add(earningsLabel, gbc);
        
        // Message label
        gbc.gridy = 2;
        messageLabel = new Label("");
        messageLabel.setForeground(Color.RED);
        add(messageLabel, gbc);
        
        // Pending bookings panel
        Panel pendingPanel = new Panel(new BorderLayout());
    pendingPanel.add(new Label("Available Bookings"), BorderLayout.NORTH);

    // Show pending bookings in a selectable list instead of a large text area
    pendingList = new java.awt.List(15, false);
    pendingList.setMultipleMode(false);
    pendingPanel.add(pendingList, BorderLayout.CENTER);
        
        // Accept booking button
        CustomButton acceptButton = new CustomButton("Accept Selected Booking");
        acceptButton.setFont(UIConstants.HEADING_FONT);
        acceptButton.addActionListener(e -> handleAcceptBooking());
        pendingPanel.add(acceptButton, BorderLayout.SOUTH);
        
        // Add pending panel to main frame with styling
        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.gridwidth = 1;
        gbc.weightx = 0.5;
        gbc.fill = GridBagConstraints.BOTH;
        gbc.insets = new Insets(10, 20, 20, 10);
        
        Panel wrapperPanel = new Panel(new BorderLayout()) {
            @Override
            public void paint(Graphics g) {
                Graphics2D g2d = (Graphics2D) g;
                g2d.setColor(Color.WHITE);
                g2d.fillRoundRect(0, 0, getWidth()-1, getHeight()-1, 20, 20);
                super.paint(g);
            }
        };
        wrapperPanel.setBackground(Color.WHITE);
        wrapperPanel.add(pendingPanel);
        add(wrapperPanel, gbc);
        
        // My bookings panel
        Panel myBookingsPanel = new Panel(new BorderLayout());
        myBookingsPanel.add(new Label("My Current and Past Rides"), BorderLayout.NORTH);
        
        myBookingsPanel.add(myList = new java.awt.List(15, false), BorderLayout.CENTER);
        myList.setMultipleMode(false);
        
        // Complete booking button
        CustomButton completeButton = new CustomButton("Complete Selected Booking");
        completeButton.setFont(UIConstants.HEADING_FONT);
        completeButton.addActionListener(e -> handleCompleteBooking());
        myBookingsPanel.add(completeButton, BorderLayout.SOUTH);
        
        // Add my bookings panel to main frame with styling
        gbc.gridx = 1;
        gbc.weightx = 0.5;
        gbc.insets = new Insets(10, 10, 20, 20);
        
        Panel wrapperPanel2 = new Panel(new BorderLayout()) {
            @Override
            public void paint(Graphics g) {
                Graphics2D g2d = (Graphics2D) g;
                g2d.setColor(Color.WHITE);
                g2d.fillRoundRect(0, 0, getWidth()-1, getHeight()-1, 20, 20);
                super.paint(g);
            }
        };
        wrapperPanel2.setBackground(Color.WHITE);
        wrapperPanel2.add(myBookingsPanel);
        add(wrapperPanel2, gbc);
        
        // Logout button
        gbc.gridx = 0;
        gbc.gridy = 4;
        gbc.gridwidth = 2;
        gbc.weightx = 0;
        gbc.insets = new Insets(10, 20, 20, 20);
        CustomButton logoutButton = new CustomButton("Logout");
        logoutButton.setBackground(UIConstants.SECONDARY_COLOR);
        logoutButton.setFont(UIConstants.HEADING_FONT);
        logoutButton.addActionListener(e -> {
            stopRefreshTimer();
            dispose();
            new LoginFrame();
        });
        add(logoutButton, gbc);
        
        // Center the frame on screen
        setLocationRelativeTo(null);
        setVisible(true);
    }
    
    private void startRefreshTimer() {
        refreshTimer = new Timer();
        refreshTimer.scheduleAtFixedRate(new TimerTask() {
            @Override
            public void run() {
                loadBookings();
            }
        }, 5000, 5000); // Refresh every 5 seconds
    }
    
    private void stopRefreshTimer() {
        if (refreshTimer != null) {
            refreshTimer.cancel();
            refreshTimer = null;
        }
    }
    
    private void loadBookings() {
        pendingBookings = bookingDAO.getPendingBookings();
        myBookings = bookingDAO.getBookingsByDriverId(currentUser.getId());
        calculateTodayEarnings();
        updateBookingsDisplay();
    }
    
    private void calculateTodayEarnings() {
        double todayEarnings = myBookings.stream()
            .filter(b -> b.getStatus() == Booking.BookingStatus.COMPLETED)
            .filter(b -> {
                // Check if the booking was completed today
                java.util.Date now = new java.util.Date();
                return b.getCompletionTime() != null && 
                       b.getCompletionTime().getDate() == now.getDate() &&
                       b.getCompletionTime().getMonth() == now.getMonth() &&
                       b.getCompletionTime().getYear() == now.getYear();
            })
            .mapToDouble(Booking::getFare)
            .sum();
        
        earningsLabel.setText(String.format("Today's Earnings: Rs. %.2f", todayEarnings));
    }
    
    private void updateBookingsDisplay() {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm");
        
    // Update pending bookings list
    pendingList.removeAll();
    for (Booking booking : pendingBookings) {
        Location pickup = locations.stream()
            .filter(l -> l.getId() == booking.getPickupLocationId())
            .findFirst()
            .get();

        Location drop = locations.stream()
            .filter(l -> l.getId() == booking.getDropLocationId())
            .findFirst()
            .get();

        User customer = userDAO.getUserById(booking.getCustomerId());

        String item = String.format("ID:%d  From:%s -> %s  Fare:Rs. %.2f  Customer:%s",
            booking.getId(), pickup, drop, booking.getFare(), customer.getName());
        pendingList.add(item);
    }

    // Update my bookings list
    myList.removeAll();
    for (Booking booking : myBookings) {
        Location pickup = locations.stream()
            .filter(l -> l.getId() == booking.getPickupLocationId())
            .findFirst()
            .get();

        Location drop = locations.stream()
            .filter(l -> l.getId() == booking.getDropLocationId())
            .findFirst()
            .get();

        User customer = userDAO.getUserById(booking.getCustomerId());

        String item = String.format("ID:%d  %s  From:%s->%s  Fare:Rs. %.2f",
            booking.getId(), booking.getStatus(), pickup, drop, booking.getFare());
        myList.add(item);
    }
    }
    
    private void handleAcceptBooking() {
        int sel = pendingList.getSelectedIndex();
        if (sel < 0 || sel >= pendingBookings.size()) {
            messageLabel.setForeground(UIConstants.ERROR_COLOR);
            messageLabel.setText("Please select a booking to accept");
            return;
        }

        Booking booking = pendingBookings.get(sel);
        int bookingId = booking.getId();

        if (bookingDAO.updateBookingStatus(bookingId, Booking.BookingStatus.ACCEPTED, currentUser.getId())) {
            messageLabel.setForeground(UIConstants.SUCCESS_COLOR);
            messageLabel.setText("Booking accepted successfully");
            loadBookings();
        } else {
            messageLabel.setForeground(UIConstants.ERROR_COLOR);
            messageLabel.setText("Failed to accept booking");
        }
    }
    
    private void handleCompleteBooking() {
        int sel = myList.getSelectedIndex();
        if (sel < 0 || sel >= myBookings.size()) {
            messageLabel.setForeground(UIConstants.ERROR_COLOR);
            messageLabel.setText("Please select a booking to complete");
            return;
        }

        Booking booking = myBookings.get(sel);
        int bookingId = booking.getId();

        if (booking == null || booking.getStatus() != Booking.BookingStatus.ACCEPTED) {
            messageLabel.setForeground(UIConstants.ERROR_COLOR);
            messageLabel.setText("Can only complete bookings that are in ACCEPTED state");
            return;
        }

        if (bookingDAO.updateBookingStatus(bookingId, Booking.BookingStatus.COMPLETED, currentUser.getId())) {
            messageLabel.setForeground(UIConstants.SUCCESS_COLOR);
            messageLabel.setText("Booking completed successfully");
            loadBookings();
        } else {
            messageLabel.setForeground(UIConstants.ERROR_COLOR);
            messageLabel.setText("Failed to complete booking");
        }
    }
    
    private int extractBookingId(String text) {
        try {
            int start = text.indexOf("Booking ID: ") + 11;
            int end = text.indexOf("\n", start);
            return Integer.parseInt(text.substring(start, end).trim());
        } catch (Exception e) {
            return -1;
        }
    }
}