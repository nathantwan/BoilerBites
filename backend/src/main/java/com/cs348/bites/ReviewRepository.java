package com.cs348.bites;

import com.cs348.bites.Models.*;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Repository
public class ReviewRepository {
    private final NamedParameterJdbcTemplate jdbc;

    public ReviewRepository(NamedParameterJdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    private static final String SELECT = """
            SELECT rv.review_id, u.user_id, u.username, v.venue_id, v.name AS venue_name,
                   vt.name AS venue_type, c.name AS cuisine, v.area, v.price_level,
                   v.accepts_dining_dollars, rv.meal_period_id, mp.name AS meal_period,
                   rv.occasion_id, oc.name AS occasion, rv.score, rv.visit_date, rv.notes
            """;

    private static final String FROM = """
             FROM reviews rv
             JOIN users u ON u.user_id = rv.user_id
             JOIN venues v ON v.venue_id = rv.venue_id
             JOIN venue_types vt ON vt.type_id = v.type_id
             JOIN cuisines c ON c.cuisine_id = v.cuisine_id
             JOIN meal_periods mp ON mp.meal_period_id = rv.meal_period_id
             JOIN occasions oc ON oc.occasion_id = rv.occasion_id
            """;

    private static final RowMapper<ReviewRow> ROW_MAPPER = (rs, i) -> new ReviewRow(
            rs.getInt("review_id"), rs.getInt("user_id"), rs.getString("username"),
            rs.getInt("venue_id"), rs.getString("venue_name"), rs.getString("venue_type"),
            rs.getString("cuisine"), rs.getString("area"), rs.getInt("price_level"),
            rs.getBoolean("accepts_dining_dollars"), rs.getInt("meal_period_id"),
            rs.getString("meal_period"), rs.getInt("occasion_id"), rs.getString("occasion"),
            rs.getDouble("score"),
            rs.getDate("visit_date").toLocalDate(), rs.getString("notes"));

    // ---------- Requirement 2: filtered report (all values bound as named parameters) ----------

    /** Appends one AND clause per non-null filter. User input only ever goes into parameters. */
    private String buildWhere(ReviewFilter f, MapSqlParameterSource p) {
        StringBuilder sb = new StringBuilder(" WHERE 1=1");
        if (f.minScore() != null)     { sb.append(" AND rv.score >= :minScore");        p.addValue("minScore", f.minScore()); }
        if (f.maxScore() != null)     { sb.append(" AND rv.score <= :maxScore");        p.addValue("maxScore", f.maxScore()); }
        if (f.minPrice() != null)     { sb.append(" AND v.price_level >= :minPrice");   p.addValue("minPrice", f.minPrice()); }
        if (f.maxPrice() != null)     { sb.append(" AND v.price_level <= :maxPrice");   p.addValue("maxPrice", f.maxPrice()); }
        if (f.from() != null)         { sb.append(" AND rv.visit_date >= :fromDate");   p.addValue("fromDate", f.from()); }
        if (f.to() != null)           { sb.append(" AND rv.visit_date <= :toDate");     p.addValue("toDate", f.to()); }
        if (f.typeId() != null)       { sb.append(" AND v.type_id = :typeId");          p.addValue("typeId", f.typeId()); }
        if (f.cuisineId() != null)    { sb.append(" AND v.cuisine_id = :cuisineId");    p.addValue("cuisineId", f.cuisineId()); }
        if (f.area() != null && !f.area().isBlank()) {
            sb.append(" AND v.area = :area");
            p.addValue("area", f.area());
        }
        if (f.mealPeriodId() != null) { sb.append(" AND rv.meal_period_id = :mealPeriodId"); p.addValue("mealPeriodId", f.mealPeriodId()); }
        if (f.diningDollars() != null){ sb.append(" AND v.accepts_dining_dollars = :diningDollars"); p.addValue("diningDollars", f.diningDollars()); }
        if (f.userId() != null)       { sb.append(" AND rv.user_id = :userId");         p.addValue("userId", f.userId()); }
        if (f.occasionId() != null)   { sb.append(" AND rv.occasion_id = :occasionId"); p.addValue("occasionId", f.occasionId()); }
        return sb.toString();
    }

    @Transactional(readOnly = true)
    public List<ReviewRow> search(ReviewFilter f) {
        MapSqlParameterSource p = new MapSqlParameterSource();
        String sql = SELECT + FROM + buildWhere(f, p) + " ORDER BY rv.score DESC, rv.visit_date DESC";
        return jdbc.query(sql, p, ROW_MAPPER);
    }

    @Transactional(readOnly = true)
    public ReportStats stats(ReviewFilter f) {
        MapSqlParameterSource p = new MapSqlParameterSource();
        String sql = "SELECT COUNT(*) AS cnt, AVG(rv.score) AS avg_score, MIN(rv.score) AS min_score, "
                + "MAX(rv.score) AS max_score" + FROM + buildWhere(f, p);
        return jdbc.queryForObject(sql, p, (rs, i) -> {
            long cnt = rs.getLong("cnt");
            if (cnt == 0) return new ReportStats(0, null, null, null);
            return new ReportStats(cnt, round(rs.getDouble("avg_score")),
                    rs.getDouble("min_score"), rs.getDouble("max_score"));
        });
    }

    private static double round(double v) {
        return Math.round(v * 100.0) / 100.0;
    }

    // ---------- Occasion-based discovery: rank venues for an occasion ----------

    private static final RowMapper<DiscoverRow> DISCOVER_MAPPER = (rs, i) -> new DiscoverRow(
            rs.getInt("venue_id"), rs.getString("venue_name"), rs.getString("venue_type"),
            rs.getString("cuisine"), rs.getString("area"), rs.getInt("price_level"),
            rs.getBoolean("accepts_dining_dollars"), rs.getDouble("avg_score"),
            rs.getLong("review_count"));

    /** Venues ranked by average score among reviews tagged with the chosen occasion. */
    @Transactional(readOnly = true, isolation = Isolation.READ_COMMITTED)
    public List<DiscoverRow> discover(int occasionId, Integer maxPrice, String area,
                                      Boolean diningDollars, int minReviews, int limit) {
        MapSqlParameterSource p = new MapSqlParameterSource()
                .addValue("occasionId", occasionId)
                .addValue("minReviews", minReviews)
                .addValue("limit", limit);
        StringBuilder sql = new StringBuilder("""
                SELECT v.venue_id, v.name AS venue_name, vt.name AS venue_type, c.name AS cuisine,
                       v.area, v.price_level, v.accepts_dining_dollars,
                       ROUND(AVG(rv.score), 2) AS avg_score, COUNT(*) AS review_count
                FROM reviews rv
                JOIN venues v ON v.venue_id = rv.venue_id
                JOIN venue_types vt ON vt.type_id = v.type_id
                JOIN cuisines c ON c.cuisine_id = v.cuisine_id
                WHERE rv.occasion_id = :occasionId
                """);
        if (maxPrice != null) { sql.append(" AND v.price_level <= :maxPrice"); p.addValue("maxPrice", maxPrice); }
        if (area != null && !area.isBlank()) { sql.append(" AND v.area = :area"); p.addValue("area", area); }
        if (diningDollars != null) { sql.append(" AND v.accepts_dining_dollars = :diningDollars"); p.addValue("diningDollars", diningDollars); }
        sql.append("""
                 GROUP BY v.venue_id, v.name, vt.name, c.name, v.area, v.price_level, v.accepts_dining_dollars
                 HAVING COUNT(*) >= :minReviews
                 ORDER BY avg_score DESC, review_count DESC, v.name
                 LIMIT :limit
                """);
        return jdbc.query(sql.toString(), p, DISCOVER_MAPPER);
    }

    // ---------- Requirement 1: insert / update / delete on reviews ----------

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public int insert(ReviewRequest r) {
        KeyHolder keys = new GeneratedKeyHolder();
        jdbc.update("""
                INSERT INTO reviews (user_id, venue_id, meal_period_id, occasion_id, score, visit_date, notes)
                VALUES (:userId, :venueId, :mealPeriodId, :occasionId, :score, :visitDate, :notes)
                """, params(r), keys, new String[]{"review_id"});
        return keys.getKey().intValue();
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public boolean update(int id, ReviewRequest r) {
        MapSqlParameterSource p = params(r).addValue("id", id);
        return jdbc.update("""
                UPDATE reviews
                SET user_id = :userId, venue_id = :venueId, meal_period_id = :mealPeriodId,
                    occasion_id = :occasionId, score = :score, visit_date = :visitDate, notes = :notes
                WHERE review_id = :id
                """, p) > 0;
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public boolean delete(int id) {
        return jdbc.update("DELETE FROM reviews WHERE review_id = :id",
                new MapSqlParameterSource("id", id)) > 0;
    }

    private MapSqlParameterSource params(ReviewRequest r) {
        return new MapSqlParameterSource()
                .addValue("userId", r.userId())
                .addValue("venueId", r.venueId())
                .addValue("mealPeriodId", r.mealPeriodId())
                .addValue("occasionId", r.occasionId())
                .addValue("score", r.score())
                .addValue("visitDate", r.visitDate())
                .addValue("notes", r.notes() == null || r.notes().isBlank() ? null : r.notes());
    }
}
