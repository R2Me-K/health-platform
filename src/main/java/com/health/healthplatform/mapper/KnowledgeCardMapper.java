package com.health.healthplatform.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.health.healthplatform.entity.KnowledgeCard;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface KnowledgeCardMapper extends BaseMapper<KnowledgeCard> {
    
    @Select("SELECT * FROM knowledge_cards WHERE disease_type = #{diseaseType}")
    List<KnowledgeCard> getByDiseaseType(@Param("diseaseType") String diseaseType);
    
    @Select("SELECT * FROM knowledge_cards WHERE high_risk_time LIKE CONCAT('%', #{season}, '%')")
    List<KnowledgeCard> getBySeason(@Param("season") String season);
}

