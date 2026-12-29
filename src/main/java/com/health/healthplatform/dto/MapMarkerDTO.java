package com.health.healthplatform.dto;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class MapMarkerDTO {
    private Integer id;
    private String name;
    private String type; // hospital, station, community
    private BigDecimal lng;
    private BigDecimal lat;
    private String address;
    private String riskLevel; // 仅社区有
    private String level; // 医院等级
    private Double distance; // 距离（公里）
}

