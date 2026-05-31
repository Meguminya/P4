package cn.edu.swu.je.api.order.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import cn.edu.swu.je.api.order.dto.response.OrderResponse;
import cn.edu.swu.je.api.points.service.PointsService;
import cn.edu.swu.je.enums.OrderStatus;
import cn.edu.swu.je.enums.TaskStatus;
import cn.edu.swu.je.enums.TaskType;
import cn.edu.swu.je.mapper.CoachMapper;
import cn.edu.swu.je.mapper.OrderMapper;
import cn.edu.swu.je.mapper.RevenueRecordMapper;
import cn.edu.swu.je.mapper.ReviewMapper;
import cn.edu.swu.je.mapper.TaskMapper;
import cn.edu.swu.je.mapper.UserMapper;
import cn.edu.swu.je.model.CoachProfile;
import cn.edu.swu.je.model.Order;
import cn.edu.swu.je.model.RevenueRecord;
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
    private final ReviewMapper reviewMapper;
    private final PointsService pointsService;
    private final RevenueRecordMapper revenueRecordMapper;
    private final JdbcTemplate jdbcTemplate;

    @Transactional
    public OrderResponse createOrder(Long taskId, Long coachUserId) {
        // 1. 验证任务存在且状态为 OPEN
        Task task = taskMapper.selectById(taskId);
        if (task == null) {
            throw new IllegalArgumentException("任务不存在");
        }
        if (task.getStatus() != TaskStatus.OPEN) {
            throw new IllegalArgumentException("该任务已被接取或状态异常，当前状态: " + task.getStatus());
        }

        // 2. 验证教练资质
        CoachProfile coach = coachMapper.selectByUserId(coachUserId);
        if (coach == null) {
            throw new IllegalArgumentException("教练档案不存在，请先申请成为教练");
        }
        User coachUser = userMapper.selectById(coachUserId);
        coach.setUser(coachUser);

        // 3. 原子性更新任务状态（乐观锁 + 状态双重校验）
        int updated = taskMapper.updateStatusWithVersion(
                task.getId(),
                TaskStatus.IN_PROGRESS.name(),
                task.getVersion(),
                TaskStatus.OPEN.name()
        );
        if (updated == 0) {
            throw new IllegalStateException("任务已被其他教练接取，请刷新后重试");
        }

        // 4. 创建订单
        Order order = Order.builder()
                .task(task)
                .coach(coach)
                .status(OrderStatus.UNPAID)
                .amount(task.getBudget())
                .build();
        orderMapper.insert(order);

        return toResponse(order);
    }

    @Transactional
    public OrderResponse completeOrder(Long orderId, Long coachUserId) {
        Order order = orderMapper.selectById(orderId);
        if (order == null) {
            throw new IllegalArgumentException("订单不存在");
        }
        if (order.getCoach() == null || order.getCoach().getUser() == null ||
                !order.getCoach().getUser().getId().equals(coachUserId)) {
            throw new IllegalArgumentException("无权操作此订单");
        }
        if (order.getStatus() != OrderStatus.UNPAID) {
            throw new IllegalArgumentException("订单状态异常，无法完成");
        }

        orderMapper.updateStatus(orderId, OrderStatus.COMPLETED.name());

        Task orderTask = order.getTask();
        if (orderTask == null || orderTask.getId() == null) {
            throw new IllegalStateException("订单关联任务不存在，无法完成");
        }
        Task task = taskMapper.selectById(orderTask.getId());
        if (task == null) {
            throw new IllegalStateException("任务不存在，无法完成订单");
        }
        int updated = taskMapper.updateStatusWithVersion(
                task.getId(),
                TaskStatus.COMPLETED.name(),
                task.getVersion(),
                TaskStatus.IN_PROGRESS.name()
        );
        if (updated == 0) {
            throw new IllegalStateException("任务状态已变更，无法完成");
        }

        Long coachProfileId = order.getCoach().getId();
        int rewardPoints = task.getType() == TaskType.CHARITY_WORK ? 50 : 10;
        String rewardReason = task.getType() == TaskType.CHARITY_WORK ? "完成公益任务" : "完成健身任务";
        pointsService.addPoints(coachUserId, rewardPoints, rewardReason, "EARN");

        if (task.getType() != TaskType.CHARITY_WORK && order.getAmount() != null
                && order.getAmount().compareTo(BigDecimal.ZERO) > 0) {
            BigDecimal commissionRate = jdbcTemplate.queryForObject(
                    "SELECT COALESCE(cl.commission_rate, 20.00) FROM coach_profiles cp LEFT JOIN coach_levels cl ON cp.level_id = cl.id WHERE cp.id = ?",
                    BigDecimal.class, coachProfileId);
            BigDecimal netAmount = order.getAmount()
                    .multiply(BigDecimal.valueOf(100).subtract(commissionRate == null ? BigDecimal.valueOf(20) : commissionRate))
                    .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
            revenueRecordMapper.insert(RevenueRecord.builder()
                    .coachUserId(coachUserId)
                    .orderId(orderId)
                    .amount(netAmount)
                    .type("ORDER_INCOME")
                    .build());
        }

        jdbcTemplate.update("UPDATE coach_profiles SET total_points = total_points + ? WHERE id = ?", rewardPoints, coachProfileId);
        Integer latestTotalPoints = jdbcTemplate.queryForObject("SELECT total_points FROM coach_profiles WHERE id = ?", Integer.class, coachProfileId);
        Long levelId = jdbcTemplate.queryForObject(
                "SELECT id FROM coach_levels WHERE points_threshold <= ? ORDER BY points_threshold DESC LIMIT 1",
                Long.class, latestTotalPoints == null ? 0 : latestTotalPoints);
        if (levelId != null) {
            jdbcTemplate.update("UPDATE coach_profiles SET level_id = ? WHERE id = ?", levelId, coachProfileId);
        }

        return toResponse(orderMapper.selectById(orderId));
    }

    public List<OrderResponse> getOrdersByCoach(Long coachUserId) {
        CoachProfile coach = coachMapper.selectByUserId(coachUserId);
        if (coach == null) return Collections.emptyList();
        return orderMapper.selectByCoachId(coach.getId()).stream()
                .map(this::toResponse).collect(Collectors.toList());
    }

    public List<OrderResponse> getOrdersByPublisher(Long publisherUserId) {
        return orderMapper.selectByPublisherId(publisherUserId).stream()
                .map(order -> {
                    OrderResponse resp = toResponse(order);
                    resp.setReviewed(reviewMapper.selectByOrderAndReviewer(order.getId(), publisherUserId) != null);
                    return resp;
                }).collect(Collectors.toList());
    }

    private OrderResponse toResponse(Order order) {
        OrderResponse resp = new OrderResponse();
        if (order == null) return resp;
        resp.setId(order.getId());

        if (order.getTask() != null) {
            resp.setTaskId(order.getTask().getId());
            resp.setTaskTitle(order.getTask().getTitle());
            if (order.getTask().getPublisher() != null) {
                resp.setPublisherId(order.getTask().getPublisher().getId());
                resp.setPublisherName(order.getTask().getPublisher().getUsername());
            }
        }

        if (order.getCoach() != null) {
            resp.setCoachId(order.getCoach().getId());
            resp.setCoachName(order.getCoach().getUser() != null ?
                    order.getCoach().getUser().getUsername() : null);
        }

        resp.setStatus(order.getStatus() != null ? order.getStatus().name() : null);
        resp.setAmount(order.getAmount());
        resp.setCreatedAt(order.getCreatedAt());
        return resp;
    }



}