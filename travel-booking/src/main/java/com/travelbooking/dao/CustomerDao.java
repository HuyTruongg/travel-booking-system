package com.travelbooking.dao;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * Data access for the Customer table: register, sign in, view and edit the
 * profile, and delete a customer (admin).
 *
 * SQL runs through Spring's JdbcTemplate on top of the JDBC driver. Every value
 * is passed as a ? parameter, so user input is never part of the SQL text.
 * Database errors are thrown as DataAccessException and caught in
 * AdminController,
 * which shows a friendly message instead of an error page.
 */
@Repository
public class CustomerDao {

    private final JdbcTemplate jdbc;

    public CustomerDao(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    // All customers sorted by name (customer list on the admin page).
    public List<Map<String, Object>> findAll() {
        return jdbc.queryForList("""
                SELECT customer_id, first_name, last_name, email, phone, date_of_birth
                FROM Customer
                ORDER BY last_name, first_name
                """);
    }

    // One customer by ID (the signed-in customer's profile).
    // Throws IllegalArgumentException if the customer no longer exists.
    public Map<String, Object> findById(int customerId) {
        List<Map<String, Object>> rows = jdbc.queryForList("""
                SELECT customer_id, first_name, last_name, email, phone, date_of_birth
                FROM Customer
                WHERE customer_id = ?
                """, customerId);

        if (rows.isEmpty()) {
            throw new IllegalArgumentException("Customer not found.");
        }

        return rows.getFirst();
    }

    // One customer by email, used for sign-in. Returns null if no account has that
    // email.
    public Map<String, Object> findByEmail(String email) {
        List<Map<String, Object>> rows = jdbc.queryForList("""
                SELECT customer_id, first_name, last_name, email, phone, date_of_birth
                FROM Customer
                WHERE email = ?
                """, email);

        return rows.isEmpty() ? null : rows.getFirst();
    }

    // True if another account already uses this email (email is UNIQUE in the
    // schema).
    // When editing a profile, pass the customer's own ID so their current email is
    // not counted.
    public boolean emailExists(String email, Integer customerIdToExclude) {
        String sql = "SELECT COUNT(*) FROM Customer WHERE email = ?";
        Object[] parameters = new Object[] { email };

        if (customerIdToExclude != null) {
            sql += " AND customer_id <> ?";
            parameters = new Object[] { email, customerIdToExclude };
        }

        Integer count = jdbc.queryForObject(sql, Integer.class, parameters);
        return count != null && count > 0;
    }

    // INSERT a new customer (registration) and return the new customer_id.
    // Uses a JDBC PreparedStatement with RETURN_GENERATED_KEYS to read back
    // the ID that MySQL created with AUTO_INCREMENT.
    public int insert(String firstName,
            String lastName,
            String email,
            String phone,
            LocalDate dateOfBirth) {

        GeneratedKeyHolder keyHolder = new GeneratedKeyHolder();

        jdbc.update(connection -> {
            PreparedStatement statement = connection.prepareStatement("""
                    INSERT INTO Customer
                        (first_name, last_name, email, phone, date_of_birth)
                    VALUES (?, ?, ?, ?, ?)
                    """, Statement.RETURN_GENERATED_KEYS);

            statement.setString(1, firstName);
            statement.setString(2, lastName);
            statement.setString(3, email);
            statement.setString(4, phone);
            statement.setObject(5, dateOfBirth);

            return statement;
        }, keyHolder);

        return keyHolder.getKey().intValue();
    }

    // UPDATE every profile field of one customer.
    public void update(int customerId,
            String firstName,
            String lastName,
            String email,
            String phone,
            LocalDate dateOfBirth) {

        jdbc.update("""
                UPDATE Customer
                SET first_name = ?,
                    last_name = ?,
                    email = ?,
                    phone = ?,
                    date_of_birth = ?
                WHERE customer_id = ?
                """,
                firstName,
                lastName,
                email,
                phone,
                dateOfBirth,
                customerId);
    }

    // DELETE a customer (admin). Because the Booking foreign key is ON DELETE
    // CASCADE,
    // MySQL also deletes the customer's bookings, and with them their flight and
    // room
    // reservations and payments.
    public void delete(int customerId) {
        jdbc.update(
                "DELETE FROM Customer WHERE customer_id = ?",
                customerId);
    }
}