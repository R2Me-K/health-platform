package com.health.healthplatform.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("org_info")
public class OrgInfo {
    @TableId(type = IdType.AUTO)
    private Integer orgId;
    private String orgName;
    private String orgAlias;
    private String orgType;
    private String orgLevel;
    private String area;
    private String address;
    private String contactPhone;
    private String fax;
    private String email;
    private String website;
    private String businessType;
    private String keyDepartment;
    private Integer isMedicalInsurance;
    private String rankInfo;
    private Integer isBookable;
    private Integer isConsultable;
    private LocalDateTime createTime;
    private BigDecimal lng;
    private BigDecimal lat;
}

