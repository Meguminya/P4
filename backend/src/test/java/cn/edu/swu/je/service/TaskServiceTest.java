package cn.edu.swu.je.service;

import cn.edu.swu.je.api.tasks.dto.request.TaskCreateRequest;
import cn.edu.swu.je.api.tasks.dto.response.TaskResponse;
import cn.edu.swu.je.api.tasks.service.TaskService;
import cn.edu.swu.je.enums.TaskStatus;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
@ActiveProfiles("test")
class TaskServiceTest {

    @Autowired
    private TaskService taskService;

    @Test
    void testCreateTask() {
        TaskCreateRequest request = new TaskCreateRequest();
        request.setTitle("跟教练学篮球");
        request.setDescription("基础运球训练");
        request.setCategory("BASKETBALL");
        request.setType("FITNESS_GUIDE");
        request.setBudget(new BigDecimal("150.00"));

        TaskResponse response = taskService.createTask(1L, request);
        assertNotNull(response);
        assertNotNull(response.getId());
        assertEquals("跟教练学篮球", response.getTitle());
        assertEquals(TaskStatus.OPEN.name(), response.getStatus());
    }

    @Test
    void testCreateTask_WithSensitiveWords() {
        TaskCreateRequest request = new TaskCreateRequest();
        request.setTitle("瑜伽私教课程");
        request.setDescription("一对一的私教指导");
        request.setType("FITNESS_GUIDE");

        TaskResponse response = taskService.createTask(1L, request);
        assertNotNull(response);
        assertEquals(TaskStatus.PENDING.name(), response.getStatus());
    }

    @Test
    void testGetTaskById() {
        TaskCreateRequest request = new TaskCreateRequest();
        request.setTitle("瑜伽课");
        request.setType("FITNESS_GUIDE");
        TaskResponse created = taskService.createTask(1L, request);

        TaskResponse found = taskService.getTaskById(created.getId());
        assertNotNull(found);
        assertEquals("瑜伽课", found.getTitle());
    }

    @Test
    void testGetTaskById_NotFound() {
        assertThrows(IllegalArgumentException.class,
                () -> taskService.getTaskById(9999L));
    }

    @Test
    void testGetTasksByPublisherId() {
        TaskCreateRequest r1 = new TaskCreateRequest();
        r1.setTitle("任务1");
        r1.setType("FITNESS_GUIDE");
        taskService.createTask(2L, r1);

        TaskCreateRequest r2 = new TaskCreateRequest();
        r2.setTitle("任务2");
        r2.setType("CHARITY_WORK");
        taskService.createTask(2L, r2);

        List<TaskResponse> tasks = taskService.getTasksByPublisherId(2L);
        assertEquals(2, tasks.size());
    }
}