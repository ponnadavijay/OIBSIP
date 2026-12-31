# Digital Library

A library website. Members search, borrow, return and reserve books; the admin manages books, members, loans, fines and queries.

**Stack:** Java 17, Spring Boot, SQLite, HTML, CSS, JavaScript

| Catalogue | My books |
| --- | --- |
| ![Catalogue](screenshots/catalogue.png) | ![My books](screenshots/my-books.png) |

![Admin book list](screenshots/admin-books.png)

## Features

**Member**
- Register and log in
- Browse by category, and search by title or author
- Borrow and return books, with stock updated each time
- Automatic fine of ₹5 a day after the due date
- Reserve a book that is out on loan
- Send a query to the library

**Admin**
- Add, edit and delete books
- See every loan with its due date
- Mark fines as paid
- View and manage members
- Read queries

Loans last 14 days and each member can hold 3 books. Change these in `backend/src/main/resources/application.yml`.

## Run it

You need JDK 17 or newer and Maven.

```bash
cd backend
mvn package
java -jar target/library.jar
```

Open http://localhost:8080. The backend also serves the `frontend` folder, so start it from `backend`.

The admin email is `admin@library.local`. A password is generated and printed in the terminal on the first start. To choose your own, set `LIBRARY_ADMIN_PASSWORD` before that first start.

`mvn package` also runs the tests.

## Structure

```text
backend/src/main/java/com/oibsip/library/
  app/features/         auth, members, books, loans, reservations, queries
  app/shared/           error handling
  config/               security, settings, starting data
frontend/src/
  styles/global.css     global styles
  main.js               starts the site
  app/
    routes.js           page routes
    features/           auth, catalogue, loans, contact, admin
    shared/             requests, session, forms, tables
```
