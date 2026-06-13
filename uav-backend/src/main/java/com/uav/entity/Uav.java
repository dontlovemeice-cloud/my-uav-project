package com.uav.entity;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class Uav {

    private Long id;
    private String model;
    private String manufacturer;
    private Integer endurance;
    private BigDecimal maxPayload;
    private Integer windResistance;
    private BigDecimal maxSpeed;
    private Integer maxAltitude;
    private Integer batteryCapacity;
    private Integer status;
    private String remark;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
