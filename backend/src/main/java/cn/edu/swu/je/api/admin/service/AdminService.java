package cn.edu.swu.je.api.admin.service;

import cn.edu.swu.je.mapper.OrderMapper;
import cn.edu.swu.je.mapper.TaskMapper;
import cn.edu.swu.je.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class AdminService {

    private final UserMapper userMapper;
    private final TaskMapper taskMapper;
    private final OrderMapper orderMapper;

    public Map<String, Object> getStats() {
        Map<String, Object> stats = new LinkedHashMap<>();
        stats.put("userCount", userMapper.selectAll().size());
        stats.put("taskCount", taskMapper.selectAll(null, 0, 1000).size());
        stats.put("orderCount", orderMapper.selectAll().size());
        return stats;
    }

    public Object getUsers() {
        var users = userMapper.selectAll();
        return users.stream().map(u -> {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("id", u.getId());
            m.put("username", u.getUsername());
            m.put("email", u.getEmail());
            m.put("enabled", u.getEnabled());
            m.put("points", u.getPoints());
            return m;
        }).toList();
    }

    public Object getTasks(String status) {
        var tasks = taskMapper.selectAll(status, 0, 500);
        return tasks.stream().map(t -> {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("id", t.getId());
            m.put("title", t.getTitle());
            m.put("status", t.getStatus());
            m.put("type", t.getType());
            m.put("publisher", t.getPublisher().getUsername());
            m.put("createdAt", t.getCreatedAt());
            return m;
        }).toList();
    }
}