package com.oibsip.reservation.backend.booking;

import com.oibsip.reservation.backend.shared.Database;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public class BookingRepository {
    private static final String SELECT = """
            SELECT r.*, t.name AS train_name
            FROM reservations r JOIN trains t ON t.number = r.train_number
            """;

    private final Database database;

    public BookingRepository(Database database) {
        this.database = database;
    }

    /** Returns false if the PNR is already taken. */
    boolean insert(Booking b) {
        return database.update("""
                INSERT INTO reservations
                  (pnr, username, passenger, train_number, class_type, journey_date, source, destination)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?)
                ON CONFLICT (pnr) DO NOTHING""",
                b.pnr(), b.username(), b.passenger(), b.trainNumber(), b.travelClass().name(),
                b.journeyDate().toString(), b.source(), b.destination()) == 1;
    }

    Optional<Booking> find(String pnr, String username) {
        return database.query(SELECT + "WHERE r.pnr = ? AND r.username = ?", BookingRepository::map, pnr, username)
                .stream().findFirst();
    }

    List<Booking> findByUser(String username) {
        return database.query(SELECT + "WHERE r.username = ? ORDER BY r.journey_date, r.pnr",
                BookingRepository::map, username);
    }

    List<Booking> findAll() {
        return database.query(SELECT + "ORDER BY r.journey_date, r.pnr", BookingRepository::map);
    }

    boolean delete(String pnr, String username) {
        return database.update("DELETE FROM reservations WHERE pnr = ? AND username = ?", pnr, username) == 1;
    }

    private static Booking map(ResultSet row) throws SQLException {
        return new Booking(row.getString("pnr"), row.getString("username"), row.getString("passenger"),
                row.getInt("train_number"), row.getString("train_name"),
                TravelClass.valueOf(row.getString("class_type")), LocalDate.parse(row.getString("journey_date")),
                row.getString("source"), row.getString("destination"));
    }
}
