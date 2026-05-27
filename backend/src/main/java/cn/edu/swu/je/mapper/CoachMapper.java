package cn.edu.swu.je.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import cn.edu.swu.je.model.CoachProfile;

@Mapper
public interface CoachMapper {

    @Select("SELECT * FROM coach_profiles WHERE id = #{id}")
    CoachProfile selectById(@Param("id") Long id);

    @Select("SELECT * FROM coach_profiles WHERE user_id = #{userId}")
    CoachProfile selectByUserId(@Param("userId") Long userId);
    
    @Insert("INSERT INTO coach_profiles (user_id, level_id, bio, expertise, certificate, status, total_points) " +
            "VALUES (#{user.id}, #{level.id}, #{bio}, #{expertise}, #{certificate}, #{status}, #{totalPoints})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(CoachProfile coachProfile);

    @Update("UPDATE coach_profiles SET level_id = #{level.id}, bio = #{bio}, expertise = #{expertise}, " +
            "certificate = #{certificate}, status = #{status}, total_points = #{totalPoints} WHERE id = #{id}")
    int updateById(CoachProfile coachProfile);

    @Select("SELECT c.*, l.name AS level_name, l.commission_rate FROM coach_profiles c " +
            "LEFT JOIN coach_levels l ON c.level_id = l.id ORDER BY c.total_points DESC")
    List<CoachProfile> selectAllWithLevel();
    
}
