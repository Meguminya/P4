package cn.edu.swu.je.mapper;

import cn.edu.swu.je.model.MallItem;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface MallItemMapper {

    @Select("SELECT * FROM mall_items WHERE enabled = TRUE ORDER BY points ASC")
    List<MallItem> selectEnabled();

    @Select("SELECT * FROM mall_items WHERE id = #{id}")
    MallItem selectById(@Param("id") Long id);

    @Update("UPDATE mall_items SET stock = stock - 1 WHERE id = #{id} AND stock > 0")
    int decrementStock(@Param("id") Long id);
}