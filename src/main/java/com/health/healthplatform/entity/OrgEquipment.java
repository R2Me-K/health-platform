package com.health.healthplatform.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDate;

@Data
@TableName("org_equipment")
public class OrgEquipment {
    @TableId(type = IdType.AUTO)
    private Integer eqId;
    private Integer orgId;
    private String equipmentType;
    private String equipmentName;
    private Integer hasLicense;
    private String licenseNo;
    private LocalDate licenseTime;
    private String institutionProperty;
}

