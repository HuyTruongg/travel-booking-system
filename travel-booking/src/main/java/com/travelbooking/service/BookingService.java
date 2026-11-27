package com.travelbooking.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.travelbooking.dao.BookingDao;
import com.travelbooking.dao.PaymentDao;
import com.travelbooking.model.BookingForm;

@Service
public class BookingService {
    public static final List<String> METHODS = List.of("Credit Card", "Debit Card", "PayPal", "Bank Transfer");
    private final BookingDao bookings;
    private final PaymentDao payments;
    public BookingService(BookingDao bookings, PaymentDao payments) { this.bookings=bookings; this.payments=payments; }

    @Transactional
    public int create(BookingForm f) {
        BigDecimal total = validateAndPrice(f, 0);
        int id = bookings.insert(f, total);
        bookings.insertItems(id, f);
        return id;
    }
    @Transactional
    public void modify(int id, BookingForm f) {
        var booking = bookings.find(id, true);
        if (!"Pending".equals(booking.get("booking_status")) || payments.hasCompleted(id))
            throw new IllegalArgumentException("Only unpaid, pending bookings can be edited.");
        var oldFlights = bookings.bookedFlights(id);
        var oldRooms = bookings.bookedRooms(id);
        if (oldFlights.size()>1 || oldRooms.size()>1)
            throw new IllegalArgumentException("This booking has multiple flights or rooms. This simple editor supports one of each.");
        // Lock old/new flights in a stable order. The transaction rolls back released seats on validation errors.
        var flightIds = new java.util.TreeSet<Integer>();
        for (var item : oldFlights) flightIds.add(((Number)item.get("flight_id")).intValue());
        if (f.flightId != null) flightIds.add(f.flightId);
        for (int flightId : flightIds) bookings.lockFlight(flightId);
        releaseSeats(id);
        BigDecimal total = validateAndPrice(f, id);
        bookings.removeItems(id);
        bookings.update(id, f, total);
        bookings.insertItems(id, f);
    }
    @Transactional
    public void cancel(int id) {
        var booking = bookings.find(id, true);
        if ("Cancelled".equals(booking.get("booking_status")))
            throw new IllegalArgumentException("This booking is already cancelled.");
        releaseSeats(id);
        payments.refund(id);
        bookings.status(id, "Cancelled");
    }
    @Transactional
    public void pay(int id, String method) {
        var booking = bookings.find(id, true);
        if (!"Pending".equals(booking.get("booking_status")) || payments.hasCompleted(id))
            throw new IllegalArgumentException("Only unpaid, pending bookings can be paid.");
        if (!METHODS.contains(method)) throw new IllegalArgumentException("Choose a valid payment method.");
        BigDecimal total = (BigDecimal)booking.get("total_amount");
        if (total.signum()<=0) throw new IllegalArgumentException("Booking total must be greater than zero.");
        payments.record(id, total, method);
        bookings.status(id, "Confirmed");
    }
    private void releaseSeats(int id) {
        for (var item : bookings.bookedFlights(id)) {
            int flightId = ((Number)item.get("flight_id")).intValue();
            bookings.lockFlight(flightId);
            bookings.adjustSeats(flightId, ((Number)item.get("num_passengers")).intValue());
        }
    }
    private BigDecimal validateAndPrice(BookingForm f, int id) {
        if (f.customerId == null || !bookings.customerExists(f.customerId)) throw new IllegalArgumentException("Choose an existing customer.");
        if (f.flightId == null && f.roomId == null) throw new IllegalArgumentException("Choose a flight, a room, or both.");
        BigDecimal total = BigDecimal.ZERO;
        if (f.flightId != null) {
            if (f.passengers<1 || !Set.of("Economy","Business","First").contains(f.seatClass))
                throw new IllegalArgumentException("Enter at least one passenger and choose a seat class.");
            var flight = bookings.lockFlight(f.flightId);
            var departure = flight.get("departure_time");
            var departureTime = departure instanceof java.sql.Timestamp ts ? ts.toLocalDateTime() : (java.time.LocalDateTime) departure;
            if (departureTime.isBefore(java.time.LocalDateTime.now()))
                throw new IllegalArgumentException("Choose a flight that has not departed.");
            if (((Number)flight.get("available_seats")).intValue()<f.passengers) throw new IllegalArgumentException("Not enough seats available.");
            int factor = switch(f.seatClass) { case "Business" -> 2; case "First" -> 3; default -> 1; };
            total = total.add(((BigDecimal)flight.get("base_price")).multiply(BigDecimal.valueOf((long)f.passengers*factor)));
        }
        if (f.roomId != null) {
            if (f.checkIn==null || f.checkOut==null || f.checkIn.isBefore(LocalDate.now()) || !f.checkOut.isAfter(f.checkIn))
                throw new IllegalArgumentException("Choose a check-in date today or later, and a later check-out date.");
            var room = bookings.lockRoom(f.roomId);
            if (f.guests<1 || f.guests>((Number)room.get("max_guests")).intValue()) throw new IllegalArgumentException("Guest count exceeds the room capacity or is less than one.");
            if (bookings.roomOverlaps(f.roomId, id, f)) throw new IllegalArgumentException("That room is already booked for those dates.");
            total = total.add(((BigDecimal)room.get("price_per_night")).multiply(BigDecimal.valueOf(ChronoUnit.DAYS.between(f.checkIn,f.checkOut))));
        }
        if (total.compareTo(new BigDecimal("99999999.99"))>0) throw new IllegalArgumentException("Booking total is too large.");
        return total;
    }
}
