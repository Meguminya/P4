package cn.edu.swu.je.api.points.service;

import cn.edu.swu.je.mapper.PointsRecordMapper;
import cn.edu.swu.je.mapper.UserMapper;
import cn.edu.swu.je.model.PointsRecord;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class PointsService {

    private final PointsRecordMapper pointsRecordMapper;
    private final UserMapper userMapper;

    public Map<String, Object> getPointsInfo(Long userId) {
        Map<String, Object> info = new LinkedHashMap<>();
        info.put("points", pointsRecordMapper.sumPointsByUserId(userId));
        info.put("level", computeLevel(pointsRecordMapper.sumPointsByUserId(userId)));
        info.put("levelLabel", getLevelLabel(computeLevel(pointsRecordMapper.sumPointsByUserId(userId))));
        return info;
    }

    public List<PointsRecord> getRecords(Long userId) {
        return pointsRecordMapper.selectByUserId(userId);
    }

    @Transactional
    public void addPoints(Long userId, int points, String reason, String type) {
        PointsRecord record = PointsRecord.builder()
                .userId(userId)
                .points(points)
                .reason(reason)
                .type(type)
                .build();
        pointsRecordMapper.insert(record);
    }

    public static int computeLevel(int points) {
        if (points >= 1000) return 4;
        if (points >= 500) return 3;
        if (points >= 100) return 2;
        return 1;
    }

    public static String getLevelLabel(int level) {
        switch (level) {
            case 4: return "钻石会员";
            case 3: return "金牌会员";
            case 2: return "银牌会员";
            default: return "铜牌会员";
        }
    }
}