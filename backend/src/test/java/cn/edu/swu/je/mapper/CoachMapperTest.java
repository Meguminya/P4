package cn.edu.swu.je.mapper;


import cn.edu.swu.je.enums.CoachStatus;
import cn.edu.swu.je.model.CoachLevel;
import cn.edu.swu.je.model.CoachProfile;
import cn.edu.swu.je.model.User;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
 import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
@ActiveProfiles("test")
class CoachMapperTest {

    @Autowired
    private CoachMapper coachMapper;

    @Autowired
    private UserMapper userMapper;

    @Test
    void testInsert() {
        User user = userMapper.selectById(2L);
        CoachProfile coach = CoachProfile.builder()
                .user(user)
                .bio("专业篮球教练")
                .expertise("BASKETBALL")
                .status(CoachStatus.PENDING)
                .totalPoints(0)
                .build();
        int result = coachMapper.insert(coach);
        assertEquals(1, result);
        assertNotNull(coach.getId());
    }

    @Test
    void testSelectByUserId() {
        User user = userMapper.selectById(2L);
        CoachProfile coach = CoachProfile.builder()
                .user(user)
                .expertise("YOGA")
                .status(CoachStatus.ACTIVE)
                .build();
        coachMapper.insert(coach);

        CoachProfile found = coachMapper.selectByUserId(user.getId());
        assertNotNull(found);
        assertEquals("YOGA", found.getExpertise());
    }
}