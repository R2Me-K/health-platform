package com.health.healthplatform.controller;

import com.health.healthplatform.dto.RouteRequestDTO;
import com.health.healthplatform.entity.OrgInfo;
import com.health.healthplatform.mapper.OrgInfoMapper;
import com.health.healthplatform.service.RouteService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/medical-service")
@CrossOrigin(origins = "http://localhost:3000")
public class MedicalServiceController {
    
    @Autowired
    private RouteService routeService;
    
    @Autowired
    private OrgInfoMapper orgInfoMapper;
    
    @GetMapping("/hospitals")
    public Map<String, Object> getHospitals(@RequestParam(required = false) String area) {
        Map<String, Object> result = new HashMap<>();
        List<OrgInfo> hospitals;
        if (area != null && !area.isEmpty()) {
            hospitals = orgInfoMapper.getByArea(area);
        } else {
            hospitals = orgInfoMapper.selectList(null);
        }
        result.put("code", 200);
        result.put("message", "success");
        result.put("data", hospitals);
        return result;
    }
    
    @GetMapping("/hospital/{orgId}")
    public Map<String, Object> getHospitalDetail(@PathVariable Integer orgId) {
        Map<String, Object> result = new HashMap<>();
        OrgInfo hospital = orgInfoMapper.selectById(orgId);
        result.put("code", 200);
        result.put("message", "success");
        result.put("data", hospital);
        return result;
    }
    
    @PostMapping("/plan-route")
    public Map<String, Object> planRoute(@RequestBody RouteRequestDTO request) {
        Map<String, Object> result = new HashMap<>();
        Map<String, Object> routeInfo = routeService.planRoute(request);
        result.put("code", 200);
        result.put("message", "success");
        result.put("data", routeInfo);
        return result;
    }
}

