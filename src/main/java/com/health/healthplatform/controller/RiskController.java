package com.health.healthplatform.controller;

import com.health.healthplatform.dto.RiskLevelDTO;
import com.health.healthplatform.entity.UserItinerary;
import com.health.healthplatform.service.RiskService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/risk")
@CrossOrigin(origins = "http://localhost:3000")
public class RiskController {
    
    @Autowired
    private RiskService riskService;
    
    @GetMapping("/regional-risk")
    public Map<String, Object> getRegionalRiskLevels(
            @RequestParam(defaultValue = "流感") String diseaseType) {
        Map<String, Object> result = new HashMap<>();
        List<RiskLevelDTO> risks = riskService.getRegionalRiskLevels(diseaseType);
        result.put("code", 200);
        result.put("message", "success");
        result.put("data", risks);
        return result;
    }
    
    @PostMapping("/check-itinerary")
    public Map<String, Object> checkItineraryRisk(
            @RequestParam Integer userId,
            @RequestParam String location,
            @RequestParam String visitDate) {
        Map<String, Object> result = new HashMap<>();
        LocalDate date = LocalDate.parse(visitDate);
        String riskLevel = riskService.checkItineraryRisk(userId, location, date);
        result.put("code", 200);
        result.put("message", "success");
        result.put("data", riskLevel);
        return result;
    }
    
    @GetMapping("/itinerary/{userId}")
    public Map<String, Object> getUserItineraries(@PathVariable Integer userId) {
        Map<String, Object> result = new HashMap<>();
        List<UserItinerary> itineraries = riskService.getUserItineraries(userId);
        result.put("code", 200);
        result.put("message", "success");
        result.put("data", itineraries);
        return result;
    }
}

