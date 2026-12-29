package com.health.healthplatform.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDate;

@Data
@TableName("community_disease_cases")  // 与数据库表名一致
public class CommunityDiseaseCases {
    @TableId(type = IdType.AUTO)
    private Integer id;  // 自增主键
    private String communityName;  // 社区名称（外键关联community_base）
    private String diseaseType;  // 传染病类型，对应disease_type
    private Integer newCases;  // 当日新增病例，对应new_cases
    private LocalDate recordDate;  // 记录日期，对应record_date
}