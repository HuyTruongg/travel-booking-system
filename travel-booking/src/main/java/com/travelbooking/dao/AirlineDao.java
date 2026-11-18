package com.travelbooking.dao;

import com.travelbooking.model.Airline;
import org.springframework.stereotype.Repository;
import javax.sql.DataSource;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

@Repository
public class AirlineDao {
    private final DataSource dataSource;

    public AirlineDao(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    public List<Airline> findAll() throws SQLException {
        String sql = "SELECT airline_id, airline_code, airline_name, country "
                   + "FROM Airline ORDER BY airline_name";
        List<Airline> airlines = new ArrayList<>();

        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                Airline airline = new Airline(
                    rs.getInt("airline_id"),
                    rs.getString("airline_code"),
                    rs.getString("airline_name"),
                    rs.getString("country"));
                airlines.add(airline);
            }
        }
        return airlines;
    }
}