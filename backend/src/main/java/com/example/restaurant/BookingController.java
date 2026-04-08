package com.example.restaurant;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.restaurant.model.Booking;
import com.example.restaurant.model.BookingRequest;
import com.example.restaurant.model.WaitlistEntry;
import com.example.restaurant.service.BookingService;

@RestController
@CrossOrigin
@RequestMapping("/api")
public class BookingController {

    @Autowired
    private BookingService bookingService;

    @PostMapping("/book")
    public Map<String, Object> bookTable(@RequestBody BookingRequest req) {
        return bookingService.book(req);
    }

    @DeleteMapping("/book/{id}")
    public Map<String, Object> cancelBooking(@PathVariable String id) {
        return bookingService.cancel(id);
    }

    @GetMapping("/status")
    public Map<String, Object> getSlotStatus(@RequestParam String date, @RequestParam String timeSlot) {
        return bookingService.getSlotStatus(date, timeSlot);
    }

    @GetMapping("/bookings")
    public List<Booking> searchBookings(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String date,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String timeSlot) {
        return bookingService.getAllBookings(name, date, status, timeSlot);
    }

    @GetMapping("/waitlist")
    public List<WaitlistEntry> getWaitlist() {
        return bookingService.getWaitlist();
    }

    @DeleteMapping("/waitlist/{id}")
    public Map<String, Object> removeFromWaitlist(@PathVariable String id) {
        return bookingService.removeFromWaitlist(id);
    }

    @GetMapping("/admin/stats")
    public Map<String, Object> getStats() {
        return bookingService.getStats();
    }
}