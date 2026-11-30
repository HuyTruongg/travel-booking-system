package com.travelbooking.model;

import java.math.BigDecimal;

public class RoomSearchResult {
    private int roomId;
    private String hotelName;
    private String city;
    private int starRating;
    private String roomNumber;
    private String roomType;
    private BigDecimal pricePerNight;
    private int maxGuests;
    private BigDecimal totalPrice; // filled in by the service: price x nights

    public RoomSearchResult(int roomId, String hotelName, String city, int starRating,
            String roomNumber, String roomType,
            BigDecimal pricePerNight, int maxGuests) {
        this.roomId = roomId;
        this.hotelName = hotelName;
        this.city = city;
        this.starRating = starRating;
        this.roomNumber = roomNumber;
        this.roomType = roomType;
        this.pricePerNight = pricePerNight;
        this.maxGuests = maxGuests;
    }

    public int getRoomId() {
        return roomId;
    }

    public String getHotelName() {
        return hotelName;
    }

    public String getCity() {
        return city;
    }

    public int getStarRating() {
        return starRating;
    }

    public String getRoomNumber() {
        return roomNumber;
    }

    public String getRoomType() {
        return roomType;
    }

    public BigDecimal getPricePerNight() {
        return pricePerNight;
    }

    public int getMaxGuests() {
        return maxGuests;
    }

    public BigDecimal getTotalPrice() {
        return totalPrice;
    }

    public void setTotalPrice(BigDecimal totalPrice) {
        this.totalPrice = totalPrice;
    }
}