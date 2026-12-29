package com.health.healthplatform.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.health.healthplatform.entity.CommunityBase;
import com.health.healthplatform.dto.RiskLevelDTO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDate;
import java.util.List;

@Mapper
public interface CommunityBaseMapper extends BaseMapper<CommunityBase> {
    
    @Select("SELECT cb.community_name, cb.district_name, cdc.new_cases, " +
            "(cdc.new_cases::FLOAT / cb.population) * cb.flow_index * 1.2 * cb.feature_factor AS risk_score, " +
            "CASE " +
            "  WHEN (cdc.new_cases::FLOAT / cb.population) * cb.flow_index * 1.2 * cb.feature_factor >= 0.002 THEN '高风险' " +
            "  WHEN (cdc.new_cases::FLOAT / cb.population) * cb.flow_index * 1.2 * cb.feature_factor >= 0.001 THEN '中风险' " +
            "  ELSE '低风险' " +
            "END AS risk_level, " +
            "cdc.disease_type, cb.geom " +
            "FROM community_base cb " +
            "JOIN community_disease_cases cdc ON cb.community_name = cdc.community_name " +
            "WHERE cdc.disease_type = #{diseaseType} AND cdc.record_date = #{recordDate}")
    List<RiskLevelDTO> getRiskLevels(@Param("diseaseType") String diseaseType, 
                                       @Param("recordDate") LocalDate recordDate);
    
    @Select("SELECT * FROM community_base WHERE district_name = #{districtName}")
    List<CommunityBase> getByDistrict(@Param("districtName") String districtName);
}

