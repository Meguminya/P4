
package cn.edu.swu.je.mapper;

import cn.edu.swu.je.model.Review;
import org.apache.ibatis.annotations.*;
import java.util.List;

@Mapper
public interface ReviewMapper {
    @Insert("INSERT INTO reviews (order_id, reviewer_id, coach_id, rating, content) " +
            "VALUES (#{order.id}, #{reviewer.id}, #{coach.id}, #{rating}, #{content})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Review review);

    List<Review> selectByCoachId(@Param("coachId") Long coachId);

    @Select("SELECT AVG(rating) FROM reviews WHERE coach_id = #{coachId}")
    Double getAverageRating(@Param("coachId") Long coachId);

    @Select("SELECT * FROM reviews WHERE order_id = #{orderId}")
    Review selectByOrderId(@Param("orderId") Long orderId);
}