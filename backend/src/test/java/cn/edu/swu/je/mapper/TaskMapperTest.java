package cn.edu.swu.je.mapper;

import cn.edu.swu.je.enums.TaskStatus;
import cn.edu.swu.je.enums.TaskType;
import cn.edu.swu.je.model.Task;
import cn.edu.swu.je.model.User;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
class TaskMapperTest {

    @Autowired
    private TaskMapper taskMapper;

    @Autowired
    private cn.edu.swu.je.mapper.UserMapper userMapper;

    private User getDefaultPublisher() {
        return userMapper.selectById(1L);
    }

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