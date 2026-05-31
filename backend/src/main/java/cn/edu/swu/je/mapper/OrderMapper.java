package cn.edu.swu.je.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import cn.edu.swu.je.model.Order;

@Mapper
public interface OrderMapper {

    Order selectById(@Param("id") Long id);

    Order selectByTaskId(@Param("taskId") Long taskId);

    List<Order> selectByCoachId(@Param("coachId") Long coachId);

    List<Order> selectByPublisherId(@Param("publisherId") Long publisherId);

    @Insert("INSERT INTO orders (task_id, coach_id, status, amount) VALUES (#{task.id}, #{coach.id}, #{status}, #{amount})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Order order);

    @Update("UPDATE orders SET status = #{status}, updated_at = CURRENT_TIMESTAMP WHERE id = #{id}")
    int updateStatus(@Param("id") Long id, @Param("status") String status);

    @Select("SELECT * FROM orders ORDER BY created_at DESC")
    List<Order> selectAll();

}
