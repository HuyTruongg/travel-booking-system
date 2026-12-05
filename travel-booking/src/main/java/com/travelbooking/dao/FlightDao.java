package com.travelbooking.dao;

import com.travelbooking.model.FlightSearchResult;
import org.springframework.stereotype.Repository;
import javax.sql.DataSource;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Repository
public class FlightDao {
    private final DataSource dataSource;

    public FlightDao(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    // F1: find flights on a route and date that have enough free seats
    public List<FlightSearchResult> search(String fromCity, String toCity, LocalDate day,
            int passengers, boolean sortByTime) throws SQLException {

        String sql = "SELECT f.flight_id, a.airline_name, f.flight_number, "
                + "f.departure_city, f.arrival_city, f.departure_time, f.arrival_time, "
                + "f.base_price, f.available_seats "
                + "FROM Flight f JOIN Airline a ON f.airline_id = a.airline_id "
                + "WHERE f.departure_city = ? "
                + "AND f.arrival_city = ? "
                + "AND DATE(f.departure_time) = ? "
                + "AND f.available_seats >= ? ";

        // ORDER BY cannot use a ? placeholder, so we pick one of two fixed strings.
        // The user's text never goes into the SQL, so this is still safe from SQL
        // injection.
        if (sortByTime) {
            sql = sql + "ORDER BY f.departure_time";
        } else {
            sql = sql + "ORDER BY f.base_price, f.departure_time";
        }

        List<FlightSearchResult> results = new ArrayList<>();

        try (Connection conn = dataSource.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, fromCity);
            stmt.setString(2, toCity);
            stmt.setDate(3, Date.valueOf(day));
            stmt.setInt(4, passengers);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    FlightSearchResult flight = new FlightSearchResult(
                            rs.getInt("flight_id"),
                            rs.getString("airline_name"),
                            rs.getString("flight_number"),
                            rs.getString("departure_city"),
                            rs.getString("arrival_city"),
                            rs.getTimestamp("departure_time").toLocalDateTime(),
                            rs.getTimestamp("arrival_time").toLocalDateTime(),
                            rs.getBigDecimal("base_price"),
                            rs.getInt("available_seats"));
                    results.add(flight);
                }
            }
        }
        return results;
    }
    public void changeSeats(int flightId, int delta) throws SQLException {
        String sql = """
            UPDATE Flight
            SET available_seats = available_seats + ?
            WHERE flight_id = ?
            AND available_seats + ? >= 0
            """;
    
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
    
            statement.setInt(1, delta);
            statement.setInt(2, flightId);
            statement.setInt(3, delta);
    
            int rowsChanged = statement.executeUpdate();
    
            if (rowsChanged == 0) {
                throw new IllegalArgumentException(
                        "Flight was not found or the seat count cannot become negative."
                );
            }
        }
    }
}