package com.travelbooking.dao;

import java.math.BigDecimal;
import java.sql.Statement;
import java.util.List;
import java.util.Map;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.stereotype.Repository;
import com.travelbooking.model.BookingForm;

@Repository
public class BookingDao {
    private final JdbcTemplate jdbc;
    public BookingDao(JdbcTemplate jdbc) { this.jdbc = jdbc; }

    public List<Map<String, Object>> findAll() {
        return jdbc.queryForList("""
            SELECT b.*, CONCAT(c.first_name, ' ', c.last_name) AS customer_name
            FROM Booking b JOIN Customer c ON c.customer_id=b.customer_id
            ORDER BY b.booking_id DESC
            """);
    }
    public Map<String, Object> find(int id, boolean lock) {
        var rows = jdbc.queryForList("SELECT * FROM Booking WHERE booking_id=?" + (lock ? " FOR UPDATE" : ""), id);
        if (rows.isEmpty()) throw new IllegalArgumentException("Booking not found.");
        return rows.getFirst();
    }
    public List<Map<String, Object>> customers() {
        return jdbc.queryForList("SELECT customer_id, CONCAT(first_name,' ',last_name) AS name FROM Customer ORDER BY first_name");
    }
    public List<Map<String, Object>> flights() {
        return jdbc.queryForList("SELECT * FROM Flight ORDER BY departure_time");
    }
    public List<Map<String, Object>> rooms() {
        return jdbc.queryForList("SELECT r.*, h.hotel_name, h.city FROM Room r JOIN Hotel h ON h.hotel_id=r.hotel_id ORDER BY h.hotel_name, r.room_number");
    }
    public List<Map<String, Object>> bookedFlights(int id) {
        return jdbc.queryForList("SELECT fb.*, f.flight_number, f.departure_city, f.arrival_city FROM Flight_Booking fb JOIN Flight f ON f.flight_id=fb.flight_id WHERE fb.booking_id=? ORDER BY fb.flight_id", id);
    }
    public List<Map<String, Object>> bookedRooms(int id) {
        return jdbc.queryForList("SELECT hb.*, r.room_number, h.hotel_name FROM Hotel_Booking hb JOIN Room r ON r.room_id=hb.room_id JOIN Hotel h ON h.hotel_id=r.hotel_id WHERE hb.booking_id=? ORDER BY hb.room_id", id);
    }
    public Map<String, Object> lockFlight(int id) {
        var rows = jdbc.queryForList("SELECT * FROM Flight WHERE flight_id=? FOR UPDATE", id);
        if (rows.isEmpty()) throw new IllegalArgumentException("Choose an existing flight.");
        return rows.getFirst();
    }
    public Map<String, Object> lockRoom(int id) {
        var rows = jdbc.queryForList("SELECT * FROM Room WHERE room_id=? FOR UPDATE", id);
        if (rows.isEmpty()) throw new IllegalArgumentException("Choose an existing room.");
        return rows.getFirst();
    }
    public boolean roomOverlaps(int roomId, int bookingId, BookingForm f) {
        return jdbc.queryForObject("""
            SELECT COUNT(*) FROM Hotel_Booking hb JOIN Booking b ON b.booking_id=hb.booking_id
            WHERE hb.room_id=? AND hb.booking_id<>? AND b.booking_status<>'Cancelled'
              AND hb.check_in_date<? AND hb.check_out_date>?
            """, Integer.class, roomId, bookingId, f.checkOut, f.checkIn) > 0;
    }
    public boolean customerExists(int id) {
        return jdbc.queryForObject("SELECT COUNT(*) FROM Customer WHERE customer_id=?", Integer.class, id) == 1;
    }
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
    public void update(int id, BookingForm f, BigDecimal total) {
        jdbc.update("UPDATE Booking SET customer_id=?,total_amount=? WHERE booking_id=?", f.customerId, total, id);
    }
    public void status(int id, String status) {
        jdbc.update("UPDATE Booking SET booking_status=? WHERE booking_id=?", status, id);
    }
    public void adjustSeats(int flightId, int delta) {
        jdbc.update("UPDATE Flight SET available_seats=available_seats+? WHERE flight_id=?", delta, flightId);
    }
    public void insertItems(int id, BookingForm f) {
        if (f.flightId != null) {
            jdbc.update("INSERT INTO Flight_Booking VALUES (?,?,?,?)", id, f.flightId, f.passengers, f.seatClass);
            adjustSeats(f.flightId, -f.passengers);
        }
        if (f.roomId != null) jdbc.update("INSERT INTO Hotel_Booking VALUES (?,?,?,?,?)", id, f.roomId, f.checkIn, f.checkOut, f.guests);
    }
    public void removeItems(int id) {
        jdbc.update("DELETE FROM Flight_Booking WHERE booking_id=?", id);
        jdbc.update("DELETE FROM Hotel_Booking WHERE booking_id=?", id);
    }
}
