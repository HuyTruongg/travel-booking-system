package com.travelbooking.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class FlightSearchResult {
    private int flightId;
    private String airlineName;
    private String flightNumber;
    private String departureCity;
    private String arrivalCity;
    private LocalDateTime departureTime;
    private LocalDateTime arrivalTime;
    private BigDecimal basePrice;
    private int availableSeats;

    public FlightSearchResult(
            int flightId, String airlineName, String flightNumber,
            String departureCity, String arrivalCity,
            LocalDateTime departureTime, LocalDateTime arrivalTime,
            BigDecimal basePrice, int availableSeats) {
        this.flightId = flightId;
        this.airlineName = airlineName;
        this.flightNumber = flightNumber;
        this.departureCity = departureCity;
        this.arrivalCity = arrivalCity;
        this.departureTime = departureTime;
        this.arrivalTime = arrivalTime;
        this.basePrice = basePrice;
        this.availableSeats = availableSeats;
    }

    public int getFlightId() {
        return flightId;
    }

    public String getAirlineName() {
        return airlineName;
    }

    public String getFlightNumber() {
        return flightNumber;
    }

    public String getDepartureCity() {
        return departureCity;
    }

    public String getArrivalCity() {
        return arrivalCity;
    }

    public LocalDateTime getDepartureTime() {
        return departureTime;
    }

    public LocalDateTime getArrivalTime() {
        return arrivalTime;
    }

    public BigDecimal getBasePrice() {
        return basePrice;
    }

    public int getAvailableSeats() {
        return availableSeats;
    }
}