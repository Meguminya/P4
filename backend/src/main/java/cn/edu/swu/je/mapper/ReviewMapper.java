package cn.edu.swu.je.mapper;

import cn.edu.swu.je.model.Review;
import org.apache.ibatis.annotations.*;
import java.util.List;

@Mapper
public interface ReviewMapper {

    @Insert("INSERT INTO reviews (order_id, reviewer_id, rating, comment) VALUES (#{orderId}, #{reviewerId}, #{rating}, #{comment})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Review review);

    @Select("SELECT * FROM reviews WHERE order_id = #{orderId} ORDER BY created_at DESC")
    List<Review> selectByOrderId(@Param("orderId") Long orderId);

    @Select("SELECT * FROM reviews WHERE reviewer_id = #{reviewerId} ORDER BY created_at DESC")
    List<Review> selectByReviewerId(@Param("reviewerId") Long reviewerId);

    @Select("SELECT * FROM reviews WHERE order_id = #{orderId} AND reviewer_id = #{reviewerId}")
    Review selectByOrderAndReviewer(@Param("orderId") Long orderId, @Param("reviewerId") Long reviewerId);
}