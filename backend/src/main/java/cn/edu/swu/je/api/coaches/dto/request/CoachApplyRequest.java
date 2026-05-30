package cn.edu.swu.je.api.coaches.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "教练入驻申请请求")
public class CoachApplyRequest {

    @Schema(description = "个人简介", example = "5年健身教练经验，擅长体能训练")
    private String bio;

    @Schema(description = "专长领域", example = "体能训练、篮球指导")
    private String expertise;

    @Schema(description = "资质证书", example = "国家健身教练资格证")
    private String certificate;
}
