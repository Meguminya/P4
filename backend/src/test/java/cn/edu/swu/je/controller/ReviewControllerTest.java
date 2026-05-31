package cn.edu.swu.je.controller;

import static org.junit.jupiter.api.Assertions.*;

import cn.edu.swu.je.api.reviews.controller.ReviewController;
import cn.edu.swu.je.api.reviews.dto.request.ReviewCreateRequest;
import cn.edu.swu.je.api.reviews.dto.response.ReviewResponse;
import cn.edu.swu.je.common.ApiResponse;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@SpringBootTest
@Transactional
@ActiveProfiles("test")
public class ReviewControllerTest {

    @Autowired
    private ReviewController reviewController;

    @Test
    void testCreateReview_OrderNotFound() {
        ReviewCreateRequest request = new ReviewCreateRequest();
        request.setOrderId(9999L);
        request.setRating(5);
        request.setComment("很好");

        ApiResponse<ReviewResponse> response = reviewController.createReview(request, 1L);
        assertFalse(response.getSuccess());
        assertEquals(400, response.getCode());
        assertEquals("订单不存在", response.getMessage());
    }

    @Test
    void testCreateReview_MissingRating() {
        ReviewCreateRequest request = new ReviewCreateRequest();
        request.setOrderId(1L);
        request.setRating(null);

        ApiResponse<ReviewResponse> response = reviewController.createReview(request, 1L);
        assertFalse(response.getSuccess());
    }

    @Test
    void testCreateReview_InvalidRating() {
        ReviewCreateRequest request = new ReviewCreateRequest();
        request.setOrderId(1L);
        request.setRating(6);

        ApiResponse<ReviewResponse> response = reviewController.createReview(request, 1L);
        assertFalse(response.getSuccess());
    }

    @Test
    void testGetReviewsByOrder_Empty() {
        ApiResponse<List<ReviewResponse>> response = reviewController.getReviewsByOrder(9999L);
        assertTrue(response.getSuccess());
        assertNotNull(response.getData());
        assertTrue(response.getData().isEmpty());
    }

    @Test
    void testGetMyReviews_Empty() {
        ApiResponse<List<ReviewResponse>> response = reviewController.getMyReviews(1L);
        assertTrue(response.getSuccess());
        assertNotNull(response.getData());
        assertTrue(response.getData().isEmpty());
    }
}