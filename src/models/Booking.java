package models;

import java.sql.Timestamp;

public class Booking {
    private int id;
    private int customerId;
    private Integer driverId;  // Nullable
    private int pickupLocationId;
    private int dropLocationId;
    private BookingStatus status;
    private double fare;
    private Timestamp bookingTime;
    private Timestamp completionTime;
    
    public enum BookingStatus {
        PENDING,
        ACCEPTED,
        COMPLETED,
        CANCELLED
    }
    
    // Constructor for new booking
    public Booking(int customerId, int pickupLocationId, int dropLocationId, double fare) {
        this.customerId = customerId;
        this.pickupLocationId = pickupLocationId;
        this.dropLocationId = dropLocationId;
        this.fare = fare;
        this.status = BookingStatus.PENDING;
        this.bookingTime = new Timestamp(System.currentTimeMillis());
    }
    
    // Constructor for existing booking
    public Booking(int id, int customerId, Integer driverId, int pickupLocationId, 
                  int dropLocationId, BookingStatus status, double fare, 
                  Timestamp bookingTime, Timestamp completionTime) {
        this.id = id;
        this.customerId = customerId;
        this.driverId = driverId;
        this.pickupLocationId = pickupLocationId;
        this.dropLocationId = dropLocationId;
        this.status = status;
        this.fare = fare;
        this.bookingTime = bookingTime;
        this.completionTime = completionTime;
    }
    
    // Getters and Setters
    public int getId() {
        return id;
    }
    
    public void setId(int id) {
        this.id = id;
    }
    
    public int getCustomerId() {
        return customerId;
    }
    
    public void setCustomerId(int customerId) {
        this.customerId = customerId;
    }
    
    public Integer getDriverId() {
        return driverId;
    }
    
    public void setDriverId(Integer driverId) {
        this.driverId = driverId;
    }
    
    public int getPickupLocationId() {
        return pickupLocationId;
    }
    
    public void setPickupLocationId(int pickupLocationId) {
        this.pickupLocationId = pickupLocationId;
    }
    
    public int getDropLocationId() {
        return dropLocationId;
    }
    
    public void setDropLocationId(int dropLocationId) {
        this.dropLocationId = dropLocationId;
    }
    
    public BookingStatus getStatus() {
        return status;
    }
    
    public void setStatus(BookingStatus status) {
        this.status = status;
    }
    
    public double getFare() {
        return fare;
    }
    
    public void setFare(double fare) {
        this.fare = fare;
    }
    
    public Timestamp getBookingTime() {
        return bookingTime;
    }
    
    public void setBookingTime(Timestamp bookingTime) {
        this.bookingTime = bookingTime;
    }
    
    public Timestamp getCompletionTime() {
        return completionTime;
    }
    
    public void setCompletionTime(Timestamp completionTime) {
        this.completionTime = completionTime;
    }
}