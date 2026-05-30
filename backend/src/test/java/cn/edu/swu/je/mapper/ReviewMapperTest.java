package cn.edu.swu.je.mapper;

import cn.edu.swu.je.enums.CoachStatus;
import cn.edu.swu.je.enums.OrderStatus;
import cn.edu.swu.je.enums.TaskStatus;
import cn.edu.swu.je.enums.TaskType;
import cn.edu.swu.je.model.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.concurrent.atomic.AtomicLong;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
@ActiveProfiles("test")
public class ReviewMapperTest {

    @Autowired private ReviewMapper reviewMapper;
    @Autowired private OrderMapper orderMapper;
    @Autowired private CoachMapper coachMapper;
    @Autowired private UserMapper userMapper;
    @Autowired private TaskMapper taskMapper;

    private final AtomicLong coachCounter = new AtomicLong(2);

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
    void testInsert() {
        Order order = createTestOrder();
        Review review = Review.builder()
                .order(order).reviewer(userMapper.selectById(1L))
                .coach(order.getCoach()).rating(5).content("好").build();
        assertEquals(1, reviewMapper.insert(review));
        assertNotNull(review.getId());
    }

    @Test
    void testSelectByCoachId() {
        Order order = createTestOrder();
        Review review = Review.builder()
                .order(order).reviewer(userMapper.selectById(1L))
                .coach(order.getCoach()).rating(4).content("不错").build();
        reviewMapper.insert(review);

        List<Review> reviews = reviewMapper.selectByCoachId(order.getCoach().getId());
        assertFalse(reviews.isEmpty());
    }

    @Test
    void testGetAverageRating() {
        Order order = createTestOrder();
        Review review = Review.builder()
                .order(order).reviewer(userMapper.selectById(1L))
                .coach(order.getCoach()).rating(5).content("测试").build();
        reviewMapper.insert(review);

        Double avg = reviewMapper.getAverageRating(order.getCoach().getId());
        assertNotNull(avg);
        assertTrue(avg > 0);
    }
}
