package cn.edu.swu.je.mapper;

import cn.edu.swu.je.model.ExchangeRecord;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface ExchangeRecordMapper {

    @Insert("INSERT INTO exchange_records (user_id, item_id, item_name, points, status) VALUES (#{userId}, #{itemId}, #{itemName}, #{points}, #{status})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(ExchangeRecord record);

    @Select("SELECT * FROM exchange_records WHERE user_id = #{userId} ORDER BY created_at DESC")
    List<ExchangeRecord> selectByUserId(@Param("userId") Long userId);
}