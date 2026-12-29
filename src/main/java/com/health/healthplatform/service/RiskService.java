package com.health.healthplatform.service;

import com.health.healthplatform.dto.RiskLevelDTO;
import com.health.healthplatform.entity.CommunityBase;
import com.health.healthplatform.entity.UserItinerary;
import com.health.healthplatform.mapper.CommunityBaseMapper;
import com.health.healthplatform.mapper.UserItineraryMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class RiskService {
    
    @Autowired
    private CommunityBaseMapper communityBaseMapper;
    
    @Autowired
    private UserItineraryMapper itineraryMapper;
    
    public List<RiskLevelDTO> getRegionalRiskLevels(String diseaseType) {
        LocalDate today = LocalDate.now();
        List<RiskLevelDTO> risks = communityBaseMapper.getRiskLevels(diseaseType, today);
        
        // 如果今天没有数据，尝试获取最近的数据
        if (risks == null || risks.isEmpty()) {
            LocalDate yesterday = today.minusDays(1);
            risks = communityBaseMapper.getRiskLevels(diseaseType, yesterday);
        }
        
        return risks != null ? risks : new java.util.ArrayList<>();
    }
    
    public String checkItineraryRisk(Integer userId, String location, LocalDate visitDate) {
        // 根据位置匹配社区风险等级
        List<CommunityBase> communities = communityBaseMapper.selectList(null);
        String riskLevel = "低风险";
        
        // 简化匹配逻辑，实际应该根据地理位置精确匹配
        if (communities != null && location != null) {
            for (CommunityBase community : communities) {
                if (community.getDistrictName() != null && location.contains(community.getDistrictName())) {
                    // 查询该社区的风险等级
                    List<RiskLevelDTO> risks = communityBaseMapper.getRiskLevels("流感", visitDate);
                    if (risks != null) {
                        for (RiskLevelDTO risk : risks) {
                            if (risk.getCommunityName() != null && 
                                risk.getCommunityName().equals(community.getCommunityName())) {
                                riskLevel = risk.getRiskLevel();
                                break;
                            }
                        }
                    }
                    break;
                }
            }
        }
        
        // 保存行程记录
        UserItinerary itinerary = new UserItinerary();
        itinerary.setUserId(userId);
        itinerary.setLocation(location);
        itinerary.setVisitDate(visitDate);
        itinerary.setRiskLevel(riskLevel);
        itinerary.setRiskAlert("您访问的" + location + "区域当前风险等级为：" + riskLevel);
        itineraryMapper.insert(itinerary);
        
        return riskLevel;
    }
    
    public List<UserItinerary> getUserItineraries(Integer userId) {
        return itineraryMapper.selectList(
            new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<UserItinerary>()
                .eq("user_id", userId)
                .orderByDesc("visit_date")
        );
    }
}

