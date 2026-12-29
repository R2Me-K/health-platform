package com.health.healthplatform.controller;

import com.health.healthplatform.entity.KnowledgeCard;
import com.health.healthplatform.service.KnowledgeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/knowledge")
@CrossOrigin(origins = "http://localhost:3000")
public class KnowledgeController {
    
    @Autowired
    private KnowledgeService knowledgeService;
    
    @GetMapping("/list")
    public Map<String, Object> getAllKnowledge(
            @RequestParam(required = false) String diseaseType,
            @RequestParam(required = false) String season) {
        Map<String, Object> result = new HashMap<>();
        List<KnowledgeCard> cards;
        if (diseaseType != null && !diseaseType.isEmpty()) {
            cards = knowledgeService.getKnowledgeByDiseaseType(diseaseType);
        } else if (season != null && !season.isEmpty()) {
            cards = knowledgeService.getKnowledgeBySeason(season);
        } else {
            cards = knowledgeService.getAllKnowledge();
        }
        result.put("code", 200);
        result.put("message", "success");
        result.put("data", cards);
        return result;
    }
    
    @GetMapping("/{cardId}")
    public Map<String, Object> getKnowledgeById(@PathVariable Integer cardId) {
        Map<String, Object> result = new HashMap<>();
        KnowledgeCard card = knowledgeService.getKnowledgeById(cardId);
        result.put("code", 200);
        result.put("message", "success");
        result.put("data", card);
        return result;
    }
    
    @GetMapping("/regional/{districtName}")
    public Map<String, Object> getKnowledgeByRegionalHighIncidence(@PathVariable String districtName) {
        Map<String, Object> result = new HashMap<>();
        List<KnowledgeCard> cards = knowledgeService.getKnowledgeByRegionalHighIncidence(districtName);
        result.put("code", 200);
        result.put("message", "success");
        result.put("data", cards);
        return result;
    }
    
    @GetMapping("/seasonal")
    public Map<String, Object> getKnowledgeByCurrentSeason() {
        Map<String, Object> result = new HashMap<>();
        List<KnowledgeCard> cards = knowledgeService.getKnowledgeByCurrentSeason();
        result.put("code", 200);
        result.put("message", "success");
        result.put("data", cards);
        return result;
    }
}

