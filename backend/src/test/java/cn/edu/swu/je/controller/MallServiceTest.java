package cn.edu.swu.je.controller;

import cn.edu.swu.je.api.mall.service.MallService;
import cn.edu.swu.je.mapper.ExchangeRecordMapper;
import cn.edu.swu.je.mapper.MallItemMapper;
import cn.edu.swu.je.mapper.PointsRecordMapper;
import cn.edu.swu.je.model.ExchangeRecord;
import cn.edu.swu.je.model.MallItem;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("积分商城服务单元测试")
class MallServiceTest {

    @Mock
    private MallItemMapper mallItemMapper;
    @Mock
    private ExchangeRecordMapper exchangeRecordMapper;
    @Mock
    private PointsRecordMapper pointsRecordMapper;

    private MallService mallService;

    @BeforeEach
    void setUp() {
        mallService = new MallService(mallItemMapper, exchangeRecordMapper, pointsRecordMapper);
    }

    @Test
    @DisplayName("积分不足时应抛出异常")
    void shouldFailWhenPointsInsufficient() {
        MallItem item = MallItem.builder().id(1L).name("测试商品").points(500).stock(10).enabled(true).build();
        when(mallItemMapper.selectById(1L)).thenReturn(item);
        when(pointsRecordMapper.sumPointsByUserId(1L)).thenReturn(100);
        assertThatThrownBy(() -> mallService.exchange(1L, 1L))
                .hasMessageContaining("积分不足");
    }

    @Test
    @DisplayName("库存不足时应抛出异常")
    void shouldFailWhenOutOfStock() {
        MallItem item = MallItem.builder().id(1L).name("测试商品").points(100).stock(0).enabled(true).build();
        when(mallItemMapper.selectById(1L)).thenReturn(item);
        assertThatThrownBy(() -> mallService.exchange(1L, 1L))
                .hasMessageContaining("库存不足");
    }

    @Test
    @DisplayName("兑换成功应扣减库存和积分")
    void shouldExchangeSuccessfully() {
        MallItem item = MallItem.builder().id(1L).name("测试商品").points(100).stock(5).enabled(true).build();
        when(mallItemMapper.selectById(1L)).thenReturn(item);
        when(pointsRecordMapper.sumPointsByUserId(1L)).thenReturn(500);
        ExchangeRecord result = mallService.exchange(1L, 1L);
        verify(mallItemMapper).decrementStock(1L);
        verify(pointsRecordMapper).insert(any());
        verify(exchangeRecordMapper).insert(any());
        assertThat(result.getStatus()).isEqualTo("COMPLETED");
    }
}