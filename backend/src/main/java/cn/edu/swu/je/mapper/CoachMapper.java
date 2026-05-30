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
    
    @Insert("INSERT INTO coach_profiles (user_id, bio, expertise, certificate, status, total_points) " +
            "VALUES (#{user.id}, #{bio}, #{expertise}, #{certificate}, #{status}, #{totalPoints})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(CoachProfile coachProfile);

    @Update("UPDATE coach_profiles SET bio = #{bio}, expertise = #{expertise}, " +
            "certificate = #{certificate}, status = #{status}, total_points = #{totalPoints} WHERE id = #{id}")
    int updateById(CoachProfile coachProfile);

    @Select("SELECT c.*, l.name AS level_name, l.commission_rate FROM coach_profiles c " +
            "LEFT JOIN coach_levels l ON c.level_id = l.id ORDER BY c.total_points DESC")
    List<CoachProfile> selectAllWithLevel();

    @Update("UPDATE coach_profiles SET level_id = #{levelId} WHERE id = #{coachId}")
    int updateLevel(@Param("coachId") Long coachId, @Param("levelId") Long levelId);

    @Update("UPDATE coach_profiles SET total_points = #{points} WHERE id = #{coachId}")
    int updatePoints(@Param("coachId") Long coachId, @Param("points") int points);

    @Update("UPDATE coach_profiles SET total_points = total_points - #{points} WHERE id = #{coachId} AND total_points >= #{points}")
    int deductPoints(@Param("coachId") Long coachId, @Param("points") int points);

    @Update("UPDATE coach_profiles SET status = #{status} WHERE id = #{id}")
    int updateStatus(@Param("id") Long id, @Param("status") String status);

    @Select("SELECT * FROM coach_levels ORDER BY points_threshold")
    List<cn.edu.swu.je.model.CoachLevel> selectAllLevels();

    @Select("SELECT COUNT(*) FROM coach_profiles")
    long countAll();

    @Select("SELECT COUNT(*) FROM coach_profiles WHERE status = #{status}")
    long countByStatus(@Param("status") String status);
}
