package com.evlocator.model;

/**
 * Represents a system user (EV User, EV Station Operator, or Admin).
 */
public class User {
    public enum Role {
        EV_USER,
        OPERATOR,
        STATION_OPERATOR,
        ADMIN
    }

    private String username;
    private String password;
    private Role role;
    private double soc; // State of Charge in % (0.0 - 100.0)
    private double latitude;
    private double longitude;

    public User() {
        this.role = Role.EV_USER;
        this.soc = 25.0; // Default low SOC for testing booking
        this.latitude = 18.4607; // Pune default
        this.longitude = 73.8901;
    }

    public User(String username, String password, Role role) {
        this();
        this.username = username;
        this.password = password;
        this.role = role;
    }

    public String getPasswordHash() { return password; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public Role getRole() { return role; }
    public void setRole(Role role) { this.role = role; }

    public double getSoc() { return soc; }
    public void setSoc(double soc) { this.soc = Math.max(0.0, Math.min(100.0, soc)); }

    public double getLatitude() { return latitude; }
    public void setLatitude(double latitude) { this.latitude = latitude; }

    public double getLongitude() { return longitude; }
    public void setLongitude(double longitude) { this.longitude = longitude; }
}
