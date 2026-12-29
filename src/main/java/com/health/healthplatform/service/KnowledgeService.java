package com.health.healthplatform.service;

import com.health.healthplatform.entity.KnowledgeCard;
import com.health.healthplatform.mapper.CommunityDiseaseCasesMapper;
import com.health.healthplatform.mapper.KnowledgeCardMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.Month;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class KnowledgeService {
    
    @Autowired
    private KnowledgeCardMapper knowledgeCardMapper;
    
    @Autowired
    private CommunityDiseaseCasesMapper diseaseCasesMapper;
    
    public List<KnowledgeCard> getKnowledgeByDiseaseType(String diseaseType) {
        return knowledgeCardMapper.getByDiseaseType(diseaseType);
    }
    
    public List<KnowledgeCard> getKnowledgeBySeason(String season) {
        return knowledgeCardMapper.getBySeason(season);
    }
    
    public List<KnowledgeCard> getAllKnowledge() {
        return knowledgeCardMapper.selectList(null);
    }
    
    public KnowledgeCard getKnowledgeById(Integer cardId) {
        return knowledgeCardMapper.selectById(cardId);
    }
    
    /**
     * 根据区域高发疾病推送防护知识
     * @param districtName 区域名称
     * @return 知识卡片列表
     */
    public List<KnowledgeCard> getKnowledgeByRegionalHighIncidence(String districtName) {
        // 获取当前日期的高发疾病
        LocalDate today = LocalDate.now();
        List<String> highIncidenceDiseases = diseaseCasesMapper.getTopCasesByDate(today, 5)
            .stream()
            .map(c -> c.getDiseaseType())
            .distinct()
            .collect(Collectors.toList());
        
        // 根据高发疾病类型获取知识卡片
        Set<KnowledgeCard> knowledgeSet = new HashSet<>();
        for (String diseaseType : highIncidenceDiseases) {
            List<KnowledgeCard> cards = knowledgeCardMapper.getByDiseaseType(diseaseType);
            if (cards != null) {
                knowledgeSet.addAll(cards);
            }
        }
        
        return new ArrayList<>(knowledgeSet);
    }
    
    /**
     * 根据当前季节获取高发疾病知识
     */
    public List<KnowledgeCard> getKnowledgeByCurrentSeason() {
        Month currentMonth = LocalDate.now().getMonth();
        String season = getSeason(currentMonth);
        return knowledgeCardMapper.getBySeason(season);
    }
    
    private String getSeason(Month month) {
        int monthValue = month.getValue();
        if (monthValue >= 3 && monthValue <= 5) {
            return "春季";
        } else if (monthValue >= 6 && monthValue <= 8) {
            return "夏季";
        } else if (monthValue >= 9 && monthValue <= 11) {
            return "秋季";
        } else {
            return "冬季";
        }
    }
}

