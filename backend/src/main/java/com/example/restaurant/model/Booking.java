package com.example.restaurant.model;

import java.time.LocalDateTime;
import java.util.List;

public class Booking {
    private String id;
    private String name;
    private String email;
    private String phone;
    private String date;
    private String timeSlot;
    private String tableType;
    private int seats;
    private List<Integer> seatNumbers;
    private String specialRequests;
    private String status;
    private LocalDateTime createdAt;

    public Booking() {}

    public Booking(String id, String name, String email, String phone, String date,
                   String timeSlot, String tableType, int seats, List<Integer> seatNumbers,
                   String specialRequests) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.date = date;
        this.timeSlot = timeSlot;
        this.tableType = tableType;
        this.seats = seats;
        this.seatNumbers = seatNumbers;
        this.specialRequests = specialRequests;
        this.status = "CONFIRMED";
        this.createdAt = LocalDateTime.now();
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }
    public String getTimeSlot() { return timeSlot; }
    public void setTimeSlot(String timeSlot) { this.timeSlot = timeSlot; }
    public String getTableType() { return tableType; }
    public void setTableType(String tableType) { this.tableType = tableType; }
    public int getSeats() { return seats; }
    public void setSeats(int seats) { this.seats = seats; }
    public List<Integer> getSeatNumbers() { return seatNumbers; }
    public void setSeatNumbers(List<Integer> seatNumbers) { this.seatNumbers = seatNumbers; }
    public String getSpecialRequests() { return specialRequests; }
    public void setSpecialRequests(String specialRequests) { this.specialRequests = specialRequests; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
