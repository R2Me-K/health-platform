package com.health.healthplatform.controller;

import com.health.healthplatform.entity.HealthRecord;
import com.health.healthplatform.service.HealthRecordService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/health-record")
@CrossOrigin(origins = "http://localhost:3000")
public class HealthRecordController {
    
    @Autowired
    private HealthRecordService healthRecordService;
    
    @PostMapping("/add")
    public Map<String, Object> addHealthRecord(@RequestBody HealthRecord record) {
        Map<String, Object> result = new HashMap<>();
        healthRecordService.addHealthRecord(record);
        result.put("code", 200);
        result.put("message", "添加成功");
        return result;
    }
    
    @GetMapping("/user/{userId}")
    public Map<String, Object> getUserHealthRecords(@PathVariable Integer userId) {
        Map<String, Object> result = new HashMap<>();
        List<HealthRecord> records = healthRecordService.getUserHealthRecords(userId);
        result.put("code", 200);
        result.put("message", "success");
        result.put("data", records);
        return result;
    }
    
    @GetMapping("/{recordId}")
    public Map<String, Object> getHealthRecordById(@PathVariable Integer recordId) {
        Map<String, Object> result = new HashMap<>();
        HealthRecord record = healthRecordService.getHealthRecordById(recordId);
        result.put("code", 200);
        result.put("message", "success");
        result.put("data", record);
        return result;
    }
}

