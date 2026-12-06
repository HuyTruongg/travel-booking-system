package com.travelbooking.dao;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

/**
 * Data access for the Payment table.
 *
 * SQL runs through Spring's JdbcTemplate on top of the JDBC driver, with every
 * value passed as a ? parameter. These methods are called from BookingService
 * inside @Transactional methods, so a payment and the matching booking status
 * change are committed together, or rolled back together on an error.
 */
@Repository
public class PaymentDao {
    private final JdbcTemplate jdbc;

    public PaymentDao(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    // All payments for one booking, oldest first (shown on the booking detail
    // page).
    public List<Map<String, Object>> findByBooking(int id) {
        return jdbc.queryForList("SELECT * FROM Payment WHERE booking_id=? ORDER BY payment_id", id);
    }

    // True if the booking already has a completed payment.
    // Used to block paying twice and editing a booking that has been paid.
    public boolean hasCompleted(int id) {
        return jdbc.queryForObject("SELECT COUNT(*) FROM Payment WHERE booking_id=? AND payment_status='Completed'",
                Integer.class, id) > 0;
    }

    // INSERT a completed payment for the full booking amount, timestamped now.
    // The schema's CHECK constraints reject a non-positive amount or an unknown
    // method.
    public void record(int id, BigDecimal amount, String method) {
        jdbc.update(
                "INSERT INTO Payment(booking_id,amount,payment_date,payment_method,payment_status) VALUES (?,?,CURRENT_TIMESTAMP,?,'Completed')",
                id, amount, method);
    }

    // Called when a booking is cancelled: UPDATE completed payments to 'Refunded'
    // and payments still waiting ('Pending') to 'Failed'.
    public void refund(int id) {
        jdbc.update("UPDATE Payment SET payment_status='Refunded' WHERE booking_id=? AND payment_status='Completed'",
                id);
        jdbc.update("UPDATE Payment SET payment_status='Failed' WHERE booking_id=? AND payment_status='Pending'", id);
    }
}