package cn.edu.swu.je.api.coaches.dto.response;

import lombok.Data;

@Data
public class CoachResponse {

    private Long id;
    private Long userId;
    private String username;

    private String bio;
    private String expertise;

    private String status;
    private String levelName;
    private Integer totalPoints;

}
