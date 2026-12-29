package com.health.healthplatform.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;

@Data
@TableName("community_health_station")
public class CommunityHealthStation {
    @TableId(type = IdType.AUTO)
    private Integer stationId;
    private String stationName;
    private String district;
    private String street;
    private String address;
    private BigDecimal lng;
    private BigDecimal lat;
    private String establishTime;
    private String businessScope;
    private String scale;
    private String remark;
}

