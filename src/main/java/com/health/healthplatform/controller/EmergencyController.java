package com.health.healthplatform.controller;

import com.health.healthplatform.entity.CommunityHealthStation;
import com.health.healthplatform.service.EmergencyService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/emergency")
@CrossOrigin(origins = "http://localhost:3000")
public class EmergencyController {
    
    @Autowired
    private EmergencyService emergencyService;
    
    @PostMapping("/call-120")
    public Map<String, Object> emergencyCall(
            @RequestParam String phone,
            @RequestParam BigDecimal lng,
            @RequestParam BigDecimal lat,
            @RequestParam(required = false) String symptoms) {
        Map<String, Object> result = new HashMap<>();
        String callInfo = emergencyService.generateEmergencyCall(phone, lng, lat, symptoms);
        result.put("code", 200);
        result.put("message", "success");
        result.put("data", callInfo);
        return result;
    }
    
    @GetMapping("/nearby-pharmacies")
    public Map<String, Object> findNearbyPharmacies(
            @RequestParam BigDecimal lng,
            @RequestParam BigDecimal lat) {
        Map<String, Object> result = new HashMap<>();
        List<CommunityHealthStation> pharmacies = emergencyService.findNearbyPharmacies(lng, lat);
        result.put("code", 200);
        result.put("message", "success");
        result.put("data", pharmacies);
        return result;
    }
}

