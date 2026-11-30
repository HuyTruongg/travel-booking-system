package com.travelbooking.dao;

import com.travelbooking.model.RoomSearchResult;
import org.springframework.stereotype.Repository;
import javax.sql.DataSource;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Repository
public class RoomDao {
    private final DataSource dataSource;

    public RoomDao(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    // F2: rooms in a city that fit the guests, meet the star rating,
    // and have no overlapping booking that is still active
    public List<RoomSearchResult> search(String city, LocalDate checkIn, LocalDate checkOut,
                                         int guests, int minStars) throws SQLException {
        String sql = "SELECT r.room_id, h.hotel_name, h.city, h.star_rating, "
                   + "r.room_number, r.room_type, r.price_per_night, r.max_guests "
                   + "FROM Room r JOIN Hotel h ON r.hotel_id = h.hotel_id "
                   + "WHERE h.city = ? "
                   + "AND r.max_guests >= ? "
                   + "AND h.star_rating >= ? "
                   + "AND NOT EXISTS ( "
                   + "    SELECT 1 FROM Hotel_Booking hb "
                   + "    JOIN Booking b ON hb.booking_id = b.booking_id "
                   + "    WHERE hb.room_id = r.room_id "
                   + "    AND b.booking_status <> 'Cancelled' "
                   + "    AND hb.check_in_date < ? "     // existing stay starts before new check-out
                   + "    AND hb.check_out_date > ? "    // existing stay ends after new check-in
                   + ") "
                   + "ORDER BY r.price_per_night";

        List<RoomSearchResult> results = new ArrayList<>();

        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, city);
            stmt.setInt(2, guests);
            stmt.setInt(3, minStars);
            stmt.setDate(4, Date.valueOf(checkOut));
            stmt.setDate(5, Date.valueOf(checkIn));

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    RoomSearchResult room = new RoomSearchResult(
                        rs.getInt("room_id"),
                        rs.getString("hotel_name"),
                        rs.getString("city"),
                        rs.getInt("star_rating"),
                        rs.getString("room_number"),
                        rs.getString("room_type"),
                        rs.getBigDecimal("price_per_night"),
                        rs.getInt("max_guests"));
                    results.add(room);
                }
            }
        }
        return results;
    }
}