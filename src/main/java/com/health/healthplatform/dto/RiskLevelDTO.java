package com.health.healthplatform.dto;

import lombok.Data;

@Data
public class RiskLevelDTO {
    private String communityName;
    private String districtName;
    private Integer newCases;
    private Double riskScore;
    private String riskLevel;
    private String diseaseType;
    private String geom; // 地理边界字符串
}

