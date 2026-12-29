package com.health.healthplatform.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.health.healthplatform.entity.CommunityHealthStation;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.math.BigDecimal;
import java.util.List;

@Mapper
public interface CommunityHealthStationMapper extends BaseMapper<CommunityHealthStation> {
    
    @Select("SELECT *, " +
            "(6371 * acos(LEAST(1.0, cos(radians(#{lat})) * cos(radians(lat)) * " +
            "cos(radians(lng) - radians(#{lng})) + sin(radians(#{lat})) * sin(radians(lat))))) AS distance " +
            "FROM community_health_station " +
            "WHERE lat IS NOT NULL AND lng IS NOT NULL " +
            "AND (6371 * acos(LEAST(1.0, cos(radians(#{lat})) * cos(radians(lat)) * " +
            "cos(radians(lng) - radians(#{lng})) + sin(radians(#{lat})) * sin(radians(lat))))) <= #{radiusKm} " +
            "ORDER BY distance LIMIT #{limit}")
    List<CommunityHealthStation> findNearby(@Param("lng") BigDecimal lng, 
                                            @Param("lat") BigDecimal lat, 
                                            @Param("radiusKm") Double radiusKm,
                                            @Param("limit") Integer limit);
}

