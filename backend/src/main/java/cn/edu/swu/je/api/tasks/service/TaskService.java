package cn.edu.swu.je.api.tasks.service;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import cn.edu.swu.je.api.tasks.dto.request.TaskCreateRequest;
import cn.edu.swu.je.api.tasks.dto.response.TaskResponse;
import cn.edu.swu.je.common.SensitiveWordService;
import cn.edu.swu.je.enums.TaskStatus;
import cn.edu.swu.je.enums.TaskType;
import cn.edu.swu.je.mapper.TaskMapper;
import cn.edu.swu.je.mapper.UserMapper;
import cn.edu.swu.je.model.Task;
import cn.edu.swu.je.model.User;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;


@Slf4j
@Service
@RequiredArgsConstructor
public class TaskService {

    private final TaskMapper taskMapper;
    private final UserMapper userMapper;
    private final SensitiveWordService sensitiveWordService;

    @Transactional
    public TaskResponse createTask(Long userId, TaskCreateRequest request) {
        User publisher = userMapper.selectById(userId);
        if (publisher == null) {
            throw new IllegalArgumentException("用户不存在");
        }

        // 先检测敏感词，决定最终状态（避免 insert 后再 update 的两步风险）
        String content = (request.getTitle() != null ? request.getTitle() : "")
                + (request.getDescription() != null ? request.getDescription() : "");
        TaskStatus finalStatus = TaskStatus.PENDING;
        if (!sensitiveWordService.containsSensitiveWords(content)) {
            finalStatus = TaskStatus.OPEN;
        } else {
            log.info("任务包含敏感词，保持 PENDING 状态等待审核: userId={}, title={}", userId, request.getTitle());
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
                .status(finalStatus)
                .build();

        int rows = taskMapper.insert(task);
        if (rows == 0) {
            throw new IllegalStateException("任务创建失败，数据库写入未生效");
        }

        log.info("任务创建成功: id={}, status={}, title={}", task.getId(), finalStatus, request.getTitle());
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

    public List<TaskResponse> getTasksByCoachUserId(Long userId) {
        return taskMapper.selectByCoachUserId(userId).stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    public List<TaskResponse> getTasksByFilters(String category, String type, String status, int offset, int size) {
        String effectiveStatus = (status != null && !status.isBlank()) ? status : TaskStatus.OPEN.name();
        return taskMapper.selectByFilters(category, type, null, null, effectiveStatus, offset, size).stream()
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
