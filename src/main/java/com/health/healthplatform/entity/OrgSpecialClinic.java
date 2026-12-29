package com.health.healthplatform.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDate;

@Data
@TableName("org_special_clinic")
public class OrgSpecialClinic {
    @TableId(type = IdType.AUTO)
    private Integer clinicId;
    private Integer orgId;
    private String clinicName;
    private String clinicAddress;
    private LocalDate openTime;
    private String expertSource;
    private String serviceContent;
}

