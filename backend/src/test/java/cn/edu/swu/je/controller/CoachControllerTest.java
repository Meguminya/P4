package cn.edu.swu.je.controller;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import cn.edu.swu.je.api.coaches.controller.CoachController;
import cn.edu.swu.je.api.coaches.dto.request.CoachApplyRequest;
import cn.edu.swu.je.api.coaches.dto.response.CoachResponse;
import cn.edu.swu.je.common.ApiResponse;
import jakarta.transaction.Transactional;

@SpringBootTest
@Transactional
@ActiveProfiles("test")
class CoachControllerTest {
    @Autowired private CoachController coachController;

    @Test
    void testApply_Success() {
        CoachApplyRequest req = new CoachApplyRequest();
        req.setExpertise("BASKETBALL");
        ApiResponse<CoachResponse> resp = coachController.apply(req, 2L);
        assertTrue(resp.getSuccess());
    }

    @Test
    void testApply_Duplicate() {
        CoachApplyRequest req = new CoachApplyRequest();
        req.setExpertise("YOGA");
        coachController.apply(req, 2L);
        ApiResponse<CoachResponse> resp = coachController.apply(req, 2L);
        assertFalse(resp.getSuccess());
        assertEquals(400, resp.getCode());
    }
}
