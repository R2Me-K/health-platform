package com.health.healthplatform.service;

import com.health.healthplatform.dto.RiskLevelDTO;
import com.health.healthplatform.entity.CommunityBase;
import com.health.healthplatform.mapper.CommunityBaseMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class CommunityService {
    
    @Autowired
    private CommunityBaseMapper communityBaseMapper;
    
    public List<RiskLevelDTO> getRiskLevels(String diseaseType, LocalDate recordDate) {
        return communityBaseMapper.getRiskLevels(diseaseType, recordDate);
    }
    
    public List<CommunityBase> getCommunitiesByDistrict(String districtName) {
        return communityBaseMapper.getByDistrict(districtName);
    }
    
    public List<CommunityBase> getAllCommunities() {
        return communityBaseMapper.selectList(null);
    }
}

