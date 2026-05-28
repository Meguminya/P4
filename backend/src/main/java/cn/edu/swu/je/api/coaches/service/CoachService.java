package cn.edu.swu.je.api.coaches.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import cn.edu.swu.je.api.coaches.dto.request.CoachApplyRequest;
import cn.edu.swu.je.api.coaches.dto.response.CoachResponse;
import cn.edu.swu.je.enums.CoachStatus;
import cn.edu.swu.je.mapper.CoachMapper;
import cn.edu.swu.je.mapper.UserMapper;
import cn.edu.swu.je.model.CoachProfile;
import cn.edu.swu.je.model.User;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CoachService {

    private final CoachMapper coachMapper;
    private final UserMapper userMapper;

    @Transactional
    public CoachResponse applyCoach(Long userId, CoachApplyRequest request) {

        User user = userMapper.selectById(userId);
        if (user == null) throw new IllegalArgumentException("用户不存在");

        CoachProfile existing = coachMapper.selectByUserId(userId);
        if (existing != null) throw new IllegalArgumentException("已提交过入驻申请");

        CoachProfile coach = CoachProfile.builder()
                .user(user)
                .bio(request.getBio())
                .expertise(request.getExpertise())
                .certificate(request.getCertificate())
                .status(CoachStatus.PENDING)
                .totalPoints(0)
                .build();
        coachMapper.insert(coach);
        return toResponse(coach);

    }

    public CoachResponse getProfile(Long userId) {
        CoachProfile coach = coachMapper.selectByUserId(userId);
        if (coach == null) throw new IllegalArgumentException("教练档案不存在");
        User user = userMapper.selectById(userId);
        coach.setUser(user);
        return toResponse(coach);

    }

    private CoachResponse toResponse(CoachProfile coach){
        CoachResponse resp = new CoachResponse();
        resp.setId(coach.getId());
        resp.setUserId(coach.getUser().getId());
        resp.setUsername(coach.getUser().getUsername());
        resp.setBio(coach.getBio());
        resp.setExpertise(coach.getExpertise());
        resp.setStatus(coach.getStatus().name());
        resp.setTotalPoints(coach.getTotalPoints());
        return resp;
    }
}
