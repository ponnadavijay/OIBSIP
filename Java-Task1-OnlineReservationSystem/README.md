# Online Reservation System

A desktop app for booking and cancelling train tickets.

**Stack:** Java 17, Swing (FlatLaf theme), JDBC, SQLite

| Login | Booking form |
| --- | --- |
| ![Login](screenshots/login.png) | ![Booking form](screenshots/booking-validation.png) |

![Confirmed ticket](screenshots/ticket.png)

## Features

- Login that rejects wrong details
- Booking form that fills in the train name and stations from the train number
- Checks for empty fields, impossible dates and invalid train numbers
- Unique PNR and a confirmation dialog for each booking
- Fetch a booking by PNR, then cancel it after an "Are you sure?" dialog

## Run it

You need JDK 17 or newer and Maven.

```bash
mvn package
java -jar target/reservation.jar
```

Log in with `demo` / `demo1234`. Sample trains: 12727, 12805, 12951, 12301, 12621, 12639.

The app creates `reservations.db` in the folder you start it from. No database server is needed. `mvn package` also runs the tests.

## Structure

```text
src/main/
  java/com/oibsip/reservation/
    backend/     login, trains, bookings, database access
    frontend/    pages, shared form parts, theme
  resources/schema.sql
```
