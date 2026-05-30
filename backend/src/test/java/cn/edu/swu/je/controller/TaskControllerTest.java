package cn.edu.swu.je.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

import cn.edu.swu.je.api.tasks.controller.TaskController;
import cn.edu.swu.je.api.tasks.dto.request.TaskCreateRequest;
import cn.edu.swu.je.api.tasks.dto.response.TaskResponse;
import cn.edu.swu.je.common.ApiResponse;



@SpringBootTest
@Transactional
@ActiveProfiles("test")
public class TaskControllerTest {

        @Autowired
    private TaskController taskController;

    @Test
    void testCreateTask_Success() {
        TaskCreateRequest request = new TaskCreateRequest();
        request.setTitle("篮球训练");
        request.setType("FITNESS_GUIDE");
        request.setBudget(new BigDecimal("200"));

        ApiResponse<TaskResponse> response = taskController.createTask(request, 1L);
        assertTrue(response.getSuccess());
        assertEquals(200, response.getCode());
        assertNotNull(response.getData());
        assertEquals("篮球训练", response.getData().getTitle());
    }

    @Test
    void testCreateTask_MissingTitle() {
        TaskCreateRequest request = new TaskCreateRequest();
        request.setType("FITNESS_GUIDE");

        ApiResponse<TaskResponse> response = taskController.createTask(request, 1L);
        assertFalse(response.getSuccess());
        assertEquals(400, response.getCode());
    }

    @Test
    void testGetTaskById_Success() {
        TaskCreateRequest request = new TaskCreateRequest();
        request.setTitle("瑜伽私教");
        request.setType("FITNESS_GUIDE");
        ApiResponse<TaskResponse> created = taskController.createTask(request, 1L);

        ApiResponse<TaskResponse> response = taskController.getTaskById(created.getData().getId());
        assertTrue(response.getSuccess());
        assertEquals("瑜伽私教", response.getData().getTitle());
    }

    @Test
    void testGetTaskById_NotFound() {
        ApiResponse<TaskResponse> response = taskController.getTaskById(9999L);
        assertFalse(response.getSuccess());
        assertEquals(400, response.getCode());
        assertEquals("任务不存在", response.getMessage());
    }
}
