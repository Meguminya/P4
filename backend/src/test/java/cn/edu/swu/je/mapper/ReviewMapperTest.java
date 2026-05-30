package cn.edu.swu.je.mapper;

import cn.edu.swu.je.model.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
@ActiveProfiles("test")
public class ReviewMapperTest {

    @Autowired private ReviewMapper reviewMapper;
    @Autowired private OrderMapper orderMapper;
    @Autowired private CoachMapper coachMapper;
    @Autowired private UserMapper userMapper;

    @Test
    void testInsert() {
        Order order = orderMapper.selectById(1L);
        Review review = Review.builder()
                .order(order).reviewer(userMapper.selectById(1L))
                .coach(order.getCoach()).rating(5).content("好").build();
        assertEquals(1, reviewMapper.insert(review));
        assertNotNull(review.getId());
    }

    @Test
    void testSelectByCoachId() {
        Order order = orderMapper.selectById(1L);
        Review review = Review.builder()
                .order(order).reviewer(userMapper.selectById(1L))
                .coach(order.getCoach()).rating(4).content("不错").build();
        reviewMapper.insert(review);

        List<Review> reviews = reviewMapper.selectByCoachId(order.getCoach().getId());
        assertFalse(reviews.isEmpty());
    }

    @Test
    void testGetAverageRating() {
        Order order = orderMapper.selectById(1L);
        Review review = Review.builder()
                .order(order).reviewer(userMapper.selectById(1L))
                .coach(order.getCoach()).rating(5).content("测试").build();
        reviewMapper.insert(review);

        Double avg = reviewMapper.getAverageRating(order.getCoach().getId());
        assertNotNull(avg);
        assertTrue(avg > 0);
    }
}
