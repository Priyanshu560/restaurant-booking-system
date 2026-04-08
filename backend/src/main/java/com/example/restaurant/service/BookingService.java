package com.example.restaurant.service;

import com.example.restaurant.model.Booking;
import com.example.restaurant.model.BookingRequest;
import com.example.restaurant.model.WaitlistEntry;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class BookingService {

    private static final int TOTAL_SEATS = 20;
    private final List<Booking> bookings = new ArrayList<>();
    private final List<WaitlistEntry> waitlist = new ArrayList<>();

    // FEATURE 1: Multi-slot booking with per-slot seat pool
    public Map<String, Object> book(BookingRequest req) {
        Set<Integer> booked = getBookedSeats(req.getDate(), req.getTimeSlot());
        List<Integer> available = new ArrayList<>();
        for (int i = 1; i <= TOTAL_SEATS; i++) {
            if (!booked.contains(i)) available.add(i);
        }
        Map<String, Object> response = new HashMap<>();

        if (available.size() < req.getSeats()) {
            // FEATURE 4: Auto-waitlist when full
            WaitlistEntry entry = new WaitlistEntry();
            entry.setId(generateId());
            entry.setName(req.getName());
            entry.setEmail(req.getEmail());
            entry.setPhone(req.getPhone());
            entry.setDate(req.getDate());
            entry.setTimeSlot(req.getTimeSlot());
            entry.setTableType(req.getTableType());
            entry.setSeats(req.getSeats());
            entry.setSpecialRequests(req.getSpecialRequests());
            entry.setCreatedAt(LocalDateTime.now());
            long pos = waitlist.stream()
                .filter(w -> w.getDate().equals(req.getDate()) && w.getTimeSlot().equals(req.getTimeSlot()))
                .count() + 1;
            entry.setPosition((int) pos);
            waitlist.add(entry);

            response.put("success", false);
            response.put("waitlisted", true);
            response.put("waitlistId", entry.getId());
            response.put("position", pos);
            response.put("message", "Seats unavailable! Added to waitlist at position #" + pos);
            return response;
        }

        Collections.shuffle(available);
        List<Integer> allocated = new ArrayList<>(available.subList(0, req.getSeats()));
        Collections.sort(allocated);

        String id = generateId();
        // FEATURE 2: Table type and contact info stored
        Booking b = new Booking(id, req.getName(), req.getEmail(), req.getPhone(),
            req.getDate(), req.getTimeSlot(), req.getTableType(),
            req.getSeats(), allocated, req.getSpecialRequests());
        bookings.add(b);

        response.put("success", true);
        response.put("message", "Table booked successfully! 🎉");
        response.put("bookingId", id);
        response.put("allocatedSeats", allocated);
        response.put("timeSlot", req.getTimeSlot());
        response.put("tableType", req.getTableType());
        return response;
    }

    // FEATURE 3: Cancellation with seat release + waitlist promotion
    public Map<String, Object> cancel(String id) {
        Map<String, Object> response = new HashMap<>();
        Optional<Booking> opt = bookings.stream()
            .filter(b -> b.getId().equals(id) && "CONFIRMED".equals(b.getStatus()))
            .findFirst();
        if (opt.isEmpty()) {
            response.put("success", false);
            response.put("message", "Booking not found or already cancelled");
            return response;
        }
        Booking b = opt.get();
        b.setStatus("CANCELLED");
        promoteWaitlist(b.getDate(), b.getTimeSlot());
        response.put("success", true);
        response.put("message", "Booking cancelled successfully");
        return response;
    }

    private void promoteWaitlist(String date, String timeSlot) {
        List<WaitlistEntry> slotWait = waitlist.stream()
            .filter(w -> w.getDate().equals(date) && w.getTimeSlot().equals(timeSlot))
            .sorted(Comparator.comparingInt(WaitlistEntry::getPosition))
            .collect(Collectors.toList());

        for (WaitlistEntry entry : slotWait) {
            Set<Integer> booked = getBookedSeats(date, timeSlot);
            List<Integer> available = new ArrayList<>();
            for (int i = 1; i <= TOTAL_SEATS; i++) {
                if (!booked.contains(i)) available.add(i);
            }
            if (available.size() >= entry.getSeats()) {
                Collections.sort(available);
                List<Integer> allocated = new ArrayList<>(available.subList(0, entry.getSeats()));
                Booking promoted = new Booking(generateId(), entry.getName(), entry.getEmail(),
                    entry.getPhone(), entry.getDate(), entry.getTimeSlot(), entry.getTableType(),
                    entry.getSeats(), allocated, entry.getSpecialRequests());
                bookings.add(promoted);
                waitlist.remove(entry);
                break;
            }
        }
    }

    private Set<Integer> getBookedSeats(String date, String timeSlot) {
        Set<Integer> result = new HashSet<>();
        bookings.stream()
            .filter(b -> b.getDate().equals(date) && b.getTimeSlot().equals(timeSlot)
                && "CONFIRMED".equals(b.getStatus()))
            .forEach(b -> result.addAll(b.getSeatNumbers()));
        return result;
    }

    public Map<String, Object> getSlotStatus(String date, String timeSlot) {
        Set<Integer> booked = getBookedSeats(date, timeSlot);
        List<Booking> slotBookings = bookings.stream()
            .filter(b -> b.getDate().equals(date) && b.getTimeSlot().equals(timeSlot)
                && "CONFIRMED".equals(b.getStatus()))
            .collect(Collectors.toList());
        Map<String, Object> result = new HashMap<>();
        result.put("totalSeats", TOTAL_SEATS);
        result.put("bookedSeats", booked.size());
        result.put("availableSeats", TOTAL_SEATS - booked.size());
        result.put("bookings", slotBookings);
        return result;
    }

    // FEATURE 5: Search and filter
    public List<Booking> getAllBookings(String name, String date, String status, String timeSlot) {
        return bookings.stream()
            .filter(b -> name == null || name.isEmpty()
                || b.getName().toLowerCase().contains(name.toLowerCase()))
            .filter(b -> date == null || date.isEmpty() || b.getDate().equals(date))
            .filter(b -> status == null || status.isEmpty() || b.getStatus().equals(status))
            .filter(b -> timeSlot == null || timeSlot.isEmpty() || b.getTimeSlot().equals(timeSlot))
            .sorted(Comparator.comparing(Booking::getCreatedAt).reversed())
            .collect(Collectors.toList());
    }

    public List<WaitlistEntry> getWaitlist() {
        return Collections.unmodifiableList(waitlist);
    }

    public Map<String, Object> removeFromWaitlist(String id) {
        Map<String, Object> response = new HashMap<>();
        boolean removed = waitlist.removeIf(w -> w.getId().equals(id));
        response.put("success", removed);
        response.put("message", removed ? "Removed from waitlist" : "Entry not found");
        return response;
    }

    // Admin stats for dashboard
    public Map<String, Object> getStats() {
        long confirmed = bookings.stream().filter(b -> "CONFIRMED".equals(b.getStatus())).count();
        long cancelled = bookings.stream().filter(b -> "CANCELLED".equals(b.getStatus())).count();
        int totalSeatsBooked = bookings.stream()
            .filter(b -> "CONFIRMED".equals(b.getStatus()))
            .mapToInt(Booking::getSeats).sum();

        Map<String, Long> slotBreakdown = bookings.stream()
            .filter(b -> "CONFIRMED".equals(b.getStatus()))
            .collect(Collectors.groupingBy(Booking::getTimeSlot, Collectors.counting()));

        Map<String, Long> typeBreakdown = bookings.stream()
            .filter(b -> "CONFIRMED".equals(b.getStatus()))
            .collect(Collectors.groupingBy(Booking::getTableType, Collectors.counting()));

        // Bookings per date
        Map<String, Long> dateBreakdown = bookings.stream()
            .filter(b -> "CONFIRMED".equals(b.getStatus()))
            .collect(Collectors.groupingBy(Booking::getDate, Collectors.counting()));

        Map<String, Object> stats = new HashMap<>();
        stats.put("totalBookings", bookings.size());
        stats.put("confirmedBookings", confirmed);
        stats.put("cancelledBookings", cancelled);
        stats.put("waitlistedCount", waitlist.size());
        stats.put("totalSeatsBooked", totalSeatsBooked);
        stats.put("totalSeats", TOTAL_SEATS);
        stats.put("slotBreakdown", slotBreakdown);
        stats.put("tableTypeBreakdown", typeBreakdown);
        stats.put("dateBreakdown", dateBreakdown);
        return stats;
    }

    private String generateId() {
        return UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }
}
