package cn.edu.swu.je.mapper;

import cn.edu.swu.je.enums.TaskStatus;
import cn.edu.swu.je.enums.TaskType;
import cn.edu.swu.je.model.Task;
import cn.edu.swu.je.model.User;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

// @Transactional 保证每个测试结束后自动回滚，不会污染数据库
@SpringBootTest
@Transactional
@ActiveProfiles("test")
class TaskMapperTest {

    @Autowired
    private TaskMapper taskMapper;

    @Autowired
    private cn.edu.swu.je.mapper.UserMapper userMapper;

    // 从数据库中获取默认发布者（id=1的用户）
    private User getDefaultPublisher() {
        return userMapper.selectById(1L);
    }

    // 测试插入任务，验证返回行数为1且自动生成ID
    @Test
    void testInsert() {
        Task task = Task.builder()
                .publisher(getDefaultPublisher())
                .title("测试任务")
                .type(TaskType.FITNESS_GUIDE)
                .budget(new BigDecimal("100.00"))
                .status(TaskStatus.PENDING)
                .build();
        int result = taskMapper.insert(task);
        assertEquals(1, result);
        assertNotNull(task.getId());
    }

    // 测试根据ID查询任务，验证数据正确性
    @Test
    void testSelectById() {
        Task task = Task.builder()
                .publisher(getDefaultPublisher())
                .title("测试任务")
                .type(TaskType.FITNESS_GUIDE)
                .status(TaskStatus.PENDING)
                .build();
        taskMapper.insert(task);

        Task found = taskMapper.selectById(task.getId());
        assertNotNull(found);
        assertEquals("测试任务", found.getTitle());
        assertEquals(TaskStatus.PENDING, found.getStatus());
    }

    // 测试多条件筛选查询，验证能查到符合条件的任务
    @Test
    void testSelectByFilters() {
        Task task = Task.builder()
                .publisher(getDefaultPublisher())
                .title("篮球训练")
                .category("BASKETBALL")
                .type(TaskType.FITNESS_GUIDE)
                .budget(new BigDecimal("200"))
                .status(TaskStatus.OPEN)
                .build();
        taskMapper.insert(task);

        List<Task> results = taskMapper.selectByFilters(null, null, null, null, "OPEN", 0, 10);
        assertFalse(results.isEmpty());
        assertTrue(results.stream().anyMatch(t -> "篮球训练".equals(t.getTitle())));
    }
}
