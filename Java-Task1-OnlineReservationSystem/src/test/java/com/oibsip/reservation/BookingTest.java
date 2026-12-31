package com.oibsip.reservation;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.oibsip.reservation.backend.auth.Account;
import com.oibsip.reservation.backend.auth.AuthService;
import com.oibsip.reservation.backend.auth.UserRepository;
import com.oibsip.reservation.backend.booking.Booking;
import com.oibsip.reservation.backend.booking.BookingRepository;
import com.oibsip.reservation.backend.booking.BookingRequest;
import com.oibsip.reservation.backend.booking.BookingService;
import com.oibsip.reservation.backend.booking.TravelClass;
import com.oibsip.reservation.backend.shared.Database;
import com.oibsip.reservation.backend.shared.ValidationException;
import com.oibsip.reservation.backend.trains.Train;
import com.oibsip.reservation.backend.trains.TrainRepository;
import java.nio.file.Path;
import java.sql.DriverManager;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class BookingTest {
    @TempDir Path folder;
    private Database database;
    private AuthService auth;
    private BookingService service;

    @BeforeEach
    void setUp() {
        database = new Database("jdbc:sqlite:" + folder.resolve("test.db"));
        auth = new AuthService(new UserRepository(database));
        auth.createSampleAccounts();
        Clock clock = Clock.fixed(Instant.parse("2027-01-10T06:00:00Z"), ZoneOffset.UTC);
        service = new BookingService(new BookingRepository(database), new TrainRepository(database), clock);
    }

    private static BookingRequest request(String name, String train, String date, String from, String to) {
        return new BookingRequest(name, train, TravelClass.SLEEPER, date, from, to);
    }

    private static BookingRequest valid() {
        return request("Asha Rao", "12727", "10-01-2027", "Visakhapatnam", "Hyderabad");
    }

    private void rejects(String expected, BookingRequest request) {
        String message = assertThrows(ValidationException.class, () -> service.book("demo", request)).getMessage();
        assertTrue(message.contains(expected), message);
    }

    @Test
    void loginAcceptsOnlyTheRightPassword() {
        assertEquals("demo", auth.login(" DEMO ", "demo1234".toCharArray()).username());
        assertThrows(ValidationException.class, () -> auth.login("demo", "wrong".toCharArray()));
        assertThrows(ValidationException.class, () -> auth.login("' OR '1'='1", "x".toCharArray()));
        assertThrows(ValidationException.class, () -> auth.login("", new char[0]));
        String stored = database.query("SELECT password_hash FROM users", row -> row.getString(1)).get(0);
        assertFalse(stored.contains("demo1234"));
    }

    @Test
    void bookFetchAndCancel() {
        Booking booking = service.book("demo", valid());
        assertTrue(booking.pnr().matches("\\d{10}"));
        assertEquals("Godavari Express", booking.trainName());
        assertEquals(booking, service.fetch("demo", " " + booking.pnr() + " "));
        service.cancel(booking);
        assertThrows(ValidationException.class, () -> service.fetch("demo", booking.pnr()));
        assertThrows(ValidationException.class, () -> service.cancel(booking));
    }

    @Test
    void otherUsersCannotSeeABooking() {
        Booking booking = service.book("demo", valid());
        assertThrows(ValidationException.class, () -> service.fetch("someone", booking.pnr()));
    }

    @Test
    void usersListTheirOwnBookingsAndAdminsListAll() {
        Account demo = auth.login("demo", "demo1234".toCharArray());
        Account admin = auth.login("admin", "admin1234".toCharArray());
        assertFalse(demo.isAdmin());
        assertTrue(admin.isAdmin());
        Booking later = service.book("demo", request("A", "12727", "12-01-2027", "Visakhapatnam", "Hyderabad"));
        Booking sooner = service.book("demo", valid());
        Booking other = service.book("admin", request("B", "12727", "11-01-2027", "Visakhapatnam", "Hyderabad"));
        assertEquals(List.of(sooner, later), service.list(demo));
        assertEquals(List.of(sooner, other, later), service.list(admin));
        assertTrue(service.isUpcoming(sooner));
    }

    @Test
    void searchFindsTrainsInTheRightDirection() {
        TrainRepository trains = new TrainRepository(database);
        assertEquals(List.of(12727, 12805),
                trains.findBetween("Visakhapatnam", "Vijayawada").stream().map(Train::number).toList());
        assertTrue(trains.findBetween("Vijayawada", "Visakhapatnam").isEmpty());
        assertEquals(1, trains.stations().stream().filter("New Delhi"::equals).count());
    }

    @Test
    void profileAndPasswordCanBeChanged() {
        assertEquals("Asha Rao", auth.rename("demo", " Asha Rao ").fullName());
        assertThrows(ValidationException.class, () -> auth.rename("demo", " "));
        assertThrows(ValidationException.class,
                () -> auth.changePassword("demo", "wrong".toCharArray(), "newpass99".toCharArray()));
        assertThrows(ValidationException.class,
                () -> auth.changePassword("demo", "demo1234".toCharArray(), "short".toCharArray()));
        auth.changePassword("demo", "demo1234".toCharArray(), "newpass99".toCharArray());
        assertThrows(ValidationException.class, () -> auth.login("demo", "demo1234".toCharArray()));
        assertEquals("Asha Rao", auth.login("demo", "newpass99".toCharArray()).fullName());
    }

    @Test
    void opensADatabaseFromTheFirstVersion() throws Exception {
        String url = "jdbc:sqlite:" + folder.resolve("old.db");
        try (var connection = DriverManager.getConnection(url); var statement = connection.createStatement()) {
            statement.executeUpdate("CREATE TABLE users (username TEXT PRIMARY KEY COLLATE NOCASE, password_hash TEXT NOT NULL)");
            statement.executeUpdate("INSERT INTO users VALUES ('ravi', 'x:y')");
        }
        AuthService upgraded = new AuthService(new UserRepository(new Database(url)));
        upgraded.createSampleAccounts();
        assertEquals("Ravi K", upgraded.rename("ravi", "Ravi K").fullName());
        assertTrue(upgraded.login("admin", "admin1234".toCharArray()).isAdmin());
    }

    @Test
    void rejectsBadInput() {
        rejects("passenger", request("  ", "12727", "10-01-2027", "Visakhapatnam", "Hyderabad"));
        rejects("numeric", request("A", "12a27", "10-01-2027", "Visakhapatnam", "Hyderabad"));
        rejects("No train", request("A", "99999", "10-01-2027", "Visakhapatnam", "Hyderabad"));
        rejects("DD-MM-YYYY", request("A", "12727", "31-02-2027", "Visakhapatnam", "Hyderabad"));
        rejects("DD-MM-YYYY", request("A", "12727", "2027-01-10", "Visakhapatnam", "Hyderabad"));
        rejects("passed", request("A", "12727", "09-01-2027", "Visakhapatnam", "Hyderabad"));
        rejects("does not go", request("A", "12727", "10-01-2027", "Hyderabad", "Visakhapatnam"));
        rejects("both stations", request("A", "12727", "10-01-2027", null, null));
    }
}
