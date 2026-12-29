package com.health.healthplatform.dto;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class RouteRequestDTO {
    private BigDecimal startLng;
    private BigDecimal startLat;
    private BigDecimal endLng;
    private BigDecimal endLat;
    private Integer orgId; // 目标医院ID
    private Boolean avoidHighRisk; // 是否规避高风险区域
    private String priority; // 路线优先级: "time" 时间优先, "risk" 风险低优先
}

