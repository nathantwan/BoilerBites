package com.cs348.bites;

import com.cs348.bites.Models.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.method.annotation.HandlerMethodValidationException;

import jakarta.validation.ConstraintViolationException;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Validated
@RestController
@RequestMapping("/api")
public class ApiController {
    private final ReviewRepository reviews;
    private final LookupRepository lookups;
    private final ReviewService reviewService;

    public ApiController(ReviewRepository reviews, LookupRepository lookups, ReviewService reviewService) {
        this.reviews = reviews;
        this.lookups = lookups;
        this.reviewService = reviewService;
    }

    // ---------- dropdown data (built from the database) ----------
    @GetMapping("/cuisines")      public List<Option> cuisines() { return lookups.cuisines(); }
    @GetMapping("/venue-types")   public List<Option> venueTypes() { return lookups.venueTypes(); }
    @GetMapping("/meal-periods")  public List<Option> mealPeriods() { return lookups.mealPeriods(); }
    @GetMapping("/occasions")     public List<Option> occasions() { return lookups.occasions(); }
    @GetMapping("/users")         public List<Option> users() { return lookups.users(); }
    @GetMapping("/areas")         public List<String> areas() { return lookups.areas(); }
    @GetMapping("/venues")        public List<VenueOption> venues() { return lookups.venues(); }

    // ---------- Requirement 2: report ----------
    @GetMapping("/reviews")
    public Report report(@RequestParam(required = false) @DecimalMin("0.0") @DecimalMax("10.0") Double minScore,
                         @RequestParam(required = false) @DecimalMin("0.0") @DecimalMax("10.0") Double maxScore,
                         @RequestParam(required = false) @Min(1) @Max(4) Integer minPrice,
                         @RequestParam(required = false) @Min(1) @Max(4) Integer maxPrice,
                         @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
                         @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
                         @RequestParam(required = false) Integer typeId,
                         @RequestParam(required = false) Integer cuisineId,
                         @RequestParam(required = false) @Size(max = 50) String area,
                         @RequestParam(required = false) Integer mealPeriodId,
                         @RequestParam(required = false) Boolean diningDollars,
                         @RequestParam(required = false) Integer userId,
                         @RequestParam(required = false) Integer occasionId) {
        ReviewFilter f = new ReviewFilter(minScore, maxScore, minPrice, maxPrice, from, to,
                typeId, cuisineId, area, mealPeriodId, diningDollars, userId, occasionId);
        return reviewService.report(f);
    }

    // ---------- Occasion-based discovery ----------
    @GetMapping("/discover")
    public List<DiscoverRow> discover(@RequestParam Integer occasionId,
                                      @RequestParam(required = false) Integer maxPrice,
                                      @RequestParam(required = false) String area,
                                      @RequestParam(required = false) Boolean diningDollars,
                                      @RequestParam(defaultValue = "1") Integer minReviews,
                                      @RequestParam(defaultValue = "10") Integer limit) {
        return reviews.discover(occasionId, maxPrice, area, diningDollars,
                Math.max(1, minReviews), Math.min(Math.max(1, limit), 50));
    }

    // ---------- Requirement 1: insert / update / delete ----------
    @PostMapping("/reviews")
    public ResponseEntity<Map<String, Integer>> create(@Valid @RequestBody ReviewRequest r) {
        int id = reviews.insert(r);
        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of("reviewId", id));
    }

    @PutMapping("/reviews/{id}")
    public ResponseEntity<Void> update(@PathVariable int id, @Valid @RequestBody ReviewRequest r) {
        return reviews.update(id, r) ? ResponseEntity.noContent().build() : ResponseEntity.notFound().build();
    }

    @DeleteMapping("/reviews/{id}")
    public ResponseEntity<Void> delete(@PathVariable int id) {
        return reviews.delete(id) ? ResponseEntity.noContent().build() : ResponseEntity.notFound().build();
    }

    // ---------- error handling ----------
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<String> invalid(MethodArgumentNotValidException e) {
        String msg = e.getBindingResult().getFieldErrors().stream()
                .findFirst().map(fe -> fe.getDefaultMessage()).orElse("Invalid input");
        return ResponseEntity.badRequest().body(msg);
    }

    @ExceptionHandler(DuplicateKeyException.class)
    public ResponseEntity<String> duplicate(DuplicateKeyException e) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body("That user already reviewed this venue.");
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<String> integrity(DataIntegrityViolationException e) {
        return ResponseEntity.badRequest().body("Invalid user, venue, meal period, or occasion.");
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<String> constraintViolation(ConstraintViolationException e) {
        String msg = e.getConstraintViolations().stream()
                .findFirst()
                .map(v -> v.getMessage())
                .orElse("Invalid filter parameter");
        return ResponseEntity.badRequest().body(msg);
    }

    @ExceptionHandler(HandlerMethodValidationException.class)
    public ResponseEntity<String> handlerMethodValidation(HandlerMethodValidationException e) {
        return ResponseEntity.badRequest().body("Invalid filter parameter");
    }
}
