package com.oibsip.reservation;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.oibsip.reservation.backend.auth.AuthService;
import com.oibsip.reservation.backend.auth.UserRepository;
import com.oibsip.reservation.backend.booking.Booking;
import com.oibsip.reservation.backend.booking.BookingRepository;
import com.oibsip.reservation.backend.booking.BookingRequest;
import com.oibsip.reservation.backend.booking.BookingService;
import com.oibsip.reservation.backend.booking.TravelClass;
import com.oibsip.reservation.backend.shared.Database;
import com.oibsip.reservation.backend.shared.ValidationException;
import com.oibsip.reservation.backend.trains.TrainRepository;
import java.nio.file.Path;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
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
        auth.createDemoUserIfEmpty();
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
        assertEquals("demo", auth.login(" DEMO ", "demo1234".toCharArray()));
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
