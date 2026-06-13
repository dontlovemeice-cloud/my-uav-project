package com.uav.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Schema(description = "无人机信息请求")
public class UavDTO {

    @Schema(description = "主键ID，更新时必填")
    private Long id;

    @NotBlank(message = "无人机型号不能为空")
    @Schema(description = "无人机型号", example = "DJI Mavic 3")
    private String model;

    @Schema(description = "制造商", example = "大疆创新")
    private String manufacturer;

    @Schema(description = "续航时间(分钟)", example = "46")
    private Integer endurance;

    @Schema(description = "最大载重(kg)", example = "0.90")
    private BigDecimal maxPayload;

    @Schema(description = "抗风等级(1-6级)", example = "5")
    private Integer windResistance;

    @Schema(description = "最大速度(km/h)", example = "75.00")
    private BigDecimal maxSpeed;

    @Schema(description = "最大飞行高度(m)", example = "6000")
    private Integer maxAltitude;

    @Schema(description = "电池容量(mAh)", example = "5000")
    private Integer batteryCapacity;

    @Schema(description = "状态: 0-停用 1-正常", example = "1")
    private Integer status;

    @Schema(description = "备注")
    private String remark;
}
