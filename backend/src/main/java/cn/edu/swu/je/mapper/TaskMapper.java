package cn.edu.swu.je.mapper;

import cn.edu.swu.je.model.Task;

import java.math.BigDecimal;
import java.util.List;

import org.apache.ibatis.annotations.*;

@Mapper
public interface TaskMapper {

    // 根据ID查询单个任务（SQL在TaskMapper.xml中）
    Task selectById(@Param("id") Long id);

    // 插入新任务，自动回填生成的主键ID
    @Insert("INSERT INTO tasks (publisher_id, title, description, category, type, budget, location, scheduled_date, status) " +
            "VALUES (#{publisher.id}, #{title}, #{description}, #{category}, #{type}, #{budget}, #{location}, #{scheduledDate}, #{status})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Task task);

    // 更新任务状态（带乐观锁，原子操作）
    @Update("UPDATE tasks SET status = #{status}, version = version + 1, updated_at = CURRENT_TIMESTAMP " +
            "WHERE id = #{id} AND version = #{version} AND status = #{expectedStatus}")
    int updateStatusWithVersion(@Param("id") Long id,
                                @Param("status") String status,
                                @Param("version") Integer version,
                                @Param("expectedStatus") String expectedStatus);

    // 仅更新任务状态（用于审核流程）
    @Update("UPDATE tasks SET status = #{status}, updated_at = CURRENT_TIMESTAMP WHERE id = #{id}")
    int updateStatus(@Param("id") Long id, @Param("status") String status);

    // 查询某个用户发布的所有任务（SQL在TaskMapper.xml中）
    List<Task> selectByPublisherId(@Param("publisherId") Long publisherId);

    // 查询某个用户作为教练接取的所有任务（SQL在TaskMapper.xml中）
    List<Task> selectByCoachUserId(@Param("userId") Long userId);

    // 多条件筛选+分页查询（SQL在TaskMapper.xml中）
    List<Task> selectByFilters(@Param("category") String category,
                               @Param("type") String type,
                               @Param("minBudget") BigDecimal minBudget,
                               @Param("maxBudget") BigDecimal maxBudget,
                               @Param("status") String status,
                               @Param("offset") int offset,
                               @Param("size") int size);

    // 筛选条件下的总记录数（SQL在TaskMapper.xml中）
    int countByFilters(@Param("category") String category,
                       @Param("type") String type,
                       @Param("minBudget") BigDecimal minBudget,
                       @Param("maxBudget") BigDecimal maxBudget,
                       @Param("status") String status);

    @Select("<script>" +
            "SELECT * FROM tasks WHERE 1=1" +
            "<if test='status != null'> AND status = #{status}</if>" +
            " ORDER BY created_at DESC LIMIT #{limit} OFFSET #{offset}" +
            "</script>")
    List<Task> selectAll(@Param("status") String status,
                         @Param("offset") int offset,
                         @Param("limit") int limit);
}
