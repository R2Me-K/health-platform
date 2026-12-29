package com.health.healthplatform.controller;

import com.health.healthplatform.dto.MapMarkerDTO;
import com.health.healthplatform.entity.CommunityHealthStation;
import com.health.healthplatform.entity.OrgInfo;
import com.health.healthplatform.service.HealthMapService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/health-map")
@CrossOrigin(origins = "http://localhost:3000")
public class HealthMapController {
    
    @Autowired
    private HealthMapService healthMapService;
    
    @GetMapping("/nearby-resources")
    public Map<String, Object> getNearbyResources(
            @RequestParam BigDecimal lng,
            @RequestParam BigDecimal lat,
            @RequestParam(defaultValue = "5000") Integer radius,
            @RequestParam(required = false) String resourceTypes,
            @RequestParam(defaultValue = "false") boolean all) {
        Map<String, Object> result = new HashMap<>();
        List<MapMarkerDTO> markers;
        if (all) {
            markers = healthMapService.getAllResources(lng, lat, resourceTypes);
        } else {
            markers = healthMapService.getNearbyResources(lng, lat, radius);
        }
        result.put("code", 200);
        result.put("message", "success");
        result.put("data", markers);
        return result;
    }
    
    @GetMapping("/org/{orgId}")
    public Map<String, Object> getOrgDetail(@PathVariable Integer orgId) {
        Map<String, Object> result = new HashMap<>();
        OrgInfo org = healthMapService.getOrgDetail(orgId);
        result.put("code", 200);
        result.put("message", "success");
        result.put("data", org);
        return result;
    }
    
    @GetMapping("/org/{orgId}/detail")
    public Map<String, Object> getOrgDetailWithExtras(@PathVariable Integer orgId) {
        Map<String, Object> result = new HashMap<>();
        Map<String, Object> detail = healthMapService.getOrgDetailWithExtras(orgId);
        result.put("code", 200);
        result.put("message", "success");
        result.put("data", detail);
        return result;
    }
    
    @GetMapping("/station/{stationId}")
    public Map<String, Object> getStationDetail(@PathVariable Integer stationId) {
        Map<String, Object> result = new HashMap<>();
        CommunityHealthStation station = healthMapService.getStationDetail(stationId);
        result.put("code", 200);
        result.put("message", "success");
        result.put("data", station);
        return result;
    }
}

