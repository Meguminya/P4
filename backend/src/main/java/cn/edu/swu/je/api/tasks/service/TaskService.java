package cn.edu.swu.je.api.tasks.service;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import cn.edu.swu.je.api.tasks.dto.request.TaskCreateRequest;
import cn.edu.swu.je.api.tasks.dto.response.TaskResponse;
import cn.edu.swu.je.enums.TaskStatus;
import cn.edu.swu.je.enums.TaskType;
import cn.edu.swu.je.mapper.TaskMapper;
import cn.edu.swu.je.mapper.UserMapper;
import cn.edu.swu.je.model.Task;
import cn.edu.swu.je.model.User;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;


@Service
@RequiredArgsConstructor
public class TaskService {

    private final TaskMapper taskMapper;
    private final UserMapper userMapper;

    @Transactional
    public TaskResponse createTask(Long userId, TaskCreateRequest request) {
        User publisher = userMapper.selectById(userId);
        if (publisher == null) {
            throw new IllegalArgumentException("用户不存在");
        }
                Task task = Task.builder()
                .publisher(publisher)
                .title(request.getTitle())
                .description(request.getDescription())
                .category(request.getCategory())
                .type(TaskType.valueOf(request.getType()))
                .budget(request.getBudget())
                .location(request.getLocation())
                .scheduledDate(request.getScheduledDate() != null ? LocalDate.parse(request.getScheduledDate()) : null)
                .status(TaskStatus.PENDING)
                .build();
        
        taskMapper.insert(task);
        return toResponse(task);
    }

    public TaskResponse getTaskById(Long id){
        Task task = taskMapper.selectById(id);
        if (task == null) {
            throw new IllegalArgumentException("任务不存在");
        }
        return toResponse(task);
    }

    public List<TaskResponse> getTasksByPublisherId(Long publisherId) {
        return taskMapper.selectByPublisherId(publisherId).stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    public List<TaskResponse> getTasksByFilters(String category, String type, String status, int offset, int size) {
        return taskMapper.selectByFilters(category, type, null, null, status, offset, size).stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    private TaskResponse toResponse(Task task) {
        TaskResponse resp = new TaskResponse();
        resp.setId(task.getId());
        resp.setPublisherId(task.getPublisher().getId());
        resp.setPublisherName(task.getPublisher().getUsername());
        resp.setPublisherAvatar(null);
        resp.setTitle(task.getTitle());
        resp.setDescription(task.getDescription());
        resp.setCategory(task.getCategory());
        resp.setType(task.getType().name());
        resp.setBudget(task.getBudget());
        resp.setLocation(task.getLocation());
        resp.setScheduledDate(task.getScheduledDate());
        resp.setStatus(task.getStatus().name());
        resp.setCreatedAt(task.getCreatedAt());
        return resp;
    }

}
