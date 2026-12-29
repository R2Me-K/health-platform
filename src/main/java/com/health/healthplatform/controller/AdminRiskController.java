package com.health.healthplatform.controller;

import com.health.healthplatform.dto.RiskLevelDTO;
import com.health.healthplatform.service.RiskService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 管理端-风险管理接口
 * 目前先复用现有算法做一次“重新计算”，后续可以在这里接入 ArcGIS 分析结果。
 */
@RestController
@RequestMapping("/api/admin/risk")
@CrossOrigin(origins = "http://localhost:3000")
public class AdminRiskController {

    @Autowired
    private RiskService riskService;

    /**
     * 重新计算指定疾病的区域风险等级
     * 简化实现：当前只是触发一次查询并返回结果，后续可改为写入快照表。
     */
    @PostMapping("/recalculate")
    public Map<String, Object> recalculateRisk(
            @RequestParam(defaultValue = "流感") String diseaseType) {
        Map<String, Object> result = new HashMap<>();
        LocalDate today = LocalDate.now();
        List<RiskLevelDTO> risks = riskService.getRegionalRiskLevels(diseaseType);
        result.put("code", 200);
        result.put("message", "recalculate success (" + today + ")");
        result.put("data", risks);
        return result;
    }
}


