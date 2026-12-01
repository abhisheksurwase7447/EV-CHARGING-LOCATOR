package com.evlocator.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Represents a charging slot booking and payment transaction.
 */
public class Booking {
    public enum Status {
        BOOKED,
        COMPLETED,
        CANCELLED
    }

    public enum PaymentStatus {
        PENDING,
        PAID
    }

    private String bookingId;
    private String username;
    private String stationId;
    private String stationName;
    private String slotTime;
    private double kwhAmount;
    private double totalCost;
    private Status status;
    private PaymentStatus paymentStatus;
    private String createdAt;

    public Booking() {
        this.status = Status.BOOKED;
        this.paymentStatus = PaymentStatus.PENDING;
        this.createdAt = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
    }

    public Booking(String bookingId, String username, String stationId, String stationName,
                   String slotTime, double kwhAmount, double totalCost) {
        this();
        this.bookingId = bookingId;
        this.username = username;
        this.stationId = stationId;
        this.stationName = stationName;
        this.slotTime = slotTime;
        this.kwhAmount = kwhAmount;
        this.totalCost = totalCost;
    }

    public String getBookingId() { return bookingId; }
    public void setBookingId(String bookingId) { this.bookingId = bookingId; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getStationId() { return stationId; }
    public void setStationId(String stationId) { this.stationId = stationId; }

    public String getStationName() { return stationName; }
    public void setStationName(String stationName) { this.stationName = stationName; }

    public String getSlotTime() { return slotTime; }
    public void setSlotTime(String slotTime) { this.slotTime = slotTime; }

    public double getKwhAmount() { return kwhAmount; }
    public void setKwhAmount(double kwhAmount) { this.kwhAmount = kwhAmount; }

    public double getTotalCost() { return totalCost; }
    public void setTotalCost(double totalCost) { this.totalCost = totalCost; }

    public Status getStatus() { return status; }
    public void setStatus(Status status) { this.status = status; }

    public PaymentStatus getPaymentStatus() { return paymentStatus; }
    public void setPaymentStatus(PaymentStatus paymentStatus) { this.paymentStatus = paymentStatus; }

    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }
}
