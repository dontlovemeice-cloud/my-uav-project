package com.uav.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "无人机查询条件")
public class UavQueryDTO {

    @Schema(description = "无人机型号(模糊查询)")
    private String model;

    @Schema(description = "制造商(模糊查询)")
    private String manufacturer;

    @Schema(description = "状态: 0-停用 1-正常")
    private Integer status;

    @Schema(description = "当前页码", example = "1")
    private Integer pageNum = 1;

    @Schema(description = "每页大小", example = "10")
    private Integer pageSize = 10;
}
