package com.health.healthplatform.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("health_records")
public class HealthRecord {
    @TableId(type = IdType.AUTO)
    private Integer recordId;
    private Integer userId;
    private LocalDate recordDate;
    private String healthStatus;
    private String symptoms;
    private Double temperature;
    private String notes;
    private LocalDateTime createTime;
}

