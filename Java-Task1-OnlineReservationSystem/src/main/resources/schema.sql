CREATE TABLE IF NOT EXISTS users (
  username      TEXT PRIMARY KEY COLLATE NOCASE,
  password_hash TEXT NOT NULL,
  role          TEXT NOT NULL DEFAULT 'USER',
  full_name     TEXT NOT NULL DEFAULT ''
);

-- route: station names in travel order, separated by '|'
CREATE TABLE IF NOT EXISTS trains (
  number INTEGER PRIMARY KEY,
  name   TEXT NOT NULL,
  route  TEXT NOT NULL
);

CREATE TABLE IF NOT EXISTS reservations (
  pnr          TEXT PRIMARY KEY,
  username     TEXT NOT NULL REFERENCES users(username),
  passenger    TEXT NOT NULL,
  train_number INTEGER NOT NULL REFERENCES trains(number),
  class_type   TEXT NOT NULL,
  journey_date TEXT NOT NULL,
  source       TEXT NOT NULL,
  destination  TEXT NOT NULL
);

-- Sample trains. Routes are shortened for the demo.
INSERT OR IGNORE INTO trains (number, name, route) VALUES
  (12727, 'Godavari Express',      'Visakhapatnam|Rajahmundry|Vijayawada|Warangal|Hyderabad'),
  (12805, 'Janmabhoomi Express',   'Visakhapatnam|Rajahmundry|Vijayawada|Guntur|Lingampalli'),
  (12951, 'Mumbai Rajdhani',       'Mumbai Central|Surat|Vadodara|Kota|New Delhi'),
  (12301, 'Howrah Rajdhani',       'Howrah|Dhanbad|Gaya|Prayagraj|New Delhi'),
  (12621, 'Tamil Nadu Express',    'Chennai Central|Vijayawada|Nagpur|Bhopal|New Delhi'),
  (12639, 'Brindavan Express',     'Chennai Central|Katpadi|Jolarpettai|Bengaluru');
