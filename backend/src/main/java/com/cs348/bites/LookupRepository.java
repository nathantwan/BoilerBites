package com.cs348.bites;

import com.cs348.bites.Models.Option;
import com.cs348.bites.Models.VenueOption;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;

/** Queries that fill the dropdowns. Nothing is hard-coded in the UI. */
@Repository
public class LookupRepository {
    private final JdbcTemplate jdbc;

    public LookupRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public List<Option> cuisines() {
        return jdbc.query("SELECT cuisine_id, name FROM cuisines ORDER BY name",
                (rs, i) -> new Option(rs.getInt("cuisine_id"), rs.getString("name")));
    }

    public List<Option> venueTypes() {
        return jdbc.query("SELECT type_id, name FROM venue_types ORDER BY type_id",
                (rs, i) -> new Option(rs.getInt("type_id"), rs.getString("name")));
    }

    public List<Option> mealPeriods() {
        return jdbc.query("SELECT meal_period_id, name FROM meal_periods ORDER BY meal_period_id",
                (rs, i) -> new Option(rs.getInt("meal_period_id"), rs.getString("name")));
    }

    public List<Option> occasions() {
        return jdbc.query("SELECT occasion_id, name FROM occasions ORDER BY occasion_id",
                (rs, i) -> new Option(rs.getInt("occasion_id"), rs.getString("name")));
    }

    public List<Option> users() {
        return jdbc.query("SELECT user_id, username FROM users ORDER BY username",
                (rs, i) -> new Option(rs.getInt("user_id"), rs.getString("username")));
    }

    public List<String> areas() {
        return jdbc.queryForList("SELECT DISTINCT area FROM venues ORDER BY area", String.class);
    }

    public List<VenueOption> venues() {
        return jdbc.query("""
                SELECT v.venue_id, v.name, vt.name AS type_name, v.area
                FROM venues v JOIN venue_types vt ON vt.type_id = v.type_id
                ORDER BY v.name
                """,
                (rs, i) -> new VenueOption(rs.getInt("venue_id"), rs.getString("name"),
                        rs.getString("type_name"), rs.getString("area")));
    }
}
