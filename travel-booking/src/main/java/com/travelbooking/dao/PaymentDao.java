package com.travelbooking.dao;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class PaymentDao {
    private final JdbcTemplate jdbc;
    public PaymentDao(JdbcTemplate jdbc) { this.jdbc = jdbc; }
    public List<Map<String, Object>> findByBooking(int id) {
        return jdbc.queryForList("SELECT * FROM Payment WHERE booking_id=? ORDER BY payment_id", id);
    }
    public boolean hasCompleted(int id) {
        return jdbc.queryForObject("SELECT COUNT(*) FROM Payment WHERE booking_id=? AND payment_status='Completed'", Integer.class, id) > 0;
    }
    public void record(int id, BigDecimal amount, String method) {
        jdbc.update("INSERT INTO Payment(booking_id,amount,payment_date,payment_method,payment_status) VALUES (?,?,CURRENT_TIMESTAMP,?,'Completed')", id, amount, method);
    }
    public void refund(int id) {
        jdbc.update("UPDATE Payment SET payment_status='Refunded' WHERE booking_id=? AND payment_status='Completed'", id);
        jdbc.update("UPDATE Payment SET payment_status='Failed' WHERE booking_id=? AND payment_status='Pending'", id);
    }
}
