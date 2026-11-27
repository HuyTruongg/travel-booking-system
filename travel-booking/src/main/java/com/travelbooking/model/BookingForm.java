package com.travelbooking.model;

import java.time.LocalDate;

/** One optional flight and one optional room keep the student booking form simple. */
public class BookingForm {
    public Integer customerId;
    public Integer flightId;
    public int passengers = 1;
    public String seatClass = "Economy";
    public Integer roomId;
    @org.springframework.format.annotation.DateTimeFormat(iso = org.springframework.format.annotation.DateTimeFormat.ISO.DATE)
    public LocalDate checkIn;
    @org.springframework.format.annotation.DateTimeFormat(iso = org.springframework.format.annotation.DateTimeFormat.ISO.DATE)
    public LocalDate checkOut;
    public int guests = 1;

    public Integer getCustomerId() { return customerId; }
    public void setCustomerId(Integer v) { customerId = v; }
    public Integer getFlightId() { return flightId; }
    public void setFlightId(Integer v) { flightId = v; }
    public int getPassengers() { return passengers; }
    public void setPassengers(int v) { passengers = v; }
    public String getSeatClass() { return seatClass; }
    public void setSeatClass(String v) { seatClass = v; }
    public Integer getRoomId() { return roomId; }
    public void setRoomId(Integer v) { roomId = v; }
    public LocalDate getCheckIn() { return checkIn; }
    public void setCheckIn(LocalDate v) { checkIn = v; }
    public LocalDate getCheckOut() { return checkOut; }
    public void setCheckOut(LocalDate v) { checkOut = v; }
    public int getGuests() { return guests; }
    public void setGuests(int v) { guests = v; }
}
