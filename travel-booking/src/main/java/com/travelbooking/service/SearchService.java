package com.travelbooking.service;

import com.travelbooking.dao.FlightDao;
import com.travelbooking.dao.RoomDao;
import com.travelbooking.model.FlightSearchResult;
import com.travelbooking.model.RoomSearchResult;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
public class SearchService {
    private final FlightDao flightDao;
    private final RoomDao roomDao;

    public SearchService(FlightDao flightDao, RoomDao roomDao) {
        this.flightDao = flightDao;
        this.roomDao = roomDao;
    }

    // F1: flights

    public String checkFlightSearch(String fromCity, String toCity, String date, int passengers) {
        if (fromCity == null || fromCity.isBlank() || toCity == null || toCity.isBlank()) {
            return "Please enter both a departure and an arrival city.";
        }
        if (fromCity.trim().equalsIgnoreCase(toCity.trim())) {
            return "Departure and arrival cities must be different.";
        }
        if (date == null || date.isBlank()) {
            return "Please choose a travel date.";
        }
        try {
            LocalDate.parse(date);
        } catch (Exception e) {
            return "Please enter a valid date.";
        }
        if (passengers < 1) {
            return "Number of passengers must be at least 1.";
        }
        return null;
    }

    public List<FlightSearchResult> searchFlights(String fromCity, String toCity, String date,
                                                  int passengers, String sort) throws SQLException {
        LocalDate day = LocalDate.parse(date);
        boolean sortByTime = sort.equals("time");
        return flightDao.search(fromCity.trim(), toCity.trim(), day, passengers, sortByTime);
    }

    // F2: hotel rooms

    public String checkHotelSearch(String city, String checkIn, String checkOut,
                                   int guests, int minStars) {
        if (city == null || city.isBlank()) {
            return "Please enter a city.";
        }
        if (checkIn == null || checkIn.isBlank() || checkOut == null || checkOut.isBlank()) {
            return "Please choose check-in and check-out dates.";
        }
        LocalDate in;
        LocalDate out;
        try {
            in = LocalDate.parse(checkIn);
            out = LocalDate.parse(checkOut);
        } catch (Exception e) {
            return "Please enter valid dates.";
        }
        if (!out.isAfter(in)) {
            return "Check-out date must be after check-in date.";
        }
        if (guests < 1) {
            return "Number of guests must be at least 1.";
        }
        if (minStars < 1 || minStars > 5) {
            return "Star rating must be between 1 and 5.";
        }
        return null;
    }

    public List<RoomSearchResult> searchRooms(String city, String checkIn, String checkOut,
                                              int guests, int minStars) throws SQLException {
        LocalDate in = LocalDate.parse(checkIn);
        LocalDate out = LocalDate.parse(checkOut);
        long nights = ChronoUnit.DAYS.between(in, out);

        List<RoomSearchResult> rooms = roomDao.search(city.trim(), in, out, guests, minStars);

        // total cost of the stay = nightly price x number of nights
        for (RoomSearchResult room : rooms) {
            BigDecimal total = room.getPricePerNight().multiply(BigDecimal.valueOf(nights));
            room.setTotalPrice(total);
        }
        return rooms;
    }
}