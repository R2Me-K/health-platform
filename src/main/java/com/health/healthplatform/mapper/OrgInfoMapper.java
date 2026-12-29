package com.health.healthplatform.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.health.healthplatform.entity.OrgInfo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.math.BigDecimal;
import java.util.List;

@Mapper
public interface OrgInfoMapper extends BaseMapper<OrgInfo> {
    
    @Select("SELECT *, " +
            "(6371 * acos(LEAST(1.0, cos(radians(#{lat})) * cos(radians(lat)) * " +
            "cos(radians(lng) - radians(#{lng})) + sin(radians(#{lat})) * sin(radians(lat))))) AS distance " +
            "FROM org_info " +
            "WHERE lng IS NOT NULL AND lat IS NOT NULL " +
            "AND (6371 * acos(LEAST(1.0, cos(radians(#{lat})) * cos(radians(lat)) * " +
            "cos(radians(lng) - radians(#{lng})) + sin(radians(#{lat})) * sin(radians(lat))))) <= #{radiusKm} " +
            "ORDER BY distance LIMIT #{limit}")
    List<OrgInfo> findNearby(@Param("lng") BigDecimal lng, 
                            @Param("lat") BigDecimal lat, 
                            @Param("radiusKm") Double radiusKm,
                            @Param("limit") Integer limit);
    
    @Select("SELECT * FROM org_info WHERE area = #{area}")
    List<OrgInfo> getByArea(@Param("area") String area);
    
    @Select("SELECT * FROM org_info WHERE org_level LIKE CONCAT('%', #{level}, '%')")
    List<OrgInfo> getByLevel(@Param("level") String level);
}

