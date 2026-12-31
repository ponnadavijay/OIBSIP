package com.oibsip.reservation.backend.trains;

import com.oibsip.reservation.backend.shared.Database;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public class TrainRepository {
    private final Database database;

    public TrainRepository(Database database) {
        this.database = database;
    }

    public Optional<Train> find(int number) {
        return database.query("SELECT * FROM trains WHERE number = ?", TrainRepository::map, number)
                .stream().findFirst();
    }

    public List<Train> findAll() {
        return database.query("SELECT * FROM trains ORDER BY number", TrainRepository::map);
    }

    private static Train map(ResultSet row) throws SQLException {
        return new Train(row.getInt("number"), row.getString("name"), List.of(row.getString("route").split("\\|")));
    }
}
