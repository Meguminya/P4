package cn.edu.swu.je.mapper;

import cn.edu.swu.je.model.RevenueRecord;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface RevenueRecordMapper {

    @Insert("INSERT INTO revenue_records (coach_user_id, order_id, amount, type) VALUES (#{coachUserId}, #{orderId}, #{amount}, #{type})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(RevenueRecord record);

    @Select("SELECT * FROM revenue_records WHERE coach_user_id = #{coachUserId} ORDER BY created_at DESC")
    List<RevenueRecord> selectByCoachUserId(@Param("coachUserId") Long coachUserId);

    @Select("SELECT COALESCE(SUM(amount), 0) FROM revenue_records WHERE coach_user_id = #{coachUserId}")
    java.math.BigDecimal sumRevenueByCoachUserId(@Param("coachUserId") Long coachUserId);

    @Select("SELECT COUNT(*) FROM revenue_records WHERE coach_user_id = #{coachUserId}")
    int countByCoachUserId(@Param("coachUserId") Long coachUserId);
}