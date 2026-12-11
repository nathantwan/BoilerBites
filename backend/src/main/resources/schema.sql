DROP TABLE IF EXISTS reviews;
DROP TABLE IF EXISTS venues;
DROP TABLE IF EXISTS venue_types;
DROP TABLE IF EXISTS meal_periods;
DROP TABLE IF EXISTS occasions;
DROP TABLE IF EXISTS cuisines;
DROP TABLE IF EXISTS users;

CREATE TABLE users (
  user_id INT AUTO_INCREMENT PRIMARY KEY,
  username VARCHAR(50) NOT NULL UNIQUE,
  email VARCHAR(100) NOT NULL UNIQUE,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE cuisines (
  cuisine_id INT AUTO_INCREMENT PRIMARY KEY,
  name VARCHAR(50) NOT NULL UNIQUE
);

CREATE TABLE venue_types (
  type_id INT AUTO_INCREMENT PRIMARY KEY,
  name VARCHAR(50) NOT NULL UNIQUE
);

CREATE TABLE meal_periods (
  meal_period_id INT AUTO_INCREMENT PRIMARY KEY,
  name VARCHAR(30) NOT NULL UNIQUE
);

CREATE TABLE occasions (
  occasion_id INT AUTO_INCREMENT PRIMARY KEY,
  name VARCHAR(50) NOT NULL UNIQUE
);

CREATE TABLE venues (
  venue_id INT AUTO_INCREMENT PRIMARY KEY,
  name VARCHAR(100) NOT NULL,
  type_id INT NOT NULL,
  cuisine_id INT NOT NULL,
  area VARCHAR(50) NOT NULL,
  address VARCHAR(150),
  price_level TINYINT NOT NULL,
  accepts_dining_dollars BOOLEAN NOT NULL DEFAULT FALSE,
  CONSTRAINT fk_venues_type FOREIGN KEY (type_id) REFERENCES venue_types(type_id),
  CONSTRAINT fk_venues_cuisine FOREIGN KEY (cuisine_id) REFERENCES cuisines(cuisine_id),
  CONSTRAINT chk_price_level CHECK (price_level BETWEEN 1 AND 4)
);

CREATE TABLE reviews (
  review_id INT AUTO_INCREMENT PRIMARY KEY,
  user_id INT NOT NULL,
  venue_id INT NOT NULL,
  meal_period_id INT NOT NULL,
  occasion_id INT NOT NULL,
  score DECIMAL(3,1) NOT NULL,
  visit_date DATE NOT NULL,
  notes VARCHAR(500),
  CONSTRAINT fk_reviews_user FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE,
  CONSTRAINT fk_reviews_venue FOREIGN KEY (venue_id) REFERENCES venues(venue_id) ON DELETE CASCADE,
  CONSTRAINT fk_reviews_meal FOREIGN KEY (meal_period_id) REFERENCES meal_periods(meal_period_id),
  CONSTRAINT fk_reviews_occasion FOREIGN KEY (occasion_id) REFERENCES occasions(occasion_id),
  CONSTRAINT uq_user_venue UNIQUE (user_id, venue_id),
  CONSTRAINT chk_score CHECK (score BETWEEN 0 AND 10)
);

-- Meaningful indexes for the filtered report and occasion discovery queries.
CREATE INDEX idx_venues_type_cuisine ON venues(type_id, cuisine_id);
CREATE INDEX idx_venues_area_price_dining ON venues(area, price_level, accepts_dining_dollars);
CREATE INDEX idx_reviews_score_date ON reviews(score, visit_date);
CREATE INDEX idx_reviews_visit_date ON reviews(visit_date);
CREATE INDEX idx_reviews_meal_occasion ON reviews(meal_period_id, occasion_id);
CREATE INDEX idx_reviews_occasion_venue_score ON reviews(occasion_id, venue_id, score);
