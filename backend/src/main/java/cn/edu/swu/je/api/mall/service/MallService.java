package cn.edu.swu.je.api.mall.service;

import cn.edu.swu.je.mapper.ExchangeRecordMapper;
import cn.edu.swu.je.mapper.MallItemMapper;
import cn.edu.swu.je.mapper.PointsRecordMapper;
import cn.edu.swu.je.model.ExchangeRecord;
import cn.edu.swu.je.model.MallItem;
import cn.edu.swu.je.model.PointsRecord;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class MallService {

    private final MallItemMapper mallItemMapper;
    private final ExchangeRecordMapper exchangeRecordMapper;
    private final PointsRecordMapper pointsRecordMapper;

    public List<MallItem> getItems() {
        return mallItemMapper.selectEnabled();
    }

    public List<ExchangeRecord> getExchangeRecords(Long userId) {
        return exchangeRecordMapper.selectByUserId(userId);
    }

    @Transactional
    public ExchangeRecord exchange(Long userId, Long itemId) {
        MallItem item = mallItemMapper.selectById(itemId);
        if (item == null || !item.getEnabled()) {
            throw new IllegalArgumentException("商品不存在或已下架");
        }
        if (item.getStock() <= 0) {
            throw new IllegalArgumentException("商品库存不足");
        }
        int balance = pointsRecordMapper.sumPointsByUserId(userId);
        if (balance < item.getPoints()) {
            throw new IllegalArgumentException("积分不足，需要" + item.getPoints() + "积分，当前" + balance + "积分");
        }
        mallItemMapper.decrementStock(itemId);
        PointsRecord spend = PointsRecord.builder()
                .userId(userId).points(-item.getPoints())
                .reason("兑换: " + item.getName()).type("SPEND").build();
        pointsRecordMapper.insert(spend);
        ExchangeRecord record = ExchangeRecord.builder()
                .userId(userId).itemId(itemId).itemName(item.getName())
                .points(item.getPoints()).status("COMPLETED").build();
        exchangeRecordMapper.insert(record);
        return record;
    }
}