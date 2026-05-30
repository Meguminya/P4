package cn.edu.swu.je.service;


import cn.edu.swu.je.api.coaches.dto.request.CoachApplyRequest;
import cn.edu.swu.je.api.coaches.dto.response.CoachResponse;
import cn.edu.swu.je.api.coaches.service.CoachService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
@ActiveProfiles("test")
class CoachServiceTest {

    @Autowired
    private CoachService coachService;

    @Test
    void testApplyCoach() {
        CoachApplyRequest request = new CoachApplyRequest();
        request.setBio("5年篮球教学经验");
        request.setExpertise("BASKETBALL");

        CoachResponse response = coachService.applyCoach(2L, request);
        assertNotNull(response);
        assertEquals("PENDING", response.getStatus());
    }

    @Test
    void testGetProfile() {
        CoachApplyRequest request = new CoachApplyRequest();
        request.setExpertise("YOGA");
        coachService.applyCoach(2L, request);

        CoachResponse response = coachService.getProfile(2L);
        assertNotNull(response);
        assertEquals("YOGA", response.getExpertise());
    }

    @Test
    void testGetProfile_NotFound() {
        assertThrows(IllegalArgumentException.class,
                () -> coachService.getProfile(9999L));
    }
}
