package cn.edu.swu.je.mapper;

import cn.edu.swu.je.model.PointsRecord;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface PointsRecordMapper {

    @Insert("INSERT INTO points_records (user_id, points, reason, type) VALUES (#{userId}, #{points}, #{reason}, #{type})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(PointsRecord record);

    @Select("SELECT * FROM points_records WHERE user_id = #{userId} ORDER BY created_at DESC")
    List<PointsRecord> selectByUserId(@Param("userId") Long userId);

    @Select("SELECT COALESCE(SUM(points), 0) FROM points_records WHERE user_id = #{userId}")
    int sumPointsByUserId(@Param("userId") Long userId);

    @Select("SELECT * FROM points_records ORDER BY created_at DESC LIMIT #{limit}")
    List<PointsRecord> selectRecent(@Param("limit") int limit);
}