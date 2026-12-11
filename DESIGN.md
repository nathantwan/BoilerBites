# Boiler Bites: Database Design (MySQL 8, InnoDB)

| Table | Columns | Primary key | Foreign keys | Other constraints |
|---|---|---|---|---|
| users | user_id, username, email, created_at | user_id | none | UNIQUE(username), UNIQUE(email) |
| cuisines | cuisine_id, name | cuisine_id | none | UNIQUE(name) |
| venue_types | type_id, name | type_id | none | UNIQUE(name) |
| meal_periods | meal_period_id, name | meal_period_id | none | UNIQUE(name) |
| occasions | occasion_id, name | occasion_id | none | UNIQUE(name) |
| venues | venue_id, name, type_id, cuisine_id, area, address, price_level, accepts_dining_dollars | venue_id | type_id -> venue_types(type_id); cuisine_id -> cuisines(cuisine_id) | CHECK price_level BETWEEN 1 AND 4 |
| reviews | review_id, user_id, venue_id, meal_period_id, occasion_id, score, visit_date, notes | review_id | user_id -> users(user_id) ON DELETE CASCADE; venue_id -> venues(venue_id) ON DELETE CASCADE; meal_period_id -> meal_periods(meal_period_id); occasion_id -> occasions(occasion_id) | UNIQUE(user_id, venue_id); CHECK score BETWEEN 0 AND 10 |

Venues are dining courts, On-the-GO! locations, campus retail, coffee shops, and off-campus restaurants around Purdue.
Occasions (Study Session, Date Night, Group Hangout, Quick Bite, Late Night, Parents Visiting) tag what each visit was for.

Requirement 1 (insert/update/delete): `reviews` (main table).
Requirement 2 (report): reviews joined with users, venues, venue_types, cuisines, meal_periods, occasions. Filters: score range, price range, visit date range, venue type, cuisine, area, meal, occasion, accepts Dining Dollars, user. Statistics: count, average/min/max score.
Occasion discovery: pick an occasion (plus optional max price, area, Dining Dollars) and venues are ranked by average score of reviews tagged with that occasion (GROUP BY venue, ORDER BY average).
Dropdowns built from: cuisines, venue_types, meal_periods, occasions, users, `SELECT DISTINCT area FROM venues`, venues join venue_types.

Full DDL: backend/src/main/resources/schema.sql
