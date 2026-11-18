package com.travelbooking.model;

public class Airline {
    private int airlineId;
    private String airlineCode;
    private String airlineName;
    private String country;

    public Airline(int airlineId, String airlineCode, String airlineName, String country) {
        this.airlineId = airlineId;
        this.airlineCode = airlineCode;
        this.airlineName = airlineName;
        this.country = country;
    }

    public int getAirlineId() { return airlineId; }
    public String getAirlineCode() { return airlineCode; }
    public String getAirlineName() { return airlineName; }
    public String getCountry() { return country; }
}