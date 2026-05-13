package com.ecommerce.service;

import com.ecommerce.dao.ReviewDAO;
import com.ecommerce.model.Review;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

public class ReviewService {

    private static final Logger    logger    = LoggerFactory.getLogger(ReviewService.class);
    private final        ReviewDAO reviewDAO = new ReviewDAO();

    public boolean addReview(int userId, int productId, int rating, String comment) {

        if (rating < 1 || rating > 5) {
            logger.warn("Rating غير صحيح: {}", rating);
            return false;
        }

        if (comment == null || comment.isBlank()) {
            logger.warn("Comment فاضي");
            return false;
        }

        Review review = new Review(userId, productId, rating, comment);
        return reviewDAO.addReview(review);
    }

    public List<Review> getAllReviews() {
        return reviewDAO.getAllReviews();
    }
}