package com.health.healthplatform.controller;

import com.health.healthplatform.dto.RiskLevelDTO;
import com.health.healthplatform.entity.CommunityBase;
import com.health.healthplatform.service.CommunityService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/community")
@CrossOrigin(origins = "http://localhost:3000")
public class CommunityController {
    
    @Autowired
    private CommunityService communityService;
    
    @GetMapping("/risk-levels")
    public Map<String, Object> getRiskLevels(
            @RequestParam(defaultValue = "流感") String diseaseType,
            @RequestParam(required = false) String recordDate) {
        Map<String, Object> result = new HashMap<>();
        LocalDate date = recordDate != null ? LocalDate.parse(recordDate) : LocalDate.now();
        List<RiskLevelDTO> risks = communityService.getRiskLevels(diseaseType, date);
        result.put("code", 200);
        result.put("message", "success");
        result.put("data", risks);
        return result;
    }
    
    @GetMapping("/list")
    public Map<String, Object> getAllCommunities(
            @RequestParam(required = false) String districtName) {
        Map<String, Object> result = new HashMap<>();
        List<CommunityBase> communities;
        if (districtName != null && !districtName.isEmpty()) {
            communities = communityService.getCommunitiesByDistrict(districtName);
        } else {
            communities = communityService.getAllCommunities();
        }
        result.put("code", 200);
        result.put("message", "success");
        result.put("data", communities);
        return result;
    }
}

