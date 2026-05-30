package cn.edu.swu.je.service;

import cn.edu.swu.je.api.reviews.dto.request.ReviewCreateRequest;
import cn.edu.swu.je.api.reviews.dto.response.ReviewResponse;
import cn.edu.swu.je.api.reviews.service.ReviewService;
import cn.edu.swu.je.enums.CoachStatus;
import cn.edu.swu.je.enums.OrderStatus;
import cn.edu.swu.je.enums.TaskStatus;
import cn.edu.swu.je.enums.TaskType;
import cn.edu.swu.je.mapper.*;
import cn.edu.swu.je.model.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.util.concurrent.atomic.AtomicLong;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
@ActiveProfiles("test")
class ReviewServiceTest {

    @Autowired private ReviewService reviewService;
    @Autowired private OrderMapper orderMapper;
    @Autowired private CoachMapper coachMapper;
    @Autowired private UserMapper userMapper;
    @Autowired private TaskMapper taskMapper;

    private final AtomicLong coachCounter = new AtomicLong(3);

    private Order createTestOrder() {
        long coachUserId = coachCounter.getAndIncrement();
        Task task = Task.builder()
                .publisher(userMapper.selectById(1L))
                .title("测试任务").type(TaskType.FITNESS_GUIDE)
                .status(TaskStatus.OPEN).build();
        taskMapper.insert(task);

        CoachProfile coach = CoachProfile.builder()
                .user(userMapper.selectById(coachUserId))
                .expertise("YOGA").status(CoachStatus.ACTIVE).build();
        coachMapper.insert(coach);

        Order order = Order.builder()
                .task(task).coach(coach).status(OrderStatus.COMPLETED).build();
        orderMapper.insert(order);
        return order;
    }

    @Test
    void testCreateReview() {
        Order order = createTestOrder();
        ReviewCreateRequest request = new ReviewCreateRequest();
        request.setOrderId(order.getId());
        request.setRating(5);
        request.setContent("非常专业！");
        ReviewResponse response = reviewService.createReview(1L, request);
        assertNotNull(response);
        assertEquals(5, response.getRating());
    }

    @Test
    void testDuplicateReviewPrevented() {
        Order order = createTestOrder();
        ReviewCreateRequest r1 = new ReviewCreateRequest();
        r1.setOrderId(order.getId()); r1.setRating(4); r1.setContent("第一次");
        reviewService.createReview(1L, r1);
        ReviewCreateRequest r2 = new ReviewCreateRequest();
        r2.setOrderId(order.getId()); r2.setRating(5); r2.setContent("重复");
        assertThrows(IllegalStateException.class, () -> reviewService.createReview(1L, r2));
    }
}
