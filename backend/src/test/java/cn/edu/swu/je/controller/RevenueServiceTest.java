package cn.edu.swu.je.controller;

import cn.edu.swu.je.api.coach.service.RevenueService;
import cn.edu.swu.je.mapper.RevenueRecordMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("收益服务单元测试")
class RevenueServiceTest {

    @Mock
    private RevenueRecordMapper revenueRecordMapper;

    private RevenueService revenueService;

    @BeforeEach
    void setUp() {
        revenueService = new RevenueService(revenueRecordMapper);
    }

    @Test
    @DisplayName("查询收益概览应返回总额和单数")
    void shouldReturnRevenueSummary() {
        when(revenueRecordMapper.sumRevenueByCoachUserId(1L)).thenReturn(new BigDecimal("1500.00"));
        when(revenueRecordMapper.countByCoachUserId(1L)).thenReturn(5);
        var summary = revenueService.getRevenueSummary(1L);
        assertThat(summary.get("totalRevenue")).isEqualTo(new BigDecimal("1500.00"));
        assertThat(summary.get("orderCount")).isEqualTo(5);
    }
}