package cn.edu.swu.je.controller;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import cn.edu.swu.je.api.coaches.controller.CoachController;
import cn.edu.swu.je.api.coaches.dto.request.CoachApplyRequest;
import cn.edu.swu.je.api.coaches.dto.response.CoachResponse;
import cn.edu.swu.je.common.ApiResponse;

@SpringBootTest
@Transactional
@ActiveProfiles("test")
class CoachControllerTest {
    @Autowired private CoachController coachController;

    @Test
    void testApply_Success() {
        CoachApplyRequest req = new CoachApplyRequest();
        req.setExpertise("BASKETBALL");
        ApiResponse<CoachResponse> resp = coachController.apply(req, 3L);
        assertTrue(resp.getSuccess());
    }

    @Test
    void testApply_Duplicate() {
        CoachApplyRequest req = new CoachApplyRequest();
        req.setExpertise("YOGA");
        coachController.apply(req, 4L);
        ApiResponse<CoachResponse> resp = coachController.apply(req, 4L);
        assertFalse(resp.getSuccess());
        assertEquals(400, resp.getCode());
    }
}
