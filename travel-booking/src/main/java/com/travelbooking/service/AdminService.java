package com.travelbooking.service;

import com.travelbooking.dao.FlightDao;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Service
public class AdminService {

    private final JdbcTemplate jdbc;
    private final FlightDao flightDao;

    public AdminService(JdbcTemplate jdbc, FlightDao flightDao) {
        this.jdbc = jdbc;
        this.flightDao = flightDao;
    }

    public List<Map<String, Object>> findAllAirlines() {
        return jdbc.queryForList("""
            SELECT airline_id, airline_code, airline_name, country
            FROM Airline
            ORDER BY airline_name
            """);
    }

    public void saveAirline(Integer id, String code, String name, String country) {
        if (id == null) {
            jdbc.update("""
                INSERT INTO Airline(airline_code, airline_name, country)
                VALUES (?, ?, ?)
                """, code, name, country);
        } else {
            jdbc.update("""
                UPDATE Airline
                SET airline_code = ?, airline_name = ?, country = ?
                WHERE airline_id = ?
                """, code, name, country, id);
        }
    }

    public void deleteAirline(int id) {
        jdbc.update("DELETE FROM Airline WHERE airline_id = ?", id);
    }

    public List<Map<String, Object>> findAllFlights() {
        return jdbc.queryForList("""
            SELECT f.*, a.airline_name
            FROM Flight f
            JOIN Airline a ON f.airline_id = a.airline_id
            ORDER BY f.departure_time
            """);
    }

    public void saveFlight(Integer id,
                           int airlineId,
                           String flightNumber,
                           String departureCity,
                           String arrivalCity,
                           LocalDateTime departureTime,
                           LocalDateTime arrivalTime,
                           BigDecimal basePrice,
                           int availableSeats) {

        if (id == null) {
            jdbc.update("""
                INSERT INTO Flight
                (airline_id, flight_number, departure_city, arrival_city,
                 departure_time, arrival_time, base_price, available_seats)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?)
                """,
                airlineId, flightNumber, departureCity, arrivalCity,
                departureTime, arrivalTime, basePrice, availableSeats);
        } else {
            jdbc.update("""
                UPDATE Flight
                SET airline_id = ?, flight_number = ?, departure_city = ?,
                    arrival_city = ?, departure_time = ?, arrival_time = ?,
                    base_price = ?, available_seats = ?
                WHERE flight_id = ?
                """,
                airlineId, flightNumber, departureCity, arrivalCity,
                departureTime, arrivalTime, basePrice, availableSeats, id);
        }
    }

    public void deleteFlight(int id) {
        jdbc.update("DELETE FROM Flight WHERE flight_id = ?", id);
    }

    public List<Map<String, Object>> findAllHotels() {
        return jdbc.queryForList("""
            SELECT hotel_id, hotel_name, street_address,
                   city, star_rating, phone
            FROM Hotel
            ORDER BY hotel_name
            """);
    }

    public void saveHotel(Integer id,
                          String hotelName,
                          String address,
                          String city,
                          int starRating,
                          String phone) {

        if (id == null) {
            jdbc.update("""
                INSERT INTO Hotel
                (hotel_name, street_address, city, star_rating, phone)
                VALUES (?, ?, ?, ?, ?)
                """,
                hotelName, address, city, starRating, phone);
        } else {
            jdbc.update("""
                UPDATE Hotel
                SET hotel_name = ?, street_address = ?, city = ?,
                    star_rating = ?, phone = ?
                WHERE hotel_id = ?
                """,
                hotelName, address, city, starRating, phone, id);
        }
    }

    public void deleteHotel(int id) {
        jdbc.update("DELETE FROM Hotel WHERE hotel_id = ?", id);
    }

    public List<Map<String, Object>> findAllRooms() {
        return jdbc.queryForList("""
            SELECT r.*, h.hotel_name
            FROM Room r
            JOIN Hotel h ON r.hotel_id = h.hotel_id
            ORDER BY h.hotel_name, r.room_number
            """);
    }

    public void saveRoom(Integer id,
                         int hotelId,
                         String roomNumber,
                         String roomType,
                         BigDecimal pricePerNight,
                         int maxGuests) {

        if (id == null) {
            jdbc.update("""
                INSERT INTO Room
                (hotel_id, room_number, room_type, price_per_night, max_guests)
                VALUES (?, ?, ?, ?, ?)
                """,
                hotelId, roomNumber, roomType, pricePerNight, maxGuests);
        } else {
            jdbc.update("""
                UPDATE Room
                SET hotel_id = ?, room_number = ?, room_type = ?,
                    price_per_night = ?, max_guests = ?
                WHERE room_id = ?
                """,
                hotelId, roomNumber, roomType, pricePerNight, maxGuests, id);
        }
    }

    public void deleteRoom(int id) {
        jdbc.update("DELETE FROM Room WHERE room_id = ?", id);
    }

    public List<Map<String, Object>> findAllCustomers() {
        return jdbc.queryForList("""
            SELECT customer_id, first_name, last_name,
                   email, phone, date_of_birth
            FROM Customer
            ORDER BY last_name, first_name
            """);
    }

    public void deleteCustomer(int id) {
        List<Map<String, Object>> flights = jdbc.queryForList("""
            SELECT fb.flight_id, fb.num_passengers
            FROM Flight_Booking fb
            JOIN Booking b ON fb.booking_id = b.booking_id
            WHERE b.customer_id = ?
            AND b.booking_status <> 'Cancelled'
            """, id);

        returnSeats(flights);

        jdbc.update(
            "DELETE FROM Customer WHERE customer_id = ?",
            id
        );
    }

    public List<Map<String, Object>> findAllBookings() {
        return jdbc.queryForList("""
            SELECT b.booking_id, b.customer_id,
                   CONCAT(c.first_name, ' ', c.last_name) AS customer_name,
                   b.booking_date, b.booking_status, b.total_amount
            FROM Booking b
            JOIN Customer c ON b.customer_id = c.customer_id
            ORDER BY b.booking_id DESC
            """);
    }

    public void deleteBooking(int id) {
        List<Map<String, Object>> flights = jdbc.queryForList("""
            SELECT fb.flight_id, fb.num_passengers
            FROM Flight_Booking fb
            JOIN Booking b ON fb.booking_id = b.booking_id
            WHERE fb.booking_id = ?
            AND b.booking_status <> 'Cancelled'
            """, id);

        returnSeats(flights);

        jdbc.update(
            "DELETE FROM Booking WHERE booking_id = ?",
            id
        );
    }

    private void returnSeats(List<Map<String, Object>> flights) {
        try {
            for (Map<String, Object> flight : flights) {
                int flightId = ((Number) flight.get("flight_id")).intValue();
                int passengers = ((Number) flight.get("num_passengers")).intValue();

                flightDao.changeSeats(flightId, passengers);
            }
        } catch (SQLException ex) {
            throw new IllegalStateException(
                    "Could not return the reserved flight seats.",
                    ex
            );
        }
    }
}