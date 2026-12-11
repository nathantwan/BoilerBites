package com.cs348.bites;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.util.List;

public final class Models {
    private Models() {}

    /** id + display name, used for dropdowns (cuisines, users, venue types, meal periods). */
    public record Option(int id, String name) {}

    public record VenueOption(int id, String name, String type, String area) {}

    /** One row of the report. */
    public record ReviewRow(int reviewId, int userId, String username, int venueId, String venueName,
                            String venueType, String cuisine, String area, int priceLevel,
                            boolean acceptsDiningDollars, int mealPeriodId, String mealPeriod,
                            int occasionId, String occasion, double score, LocalDate visitDate, String notes) {}

    /** One venue in the occasion-based discovery results. */
    public record DiscoverRow(int venueId, String venueName, String venueType, String cuisine,
                              String area, int priceLevel, boolean acceptsDiningDollars,
                              double avgScore, long reviewCount) {}

    public record ReportStats(long count, Double avgScore, Double minScore, Double maxScore) {}

    public record Report(List<ReviewRow> rows, ReportStats stats) {}

    /** Filters for the report; any null field is ignored. */
    public record ReviewFilter(Double minScore, Double maxScore, Integer minPrice, Integer maxPrice,
                               LocalDate from, LocalDate to, Integer typeId, Integer cuisineId,
                               String area, Integer mealPeriodId, Boolean diningDollars,
                               Integer userId, Integer occasionId) {}

    /** Body of POST/PUT /api/reviews. */
    public record ReviewRequest(
            @NotNull(message = "User is required") Integer userId,
            @NotNull(message = "Venue is required") Integer venueId,
            @NotNull(message = "Meal period is required") Integer mealPeriodId,
            @NotNull(message = "Occasion is required") Integer occasionId,
            @NotNull(message = "Score is required")
            @DecimalMin(value = "0.0", message = "Score must be between 0 and 10")
            @DecimalMax(value = "10.0", message = "Score must be between 0 and 10") Double score,
            @NotNull(message = "Visit date is required") LocalDate visitDate,
            @Size(max = 500, message = "Notes must be at most 500 characters") String notes) {}
}
