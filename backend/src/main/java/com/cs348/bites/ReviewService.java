package com.cs348.bites;

import com.cs348.bites.Models.Report;
import com.cs348.bites.Models.ReviewFilter;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ReviewService {
    private final ReviewRepository reviews;

    public ReviewService(ReviewRepository reviews) {
        this.reviews = reviews;
    }

    @Transactional(readOnly = true, isolation = Isolation.REPEATABLE_READ)
    public Report report(ReviewFilter f) {
        return new Report(reviews.search(f), reviews.stats(f));
    }
}
