package cn.edu.swu.je.api.order.service;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import cn.edu.swu.je.api.order.dto.response.OrderResponse;
import cn.edu.swu.je.enums.OrderStatus;
import cn.edu.swu.je.enums.TaskStatus;
import cn.edu.swu.je.mapper.CoachMapper;
import cn.edu.swu.je.mapper.OrderMapper;
import cn.edu.swu.je.mapper.TaskMapper;
import cn.edu.swu.je.mapper.UserMapper;
import cn.edu.swu.je.model.CoachProfile;
import cn.edu.swu.je.model.Order;
import cn.edu.swu.je.model.Task;
import cn.edu.swu.je.model.User;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderMapper orderMapper;
    private final TaskMapper taskMapper;
    private final CoachMapper coachMapper;
    private final UserMapper userMapper;

    
    @Transactional
    public OrderResponse createOrder(Long taskId ,Long coachUserId){

        Task task =taskMapper.selectById(taskId);
        if (task == null) throw new IllegalArgumentException("任务不存在");
        if (task.getStatus() != TaskStatus.OPEN) throw new IllegalArgumentException("该任务不可接取");

        CoachProfile coach = coachMapper.selectByUserId(coachUserId);
        if (coach == null) throw new IllegalArgumentException("教练档案不存在");

        User user = userMapper.selectById(coachUserId);
        coach.setUser(user);

                Order order = Order.builder()
                .task(task)
                .coach(coach)
                .status(OrderStatus.UNPAID)
                .amount(task.getBudget())
                .build();

        task.setStatus(TaskStatus.IN_PROGRESS);
        int rows = taskMapper.updateWithVersion(task);
        if (rows == 0) {
            throw new IllegalStateException("任务已被其他教练接取或状态已变更");
        }
        orderMapper.insert(order);
        return toResponse(order);
    }

    @Transactional
    public OrderResponse completeOrder(Long orderId) {
        Order order = orderMapper.selectById(orderId);
        if (order == null) throw new IllegalArgumentException("订单不存在");
        orderMapper.updateStatus(orderId, OrderStatus.COMPLETED.name());

        Task task = order.getTask();
        task.setStatus(TaskStatus.COMPLETED);
        int rows = taskMapper.updateWithVersion(task);
        if (rows == 0) {
            throw new IllegalStateException("任务状态已变更，无法完成");
        }

        return toResponse(orderMapper.selectById(orderId));
    }

    public List<OrderResponse> getOrdersByCoach(Long coachUserId) {
        CoachProfile coach = coachMapper.selectByUserId(coachUserId);
        if (coach == null) return Collections.emptyList();
        return orderMapper.selectByCoachId(coach.getId()).stream()
                .map(this::toResponse).collect(Collectors.toList());
    }
    
    private OrderResponse toResponse(Order order) {
        OrderResponse resp = new OrderResponse();
        resp.setId(order.getId());
        resp.setTaskId(order.getTask().getId());
        resp.setTaskTitle(order.getTask().getTitle());
        resp.setCoachId(order.getCoach().getId());
        resp.setCoachName(order.getCoach().getUser().getUsername());
        resp.setStatus(order.getStatus().name());
        resp.setAmount(order.getAmount());
        resp.setCreatedAt(order.getCreatedAt());
        return resp;
    }



}
