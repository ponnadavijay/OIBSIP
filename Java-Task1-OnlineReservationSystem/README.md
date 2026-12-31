# Online Reservation System

A desktop app for booking and cancelling train tickets.

**Stack:** Java 17, Swing (FlatLaf theme), JDBC, SQLite

| Login | Train search |
| --- | --- |
| ![Login](screenshots/login.png) | ![Train search](screenshots/search.png) |
| **Passenger details** | **My bookings** |
| ![Passenger details](screenshots/booking-validation.png) | ![My bookings](screenshots/my-bookings.png) |
| **Cancel by PNR** | **Admin: all bookings** |
| ![Cancel by PNR](screenshots/ticket.png) | ![All bookings](screenshots/admin-bookings.png) |

## Features

- Login that rejects wrong details
- Search by stations, date and class, then choose a train; or book straight from a train number
- Booking form that fills in the train name and stations from the train number
- Live route map that highlights the chosen journey
- Checks for empty fields, impossible dates and invalid train numbers
- Unique PNR and a confirmation dialog for each booking
- Fetch a booking by PNR, then cancel it after an "Are you sure?" dialog
- My bookings, with upcoming and past journeys
- Profile page to change name and password
- Admin account that sees every booking and the train list

## Run it

You need JDK 17 or newer and Maven.

```bash
mvn package
java -jar target/reservation.jar
```

Log in as a passenger with `demo` / `demo1234`, or as the admin with `admin` / `admin1234`. Change both passwords on the Profile page before real use. Sample trains: 12727, 12805, 12951, 12301, 12621, 12639.

The app creates `reservations.db` in the folder you start it from. No database server is needed. `mvn package` also runs the tests.

## Structure

```text
src/main/
  java/com/oibsip/reservation/
    backend/     login, trains, bookings, database access
    frontend/    pages, shared form parts, theme
  resources/     schema.sql and the background photo (see ../PHOTOS.md)
```

## Internship

Oasis Infobyte (AICTE OIB-SIP): Java Development, Task 1.

## Internship

Oasis Infobyte (AICTE OIB-SIP): Java Development, Task 1.
