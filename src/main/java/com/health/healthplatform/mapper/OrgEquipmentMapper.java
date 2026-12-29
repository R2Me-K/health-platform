package com.health.healthplatform.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.health.healthplatform.entity.OrgEquipment;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface OrgEquipmentMapper extends BaseMapper<OrgEquipment> {
    
    @Select("SELECT * FROM org_equipment WHERE org_id = #{orgId}")
    List<OrgEquipment> getByOrgId(@Param("orgId") Integer orgId);
}

