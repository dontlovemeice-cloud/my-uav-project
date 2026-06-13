package com.uav.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
@Schema(description = "AI属性生成请求")
public class AiGenerateRequest {

    @NotBlank(message = "无人机型号不能为空")
    @Schema(description = "无人机型号", example = "DJI Mavic 3")
    private String model;
}
