package com.health.healthplatform.service;

import com.health.healthplatform.dto.MapMarkerDTO;
import com.health.healthplatform.entity.CommunityBase;
import com.health.healthplatform.entity.CommunityHealthStation;
import com.health.healthplatform.entity.OrgEquipment;
import com.health.healthplatform.entity.OrgInfo;
import com.health.healthplatform.entity.OrgSpecialClinic;
import com.health.healthplatform.mapper.CommunityBaseMapper;
import com.health.healthplatform.mapper.CommunityHealthStationMapper;
import com.health.healthplatform.mapper.OrgEquipmentMapper;
import com.health.healthplatform.mapper.OrgInfoMapper;
import com.health.healthplatform.mapper.OrgSpecialClinicMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.health.healthplatform.util.DistanceUtil;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class HealthMapService {
    
    @Autowired
    private CommunityBaseMapper communityBaseMapper;
    
    @Autowired
    private CommunityHealthStationMapper stationMapper;
    
    @Autowired
    private OrgInfoMapper orgInfoMapper;
    
    @Autowired
    private OrgEquipmentMapper orgEquipmentMapper;
    
    @Autowired
    private OrgSpecialClinicMapper orgSpecialClinicMapper;
    
    public List<MapMarkerDTO> getNearbyResources(BigDecimal lng, BigDecimal lat, Integer radius) {
        List<MapMarkerDTO> markers = new ArrayList<>();
        
        // 计算需要查询的数量（根据半径估算）
        // 原来对 limit 强制最小 20 会在小半径下返回过多结果，改为根据半径比例并限制上下界
        int estimated = Math.max(5, radius / 200); // 每200m 估算 1 条记录，最少 5 条
        int limit = Math.min(50, estimated); // 上限 50，避免一次返回过多数据
        // 将半径（米）转换为公里供 mapper 过滤
        double radiusKm = radius / 1000.0;
        
        // 获取附近医院
        List<OrgInfo> hospitals = orgInfoMapper.findNearby(lng, lat, radiusKm, limit);
        for (OrgInfo org : hospitals) {
            if (org.getLng() != null && org.getLat() != null) {
                MapMarkerDTO marker = new MapMarkerDTO();
                marker.setId(org.getOrgId());
                marker.setName(org.getOrgName());
                marker.setType("hospital");
                marker.setLng(org.getLng());
                marker.setLat(org.getLat());
                marker.setAddress(org.getAddress());
                marker.setLevel(org.getOrgLevel());
                // 计算距离（公里）
                try {
                    double d = DistanceUtil.calculateDistance(lng, lat, org.getLng(), org.getLat());
                    marker.setDistance(d);
                } catch (Exception ignored) {}
                markers.add(marker);
            }
        }
        
        // 获取附近卫生站
        List<CommunityHealthStation> stations = stationMapper.findNearby(lng, lat, radiusKm, limit);
        for (CommunityHealthStation station : stations) {
            if (station.getLng() != null && station.getLat() != null) {
                MapMarkerDTO marker = new MapMarkerDTO();
                marker.setId(station.getStationId());
                marker.setName(station.getStationName());
                marker.setType("station");
                marker.setLng(station.getLng());
                marker.setLat(station.getLat());
                marker.setAddress(station.getAddress());
                try {
                    double d = DistanceUtil.calculateDistance(lng, lat, station.getLng(), station.getLat());
                    marker.setDistance(d);
                } catch (Exception ignored) {}
                markers.add(marker);
            }
        }
        
        return markers;
    }
    
    /**
     * 查询全部资源（不按照半径过滤），可通过 resourceTypes 控制返回类型
     */
    public List<MapMarkerDTO> getAllResources(BigDecimal lng, BigDecimal lat, String resourceTypes) {
        List<MapMarkerDTO> markers = new ArrayList<>();
        boolean needHospital = true;
        boolean needStation = true;
        if (resourceTypes != null && !resourceTypes.isEmpty()) {
            needHospital = resourceTypes.contains("hospital");
            needStation = resourceTypes.contains("station");
        }

        if (needHospital) {
            List<OrgInfo> hospitals = orgInfoMapper.selectList(null);
            for (OrgInfo org : hospitals) {
                if (org.getLng() != null && org.getLat() != null) {
                    MapMarkerDTO marker = new MapMarkerDTO();
                    marker.setId(org.getOrgId());
                    marker.setName(org.getOrgName());
                    marker.setType("hospital");
                    marker.setLng(org.getLng());
                    marker.setLat(org.getLat());
                    marker.setAddress(org.getAddress());
                    marker.setLevel(org.getOrgLevel());
                    try {
                        double d = DistanceUtil.calculateDistance(lng, lat, org.getLng(), org.getLat());
                        marker.setDistance(d);
                    } catch (Exception ignored) {}
                    markers.add(marker);
                }
            }
        }

        if (needStation) {
            List<CommunityHealthStation> stations = stationMapper.selectList(null);
            for (CommunityHealthStation station : stations) {
                if (station.getLng() != null && station.getLat() != null) {
                    MapMarkerDTO marker = new MapMarkerDTO();
                    marker.setId(station.getStationId());
                    marker.setName(station.getStationName());
                    marker.setType("station");
                    marker.setLng(station.getLng());
                    marker.setLat(station.getLat());
                    marker.setAddress(station.getAddress());
                    try {
                        double d = DistanceUtil.calculateDistance(lng, lat, station.getLng(), station.getLat());
                        marker.setDistance(d);
                    } catch (Exception ignored) {}
                    markers.add(marker);
                }
            }
        }

        return markers;
    }
    
    public OrgInfo getOrgDetail(Integer orgId) {
        return orgInfoMapper.selectById(orgId);
    }
    
    public CommunityHealthStation getStationDetail(Integer stationId) {
        return stationMapper.selectById(stationId);
    }
    
    /**
     * 获取医院详细信息（包含设备和特色专科）
     */
    public Map<String, Object> getOrgDetailWithExtras(Integer orgId) {
        Map<String, Object> result = new HashMap<>();
        OrgInfo org = orgInfoMapper.selectById(orgId);
        if (org != null) {
            result.put("orgInfo", org);
            result.put("equipments", orgEquipmentMapper.getByOrgId(orgId));
            result.put("specialClinics", orgSpecialClinicMapper.getByOrgId(orgId));
        }
        return result;
    }
}

