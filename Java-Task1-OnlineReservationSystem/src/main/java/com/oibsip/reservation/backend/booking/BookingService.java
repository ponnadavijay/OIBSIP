package com.oibsip.reservation.backend.booking;

import com.oibsip.reservation.backend.auth.Account;
import com.oibsip.reservation.backend.shared.ValidationException;
import com.oibsip.reservation.backend.trains.Train;
import com.oibsip.reservation.backend.trains.TrainRepository;
import java.security.SecureRandom;
import java.time.Clock;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.List;

public class BookingService {
    /** Strict, so 31-02-2027 is rejected instead of being moved to 28 February. */
    public static final DateTimeFormatter DATE =
            DateTimeFormatter.ofPattern("dd-MM-uuuu").withResolverStyle(ResolverStyle.STRICT);

    private final BookingRepository bookings;
    private final TrainRepository trains;
    private final Clock clock;
    private final SecureRandom random = new SecureRandom();

    public BookingService(BookingRepository bookings, TrainRepository trains, Clock clock) {
        this.bookings = bookings;
        this.trains = trains;
        this.clock = clock;
    }

    public Booking book(String username, BookingRequest request) {
        String passenger = request.passenger().strip();
        if (passenger.isEmpty()) throw new ValidationException("Enter the passenger name.");
        Train train = findTrain(request.trainNumber());
        LocalDate date = parseDate(request.journeyDate());

        if (request.source() == null || request.destination() == null) {
            throw new ValidationException("Choose both stations.");
        }
        if (!train.route().contains(request.source()) || !train.route().contains(request.destination())) {
            throw new ValidationException("This train does not stop at both stations.");
        }
        if (!train.goesFrom(request.source(), request.destination())) {
            throw new ValidationException("This train does not go from " + request.source() + " to "
                    + request.destination() + ".");
        }

        Booking booking;
        do {
            booking = new Booking(newPnr(), username, passenger, train.number(), train.name(),
                    request.travelClass(), date, request.source(), request.destination());
        } while (!bookings.insert(booking));
        return booking;
    }

    public Booking fetch(String username, String pnr) {
        if (!pnr.strip().matches("\\d{10}")) throw new ValidationException("A PNR has 10 digits.");
        return bookings.find(pnr.strip(), username)
                .orElseThrow(() -> new ValidationException("No booking of yours has this PNR."));
    }

    /** The user's own bookings, or every booking for an admin. Earliest journey first. */
    public List<Booking> list(Account account) {
        return account.isAdmin() ? bookings.findAll() : bookings.findByUser(account.username());
    }

    public boolean isUpcoming(Booking booking) {
        return !booking.journeyDate().isBefore(LocalDate.now(clock));
    }

    public LocalDate today() {
        return LocalDate.now(clock);
    }

    public void cancel(Booking booking) {
        if (!bookings.delete(booking.pnr(), booking.username())) {
            throw new ValidationException("This booking was already cancelled.");
        }
    }

    private Train findTrain(String number) {
        if (number.isBlank()) throw new ValidationException("Enter the train number.");
        if (!number.strip().matches("\\d{1,5}")) throw new ValidationException("The train number must be numeric.");
        return trains.find(Integer.parseInt(number.strip()))
                .orElseThrow(() -> new ValidationException("No train has this number."));
    }

    /** Reads a journey date typed by the user and checks that it has not passed. */
    public LocalDate parseDate(String text) {
        try {
            LocalDate date = LocalDate.parse(text.strip(), DATE);
            if (date.isBefore(LocalDate.now(clock))) {
                throw new ValidationException("The journey date has already passed.");
            }
            return date;
        } catch (DateTimeParseException e) {
            throw new ValidationException("Enter the date as DD-MM-YYYY, for example 05-02-2027.");
        }
    }

    private String newPnr() {
        return String.valueOf(1_000_000_000L + random.nextLong(9_000_000_000L));
    }
}
