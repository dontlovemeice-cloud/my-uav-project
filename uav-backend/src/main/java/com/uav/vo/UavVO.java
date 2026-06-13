package com.uav.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Schema(description = "无人机信息视图")
public class UavVO {

    @Schema(description = "主键ID")
    private Long id;

    @Schema(description = "无人机型号")
    private String model;

    @Schema(description = "制造商")
    private String manufacturer;

    @Schema(description = "续航时间(分钟)")
    private Integer endurance;

    @Schema(description = "最大载重(kg)")
    private BigDecimal maxPayload;

    @Schema(description = "抗风等级")
    private Integer windResistance;

    @Schema(description = "最大速度(km/h)")
    private BigDecimal maxSpeed;

    @Schema(description = "最大飞行高度(m)")
    private Integer maxAltitude;

    @Schema(description = "电池容量(mAh)")
    private Integer batteryCapacity;

    @Schema(description = "状态: 0-停用 1-正常")
    private Integer status;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Schema(description = "更新时间")
    private LocalDateTime updateTime;
}
