package com.health.healthplatform.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.health.healthplatform.entity.CommunityDiseaseCases;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDate;
import java.util.List;

@Mapper
public interface CommunityDiseaseCasesMapper extends BaseMapper<CommunityDiseaseCases> {
    
    @Select("SELECT * FROM community_disease_cases WHERE community_name = #{communityName} " +
            "AND disease_type = #{diseaseType} AND record_date = #{recordDate}")
    CommunityDiseaseCases getByCommunityAndDate(@Param("communityName") String communityName,
                                                  @Param("diseaseType") String diseaseType,
                                                  @Param("recordDate") LocalDate recordDate);
    
    @Select("SELECT * FROM community_disease_cases WHERE record_date = #{recordDate} " +
            "ORDER BY new_cases DESC LIMIT #{limit}")
    List<CommunityDiseaseCases> getTopCasesByDate(@Param("recordDate") LocalDate recordDate,
                                                    @Param("limit") Integer limit);
}

