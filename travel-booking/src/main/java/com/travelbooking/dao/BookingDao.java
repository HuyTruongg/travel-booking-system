package com.travelbooking.dao;

import java.math.BigDecimal;
import java.sql.Statement;
import java.util.List;
import java.util.Map;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.stereotype.Repository;
import com.travelbooking.model.BookingForm;

/**
 * Data access for bookings: the Booking table and its two link tables,
 * Flight_Booking and Hotel_Booking.
 *
 * All SQL runs through Spring's JdbcTemplate, which uses the JDBC driver
 * (MySQL Connector/J) underneath. Every value is passed as a ? parameter,
 * so user input never becomes part of the SQL text (prevents SQL injection).
 *
 * Methods that change several tables (create, modify, cancel) are called from
 * BookingService inside one @Transactional method, so all of their statements
 * commit together or are rolled back together if any of them fails.
 */
@Repository
public class BookingDao {
    private final JdbcTemplate jdbc;
    public BookingDao(JdbcTemplate jdbc) { this.jdbc = jdbc; }

    // List every booking with the customer's full name, newest booking first.
    public List<Map<String, Object>> findAll() {
        return jdbc.queryForList("""
            SELECT b.*, CONCAT(c.first_name, ' ', c.last_name) AS customer_name
            FROM Booking b JOIN Customer c ON c.customer_id=b.customer_id
            ORDER BY b.booking_id DESC
            """);
    }

    // Find one booking by its ID. When lock is true, "FOR UPDATE" locks the row until the
    // transaction ends, so two requests cannot modify or cancel the same booking at once.
    public Map<String, Object> find(int id, boolean lock) {
        var rows = jdbc.queryForList("SELECT * FROM Booking WHERE booking_id=?" + (lock ? " FOR UPDATE" : ""), id);
        if (rows.isEmpty()) throw new IllegalArgumentException("Booking not found.");
        return rows.get(0);
    }

    // Customer ID and full name, used to fill the customer drop-down on the booking form.
    public List<Map<String, Object>> customers() {
        return jdbc.queryForList("SELECT customer_id, CONCAT(first_name,' ',last_name) AS name FROM Customer ORDER BY first_name");
    }

    // All flights in departure order, used for the flight drop-down on the booking form.
    public List<Map<String, Object>> flights() {
        return jdbc.queryForList("SELECT * FROM Flight ORDER BY departure_time");
    }

    // All rooms with their hotel name and city (Room JOIN Hotel), for the room drop-down.
    public List<Map<String, Object>> rooms() {
        return jdbc.queryForList("SELECT r.*, h.hotel_name, h.city FROM Room r JOIN Hotel h ON h.hotel_id=r.hotel_id ORDER BY h.hotel_name, r.room_number");
    }

    // The flights reserved in one booking, joined with Flight for the flight number and route.
    public List<Map<String, Object>> bookedFlights(int id) {
        return jdbc.queryForList("SELECT fb.*, f.flight_number, f.departure_city, f.arrival_city FROM Flight_Booking fb JOIN Flight f ON f.flight_id=fb.flight_id WHERE fb.booking_id=? ORDER BY fb.flight_id", id);
    }

    // The rooms reserved in one booking, joined with Room and Hotel for the room number and hotel name.
    public List<Map<String, Object>> bookedRooms(int id) {
        return jdbc.queryForList("SELECT hb.*, r.room_number, h.hotel_name FROM Hotel_Booking hb JOIN Room r ON r.room_id=hb.room_id JOIN Hotel h ON h.hotel_id=r.hotel_id WHERE hb.booking_id=? ORDER BY hb.room_id", id);
    }

    // Read a flight and lock its row ("FOR UPDATE") until the transaction ends.
    // This stops two customers from taking the last seats at the same time.
    public Map<String, Object> lockFlight(int id) {
        var rows = jdbc.queryForList("SELECT * FROM Flight WHERE flight_id=? FOR UPDATE", id);
        if (rows.isEmpty()) throw new IllegalArgumentException("Choose an existing flight.");
        return rows.get(0);
    }

