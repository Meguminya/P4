package cn.edu.swu.je.controller;

import cn.edu.swu.je.api.points.service.PointsService;
import cn.edu.swu.je.mapper.PointsRecordMapper;
import cn.edu.swu.je.mapper.UserMapper;
import cn.edu.swu.je.model.PointsRecord;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("积分服务单元测试")
class PointsServiceTest {

    @Mock
    private PointsRecordMapper pointsRecordMapper;
    @Mock
    private UserMapper userMapper;

    private PointsService pointsService;

    @BeforeEach
    void setUp() {
        pointsService = new PointsService(pointsRecordMapper, userMapper);
    }

    @Test
    @DisplayName("计算铜牌等级: 0-99积分")
    void shouldReturnBronzeLevel() {
        assertThat(PointsService.computeLevel(0)).isEqualTo(1);
        assertThat(PointsService.computeLevel(50)).isEqualTo(1);
        assertThat(PointsService.computeLevel(99)).isEqualTo(1);
        assertThat(PointsService.getLevelLabel(1)).isEqualTo("铜牌会员");
    }

    @Test
    @DisplayName("计算银牌等级: 100-499积分")
    void shouldReturnSilverLevel() {
        assertThat(PointsService.computeLevel(100)).isEqualTo(2);
        assertThat(PointsService.computeLevel(300)).isEqualTo(2);
        assertThat(PointsService.getLevelLabel(2)).isEqualTo("银牌会员");
    }

    @Test
    @DisplayName("计算金牌等级: 500-999积分")
    void shouldReturnGoldLevel() {
        assertThat(PointsService.computeLevel(500)).isEqualTo(3);
        assertThat(PointsService.computeLevel(999)).isEqualTo(3);
        assertThat(PointsService.getLevelLabel(3)).isEqualTo("金牌会员");
    }

    @Test
    @DisplayName("计算钻石等级: 1000+积分")
    void shouldReturnDiamondLevel() {
        assertThat(PointsService.computeLevel(1000)).isEqualTo(4);
        assertThat(PointsService.computeLevel(5000)).isEqualTo(4);
        assertThat(PointsService.getLevelLabel(4)).isEqualTo("钻石会员");
    }

    @Test
    @DisplayName("添加积分应创建记录")
    void shouldAddPointsRecord() {
        pointsService.addPoints(1L, 50, "完成任务奖励", "EARN");
        verify(pointsRecordMapper).insert(argThat(r ->
                r.getUserId().equals(1L) && r.getPoints() == 50 &&
                        "完成任务奖励".equals(r.getReason()) && "EARN".equals(r.getType())
        ));
    }

    @Test
    @DisplayName("查询积分信息应返回余额和等级")
    void shouldReturnPointsInfo() {
        when(pointsRecordMapper.sumPointsByUserId(1L)).thenReturn(250);
        var info = pointsService.getPointsInfo(1L);
        assertThat(info.get("points")).isEqualTo(250);
        assertThat(info.get("level")).isEqualTo(2);
        assertThat(info.get("levelLabel")).isEqualTo("银牌会员");
    }
}