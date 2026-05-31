package cn.edu.swu.je.api.coach.service;

import cn.edu.swu.je.mapper.RevenueRecordMapper;
import cn.edu.swu.je.model.RevenueRecord;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class RevenueService {

    private final RevenueRecordMapper revenueRecordMapper;

    public Map<String, Object> getRevenueSummary(Long coachUserId) {
        Map<String, Object> summary = new LinkedHashMap<>();
        summary.put("totalRevenue", revenueRecordMapper.sumRevenueByCoachUserId(coachUserId));
        summary.put("orderCount", revenueRecordMapper.countByCoachUserId(coachUserId));
        return summary;
    }

    public List<RevenueRecord> getRecords(Long coachUserId) {
        return revenueRecordMapper.selectByCoachUserId(coachUserId);
    }
}