    // Read a room and lock its row until the transaction ends, so the same room
    // cannot be booked twice for overlapping dates by two requests at once.
    public Map<String, Object> lockRoom(int id) {
        var rows = jdbc.queryForList("SELECT * FROM Room WHERE room_id=? FOR UPDATE", id);
        if (rows.isEmpty()) throw new IllegalArgumentException("Choose an existing room.");
        return rows.get(0);
    }

    // True if the room already has an active (not cancelled) booking whose dates overlap
    // the requested stay. Two stays overlap when each starts before the other ends:
    //   existing check-in < new check-out  AND  existing check-out > new check-in.
    // bookingId is excluded so that modifying a booking does not conflict with itself.
    public boolean roomOverlaps(int roomId, int bookingId, BookingForm f) {
        return jdbc.queryForObject("""
            SELECT COUNT(*) FROM Hotel_Booking hb JOIN Booking b ON b.booking_id=hb.booking_id
            WHERE hb.room_id=? AND hb.booking_id<>? AND b.booking_status<>'Cancelled'
              AND hb.check_in_date<? AND hb.check_out_date>?
            """, Integer.class, roomId, bookingId, f.checkOut, f.checkIn) > 0;
    }

    // True if a customer with this ID exists.
    public boolean customerExists(int id) {
        return jdbc.queryForObject("SELECT COUNT(*) FROM Customer WHERE customer_id=?", Integer.class, id) == 1;
    }

    // INSERT a new booking with status 'Pending' and today's date.
    // Uses a JDBC PreparedStatement with RETURN_GENERATED_KEYS to get back
    // the booking_id that MySQL created with AUTO_INCREMENT.
    public int insert(BookingForm f, BigDecimal total) {
        var keys = new GeneratedKeyHolder();
        jdbc.update(conn -> {
            var ps = conn.prepareStatement("INSERT INTO Booking(customer_id,booking_date,booking_status,total_amount) VALUES (?,CURRENT_DATE,'Pending',?)", Statement.RETURN_GENERATED_KEYS);
            ps.setInt(1, f.customerId);
            ps.setBigDecimal(2, total);
            return ps;
        }, keys);
        return keys.getKey().intValue();
    }

    // UPDATE the customer and recalculated total of an existing booking.
    public void update(int id, BookingForm f, BigDecimal total) {
        jdbc.update("UPDATE Booking SET customer_id=?,total_amount=? WHERE booking_id=?", f.customerId, total, id);
    }

    // UPDATE a booking's status ('Pending', 'Confirmed' or 'Cancelled').
    public void status(int id, String status) {
        jdbc.update("UPDATE Booking SET booking_status=? WHERE booking_id=?", status, id);
    }

    // Change a flight's free seats by delta: negative when seats are booked,
    // positive when a booking is cancelled or changed and seats are given back.
    // The CHECK (available_seats >= 0) constraint in the schema rejects overbooking.
    public void adjustSeats(int flightId, int delta) {
        jdbc.update("UPDATE Flight SET available_seats=available_seats+? WHERE flight_id=?", delta, flightId);
    }

    // INSERT what the booking reserves: a Flight_Booking row (and take the seats away
    // from the flight) and/or a Hotel_Booking row. Flight and room are both optional.
    public void insertItems(int id, BookingForm f) {
        if (f.flightId != null) {
            jdbc.update("INSERT INTO Flight_Booking VALUES (?,?,?,?)", id, f.flightId, f.passengers, f.seatClass);
            adjustSeats(f.flightId, -f.passengers);
        }
        if (f.roomId != null) jdbc.update("INSERT INTO Hotel_Booking VALUES (?,?,?,?,?)", id, f.roomId, f.checkIn, f.checkOut, f.guests);
    }

    // DELETE everything a booking reserves. Used when modifying a booking:
    // the old flight and room rows are removed, then insertItems adds the new ones.
    public void removeItems(int id) {
        jdbc.update("DELETE FROM Flight_Booking WHERE booking_id=?", id);
        jdbc.update("DELETE FROM Hotel_Booking WHERE booking_id=?", id);
    }
}