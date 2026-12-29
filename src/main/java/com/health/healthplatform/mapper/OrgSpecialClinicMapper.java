package com.health.healthplatform.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.health.healthplatform.entity.OrgSpecialClinic;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface OrgSpecialClinicMapper extends BaseMapper<OrgSpecialClinic> {
    
    @Select("SELECT * FROM org_special_clinic WHERE org_id = #{orgId}")
    List<OrgSpecialClinic> getByOrgId(@Param("orgId") Integer orgId);
}

