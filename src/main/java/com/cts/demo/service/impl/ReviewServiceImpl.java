package com.cts.demo.service.impl;

import com.cts.demo.dao.ReviewDao;
import com.cts.demo.exception.review.InvalidReviewException;
import com.cts.demo.exception.review.ReviewNotFoundException;
import com.cts.demo.exception.review.ReviewOperationException;
import com.cts.demo.model.Review;
import com.cts.demo.service.ReviewService;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Service implementation for managing review-related operations.
 * <p>
 * Handles business logic for adding, retrieving, and moderating reviews.
 */
@Service
public class ReviewServiceImpl implements ReviewService {

    private final ReviewDao reviewDao;

    /**
     * Constructor-based injection of ReviewDao.
     *
     * @param reviewDao DAO for review operations
     */
    public ReviewServiceImpl(ReviewDao reviewDao) {
        this.reviewDao = reviewDao;
    }

    /**
     * Adds or updates a review.
     *
     * @param review the review object
     * @return number of rows affected
     * @throws InvalidReviewException   if review is null
     * @throws ReviewOperationException if save operation fails
     */
    @Override
    public int addReview(Review review) {

        if (review == null) {
            throw new InvalidReviewException("Review cannot be null");
        }

        int rows = reviewDao.saveReview(review);

        if (rows == 0) {
            throw new ReviewOperationException("Failed to save review");
        }

        return rows;
    }

    /**
     * Retrieves all reviews for a given book ID.
     *
     * @param bookId the book identifier
     * @return list of reviews
     * @throws ReviewNotFoundException if no reviews exist
     */
    @Override
    public List<Review> getReviewsForBook(int bookId) {

        List<Review> reviews = reviewDao.findByBookId(bookId);

        if (reviews == null || reviews.isEmpty()) {
            throw new ReviewNotFoundException("No reviews found for bookId: " + bookId);
        }

        return reviews;
    }

    /**
     * Retrieves all reviews submitted by a specific user.
     *
     * @param userId the user identifier
     * @return list of reviews
     * @throws ReviewNotFoundException if no reviews exist
     */
    @Override
    public List<Review> findByUserId(int userId) {

        List<Review> reviews = reviewDao.findByUserId(userId);

        if (reviews == null || reviews.isEmpty()) {
            throw new ReviewNotFoundException("No reviews found for userId: " + userId);
        }

        return reviews;
    }

    /**
     * Updates (moderates) a review comment.
     *
     * @param reviewId review ID
     * @param comment  updated comment
     * @return number of rows affected
     * @throws InvalidReviewException  if comment is empty
     * @throws ReviewNotFoundException if review does not exist
     */
    @Override
    public int moderateReview(int reviewId, String comment) {

        if (comment == null || comment.trim().isEmpty()) {
            throw new InvalidReviewException("Comment cannot be empty");
        }

        int rows = reviewDao.moderateReview(reviewId, comment);

        if (rows == 0) {
            throw new ReviewNotFoundException("Review not found with id: " + reviewId);
        }

        return rows;
    }

    /**
     * Retrieves all reviews in the system.
     *
     * @return list of reviews
     * @throws ReviewOperationException if no reviews are available
     */
    @Override
    public List<Review> findAll() {

        List<Review> reviews = reviewDao.findAll();

        if (reviews == null || reviews.isEmpty()) {
            throw new ReviewOperationException("No reviews found");
        }

        return reviews;
    }
}