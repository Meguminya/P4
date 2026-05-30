package cn.edu.swu.je.api.coaches.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "教练档案响应")
public class CoachResponse {

    @Schema(description = "教练档案ID")
    private Long id;

    @Schema(description = "用户ID")
    private Long userId;

    @Schema(description = "用户名")
    private String username;

    @Schema(description = "个人简介")
    private String bio;

    @Schema(description = "专长领域")
    private String expertise;

    @Schema(description = "审核状态")
    private String status;

    @Schema(description = "教练等级")
    private String levelName;

    @Schema(description = "公益积分")
    private Integer totalPoints;
}
