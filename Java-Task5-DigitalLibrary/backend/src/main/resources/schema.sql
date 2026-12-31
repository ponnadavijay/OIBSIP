CREATE TABLE IF NOT EXISTS members (
  id            INTEGER PRIMARY KEY AUTOINCREMENT,
  name          TEXT NOT NULL,
  email         TEXT NOT NULL UNIQUE,
  password_hash TEXT NOT NULL,
  role          TEXT NOT NULL CHECK (role IN ('ADMIN', 'USER')),
  active        INTEGER NOT NULL DEFAULT 1
);

CREATE TABLE IF NOT EXISTS books (
  id        INTEGER PRIMARY KEY AUTOINCREMENT,
  title     TEXT NOT NULL,
  author    TEXT NOT NULL,
  isbn      TEXT NOT NULL UNIQUE,
  category  TEXT NOT NULL,
  quantity  INTEGER NOT NULL CHECK (quantity >= 0),
  available INTEGER NOT NULL CHECK (available BETWEEN 0 AND quantity)
);

-- The title is copied so loan history survives when a book is deleted.
-- fine is in rupees and is fixed when the book comes back.
CREATE TABLE IF NOT EXISTS loans (
  id          INTEGER PRIMARY KEY AUTOINCREMENT,
  book_id     INTEGER REFERENCES books(id) ON DELETE SET NULL,
  book_title  TEXT NOT NULL,
  member_id   INTEGER NOT NULL REFERENCES members(id),
  issued_on   TEXT NOT NULL,
  due_on      TEXT NOT NULL,
  returned_on TEXT,
  fine        INTEGER NOT NULL DEFAULT 0,
  fine_paid   INTEGER NOT NULL DEFAULT 0
);
CREATE UNIQUE INDEX IF NOT EXISTS one_open_loan ON loans (book_id, member_id) WHERE returned_on IS NULL;

-- Waiting list. The lowest id is first in line.
CREATE TABLE IF NOT EXISTS reservations (
  id        INTEGER PRIMARY KEY AUTOINCREMENT,
  book_id   INTEGER NOT NULL REFERENCES books(id) ON DELETE CASCADE,
  member_id INTEGER NOT NULL REFERENCES members(id),
  UNIQUE (book_id, member_id)
);

CREATE TABLE IF NOT EXISTS queries (
  id         INTEGER PRIMARY KEY AUTOINCREMENT,
  member_id  INTEGER NOT NULL REFERENCES members(id),
  subject    TEXT NOT NULL,
  message    TEXT NOT NULL,
  created_on TEXT NOT NULL
);
