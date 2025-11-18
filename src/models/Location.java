package models;

public class Location {
    private int id;
    private char name;
    
    public Location(int id, char name) {
        this.id = id;
        this.name = name;
    }
    
    public int getId() {
        return id;
    }
    
    public void setId(int id) {
        this.id = id;
    }
    
    public char getName() {
        return name;
    }
    
    public void setName(char name) {
        this.name = name;
    }
    
    @Override
    public String toString() {
        return String.valueOf(name);
    }
}