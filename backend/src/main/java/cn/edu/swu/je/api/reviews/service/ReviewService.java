package cn.edu.swu.je.api.reviews.service;

import cn.edu.swu.je.api.reviews.dto.request.ReviewCreateRequest;
import cn.edu.swu.je.api.reviews.dto.response.ReviewResponse;
import cn.edu.swu.je.mapper.OrderMapper;
import cn.edu.swu.je.mapper.ReviewMapper;
import cn.edu.swu.je.mapper.UserMapper;
import cn.edu.swu.je.model.Review;
import cn.edu.swu.je.model.User;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class ReviewService {

    private final ReviewMapper reviewMapper;
    private final OrderMapper orderMapper;
    private final UserMapper userMapper;

    @Transactional
    public ReviewResponse createReview(Long reviewerId, ReviewCreateRequest request) {
        if (orderMapper.selectById(request.getOrderId()) == null) {
            throw new IllegalArgumentException("订单不存在");
        }
        if (reviewMapper.selectByOrderAndReviewer(request.getOrderId(), reviewerId) != null) {
            throw new IllegalArgumentException("您已对该订单进行过评价");
        }

        Review review = Review.builder()
                .orderId(request.getOrderId())
                .reviewerId(reviewerId)
                .rating(request.getRating())
                .comment(request.getComment())
                .build();
        reviewMapper.insert(review);

        User user = userMapper.selectById(reviewerId);
        return ReviewResponse.builder()
                .id(review.getId())
                .orderId(review.getOrderId())
                .reviewerName(user != null ? user.getUsername() : "未知用户")
                .rating(review.getRating())
                .comment(review.getComment())
                .createdAt(review.getCreatedAt())
                .build();
    }

    public List<ReviewResponse> getReviewsByOrder(Long orderId) {
        return reviewMapper.selectByOrderId(orderId).stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    public List<ReviewResponse> getMyReviews(Long reviewerId) {
        return reviewMapper.selectByReviewerId(reviewerId).stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    private ReviewResponse toResponse(Review review) {
        User user = userMapper.selectById(review.getReviewerId());
        return ReviewResponse.builder()
                .id(review.getId())
                .orderId(review.getOrderId())
                .reviewerName(user != null ? user.getUsername() : "未知用户")
                .rating(review.getRating())
                .comment(review.getComment())
                .createdAt(review.getCreatedAt())
                .build();
    }
}