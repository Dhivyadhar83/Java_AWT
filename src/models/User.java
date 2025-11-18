package models;

public class User {
    private int id;
    private String username;
    private String password;
    private UserRole role;
    private String name;
    private String phone;
    
    public enum UserRole {
        CUSTOMER,
        DRIVER,
        ADMIN
    }
    
    // Constructor
    public User(int id, String username, String password, UserRole role, String name, String phone) {
        this.id = id;
        this.username = username;
        this.password = password;
        this.role = role;
        this.name = name;
        this.phone = phone;
    }
    
    // Constructor without id for new users
    public User(String username, String password, UserRole role, String name, String phone) {
        this(-1, username, password, role, name, phone);
    }
    
    // Getters and Setters
    public int getId() {
        return id;
    }
    
    public void setId(int id) {
        this.id = id;
    }
    
    public String getUsername() {
        return username;
    }
    
    public void setUsername(String username) {
        this.username = username;
    }
    
    public String getPassword() {
        return password;
    }
    
    public void setPassword(String password) {
        this.password = password;
    }
    
    public UserRole getRole() {
        return role;
    }
    
    public void setRole(UserRole role) {
        this.role = role;
    }
    
    public String getName() {
        return name;
    }
    
    public void setName(String name) {
        this.name = name;
    }
    
    public String getPhone() {
        return phone;
    }
    
    public void setPhone(String phone) {
        this.phone = phone;
    }
    
    @Override
    public String toString() {
        return name + " (" + username + ")";
    }
}