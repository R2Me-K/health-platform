package com.health.healthplatform.controller;

import com.health.healthplatform.entity.HealthRecord;
import com.health.healthplatform.entity.KnowledgeCard;
import com.health.healthplatform.service.HealthRecordService;
import com.health.healthplatform.service.KnowledgeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 个人健康助手Controller
 */
@RestController
@RequestMapping("/api/health-assistant")
@CrossOrigin(origins = "http://localhost:3000")
public class HealthAssistantController {
    
    @Autowired
    private KnowledgeService knowledgeService;
    
    @Autowired
    private HealthRecordService healthRecordService;
    
    /**
     * 获取健康知识推送（根据区域高发疾病）
     */
    @GetMapping("/knowledge/push")
    public Map<String, Object> getKnowledgePush(
            @RequestParam(required = false) String districtName) {
        Map<String, Object> result = new HashMap<>();
        List<KnowledgeCard> cards;
        if (districtName != null && !districtName.isEmpty()) {
            cards = knowledgeService.getKnowledgeByRegionalHighIncidence(districtName);
        } else {
            cards = knowledgeService.getKnowledgeByCurrentSeason();
        }
        result.put("code", 200);
        result.put("message", "success");
        result.put("data", cards);
        return result;
    }
    
    /**
     * 获取个人健康记录
     */
    @GetMapping("/records/{userId}")
    public Map<String, Object> getUserHealthRecords(@PathVariable Integer userId) {
        Map<String, Object> result = new HashMap<>();
        List<HealthRecord> records = healthRecordService.getUserHealthRecords(userId);
        result.put("code", 200);
        result.put("message", "success");
        result.put("data", records);
        return result;
    }
    
    /**
     * 添加健康记录
     */
    @PostMapping("/records/add")
    public Map<String, Object> addHealthRecord(@RequestBody HealthRecord record) {
        Map<String, Object> result = new HashMap<>();
        healthRecordService.addHealthRecord(record);
        result.put("code", 200);
        result.put("message", "添加成功");
        return result;
    }
}

