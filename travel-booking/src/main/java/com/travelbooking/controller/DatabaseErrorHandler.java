package com.travelbooking.controller;

import java.sql.SQLException;
import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;

/**
 * Catches database errors from every controller and shows a friendly page
 * instead of the Whitelabel error page.
 * - SQLException: thrown by the plain-JDBC DAOs (FlightDao, RoomDao,
 * AirlineDao)
 * - DataAccessException: thrown by the JdbcTemplate DAOs (BookingDao,
 * CustomerDao, ...)
 * BookingController keeps its own handler, which takes priority on the booking
 * pages.
 */
@ControllerAdvice
public class DatabaseErrorHandler {

    @ExceptionHandler({ SQLException.class, DataAccessException.class })
    @ResponseStatus(HttpStatus.SERVICE_UNAVAILABLE)
    public String handleDatabaseError(Exception ex, Model model) {
        model.addAttribute("details", ex.getMessage());
        return "db-error";
    }
}