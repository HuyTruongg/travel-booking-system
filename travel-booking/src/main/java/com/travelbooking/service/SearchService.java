package com.travelbooking.service;

import com.travelbooking.dao.FlightDao;
import com.travelbooking.model.FlightSearchResult;
import org.springframework.stereotype.Service;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

@Service
public class SearchService {
    private final FlightDao flightDao;

    public SearchService(FlightDao flightDao) {
        this.flightDao = flightDao;
    }

    // Returns an error message, or null if the input is OK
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
        if (passengers < 1) {
            return "Number of passengers must be at least 1.";
        }
        return null;
    }

    public List<FlightSearchResult> searchFlights(String fromCity, String toCity, String date,
            int passengers, String sort) throws SQLException {
        LocalDate day = LocalDate.parse(date); // "2026-12-15" -> LocalDate
        boolean sortByTime = sort.equals("time");
        return flightDao.search(fromCity.trim(), toCity.trim(), day, passengers, sortByTime);
    }
}