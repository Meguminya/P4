package cn.edu.swu.je.api.coaches.dto.request;

import lombok.Data;

@Data
public class CoachApplyRequest {
    private String bio;
    private String expertise;
    private String certificate;

}
