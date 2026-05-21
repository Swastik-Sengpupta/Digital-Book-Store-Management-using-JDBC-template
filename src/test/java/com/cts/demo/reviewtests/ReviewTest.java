package com.cts.demo.reviewtests;

import com.cts.demo.dao.ReviewDao;
import com.cts.demo.exception.review.InvalidReviewException;
import com.cts.demo.exception.review.ReviewNotFoundException;
import com.cts.demo.exception.review.ReviewOperationException;
import com.cts.demo.model.Review;
import com.cts.demo.service.impl.ReviewServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for {@link ReviewServiceImpl}.
 *
 * This class validates review-related operations such as
 * adding, retrieving, and moderating reviews, including
 * success and failure scenarios.
 */
@ExtendWith(MockitoExtension.class)
class ReviewTest {

    @Mock
    private ReviewDao reviewDao;

    @InjectMocks
    private ReviewServiceImpl reviewService;

    private Review review;

    /**
     * Initializes a sample review before each test execution.
     */
    @BeforeEach
    void setUp() {
        review = new Review();
        review.setReviewId(1);
        review.setBookId(10);
        review.setUserId(100);
        review.setRating(5);
        review.setComment("Excellent book");
    }

    /**
     * Verifies that a review is successfully saved
     * and correct number of rows is returned.
     */
    @Test
    void addReview_shouldReturnRowsInserted() {
        when(reviewDao.saveReview(review)).thenReturn(1);

        int result = reviewService.addReview(review);

        assertEquals(1, result);
        verify(reviewDao).saveReview(review);
    }

    /**
     * Verifies that an exception is thrown when
     * the review save operation fails.
     */
    @Test
    void addReview_shouldThrowException_whenSaveFails() {
        when(reviewDao.saveReview(review)).thenReturn(0);

        assertThrows(
                ReviewOperationException.class,
                () -> reviewService.addReview(review)
        );
    }

    /**
     * Verifies that an exception is thrown when
     * a null review is provided.
     */
    @Test
    void addReview_shouldThrowException_whenReviewIsNull() {
        assertThrows(
                InvalidReviewException.class,
                () -> reviewService.addReview(null)
        );
    }

    /**
     * Verifies that reviews are returned for a given book ID.
     */
    @Test
    void getReviewsForBook_shouldReturnReviewList() {
        when(reviewDao.findByBookId(10)).thenReturn(List.of(review));

        List<Review> result = reviewService.getReviewsForBook(10);

        assertEquals(1, result.size());
        assertEquals(10, result.get(0).getBookId());
    }

    /**
     * Verifies that an exception is thrown when
     * no reviews are found for a book.
     */
    @Test
    void getReviewsForBook_shouldThrowException_whenEmpty() {
        when(reviewDao.findByBookId(10)).thenReturn(List.of());

        assertThrows(
                ReviewNotFoundException.class,
                () -> reviewService.getReviewsForBook(10)
        );
    }

    /**
     * Verifies that reviews are returned for a given user ID.
     */
    @Test
    void findByUserId_shouldReturnReviewList() {
        when(reviewDao.findByUserId(100)).thenReturn(List.of(review));

        List<Review> result = reviewService.findByUserId(100);

        assertEquals(1, result.size());
        assertEquals(100, result.get(0).getUserId());
    }

    /**
     * Verifies that an exception is thrown when
     * no reviews are found for a user.
     */
    @Test
    void findByUserId_shouldThrowException_whenEmpty() {
        when(reviewDao.findByUserId(100)).thenReturn(List.of());

        assertThrows(
                ReviewNotFoundException.class,
                () -> reviewService.findByUserId(100)
        );
    }

    /**
     * Verifies that a review is successfully updated during moderation.
     */
    @Test
    void moderateReview_shouldReturnRowsUpdated() {
        when(reviewDao.moderateReview(1, "Updated Comment")).thenReturn(1);

        int result = reviewService.moderateReview(1, "Updated Comment");

        assertEquals(1, result);
        verify(reviewDao).moderateReview(1, "Updated Comment");
    }

    /**
     * Verifies that an exception is thrown when
     * attempting to moderate a non-existing review.
     */
    @Test
    void moderateReview_shouldThrowException_whenReviewNotFound() {
        when(reviewDao.moderateReview(1, "Updated Comment")).thenReturn(0);

        assertThrows(
                ReviewNotFoundException.class,
                () -> reviewService.moderateReview(1, "Updated Comment")
        );
    }

    /**
     * Verifies that an exception is thrown when
     * the comment provided for moderation is empty.
     */
    @Test
    void moderateReview_shouldThrowException_whenCommentInvalid() {

        assertThrows(
                InvalidReviewException.class,
                () -> reviewService.moderateReview(1, "")
        );
    }

    /**
     * Verifies that all reviews are retrieved successfully.
     */
    @Test
    void findAll_shouldReturnAllReviews() {
        when(reviewDao.findAll()).thenReturn(List.of(review));

        List<Review> result = reviewService.findAll();

        assertEquals(1, result.size());
    }

    /**
     * Verifies that an exception is thrown when
     * no reviews exist in the system.
     */
    @Test
    void findAll_shouldThrowException_whenNoData() {
        when(reviewDao.findAll()).thenReturn(List.of());

        assertThrows(
                ReviewOperationException.class,
                () -> reviewService.findAll()
        );
    }
}