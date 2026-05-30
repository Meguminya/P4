package cn.edu.swu.je.api.reviews.service;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import cn.edu.swu.je.api.reviews.dto.request.ReviewCreateRequest;
import cn.edu.swu.je.api.reviews.dto.response.ReviewResponse;
import cn.edu.swu.je.mapper.OrderMapper;
import cn.edu.swu.je.mapper.ReviewMapper;
import cn.edu.swu.je.mapper.UserMapper;
import cn.edu.swu.je.model.Order;
import cn.edu.swu.je.model.Review;
import cn.edu.swu.je.model.User;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ReviewService {


    private final ReviewMapper reviewMapper;
    private final OrderMapper orderMapper;
    private final UserMapper userMapper;

    @Transactional
    public ReviewResponse createReview(Long userId, ReviewCreateRequest request) {
        Order order = orderMapper.selectById(request.getOrderId());
        if (order == null) throw new IllegalArgumentException("订单不存在");
        if (reviewMapper.selectByOrderId(request.getOrderId()) != null)
            throw new IllegalStateException("该订单已评价");

        User reviewer = userMapper.selectById(userId);
        Review review = Review.builder()
                .order(order).reviewer(reviewer).coach(order.getCoach())
                .rating(request.getRating()).content(request.getContent()).build();
        reviewMapper.insert(review);
        return toResponse(review);
    }

    public List<ReviewResponse> getReviewsByCoachId(Long coachId) {
        return reviewMapper.selectByCoachId(coachId).stream().map(r -> {
            ReviewResponse resp = new ReviewResponse();
            resp.setId(r.getId());
            resp.setOrderId(r.getOrder().getId());
            resp.setTaskTitle(r.getOrder().getTask().getTitle());
            resp.setReviewerName(r.getReviewer().getUsername());
            resp.setRating(r.getRating());
            resp.setContent(r.getContent());
            resp.setCreatedAt(r.getCreatedAt());
            return resp;
        }).collect(Collectors.toList());
    }

    public Double getCoachAverageRating(Long coachId) {
        Double avg = reviewMapper.getAverageRating(coachId);
        return avg != null ? avg : 0.0;
    }

    private ReviewResponse toResponse(Review r) {
        ReviewResponse resp = new ReviewResponse();
        resp.setId(r.getId());
        resp.setOrderId(r.getOrder().getId());
        resp.setTaskTitle(r.getOrder().getTask() != null ? r.getOrder().getTask().getTitle() : null);
        resp.setReviewerName(r.getReviewer().getUsername());
        resp.setRating(r.getRating());
        resp.setContent(r.getContent());
        resp.setCreatedAt(r.getCreatedAt());
        return resp;
    }
}
