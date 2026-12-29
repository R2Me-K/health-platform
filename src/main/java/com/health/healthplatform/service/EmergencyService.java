package com.health.healthplatform.service;

import com.health.healthplatform.entity.CommunityHealthStation;
import com.health.healthplatform.mapper.CommunityHealthStationMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Service
public class EmergencyService {
    
    @Autowired
    private CommunityHealthStationMapper stationMapper;
    
    public List<CommunityHealthStation> findNearbyPharmacies(BigDecimal lng, BigDecimal lat) {
        // 原先第三个参数是 limit（10），现在 mapper 新签名需要 radiusKm (Double) 在前，随后是 limit (Integer)
        double radiusKm = 5.0; // 默认使用 5 公里半径查找药房
        int limit = 10;
        return stationMapper.findNearby(lng, lat, radiusKm, limit);
    }
    
    public String generateEmergencyCall(String phone, BigDecimal lng, BigDecimal lat, String symptoms) {
        // 生成紧急呼叫信息
        return String.format("紧急呼叫120，位置：经度%s，纬度%s，症状：%s", lng, lat, symptoms);
    }
}

