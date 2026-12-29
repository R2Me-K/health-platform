package com.health.healthplatform.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("knowledge_cards")
public class KnowledgeCard {
    @TableId(type = IdType.AUTO)
    private Integer cardId;
    private String diseaseName;
    private String diseaseType;
    private String coreFeatures;
    private String highRiskGroup;
    private String highRiskTime;
    private Integer isInfectious;
    private String transmissionMode;
    private String preventionMethods;
    private String treatmentMethods;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}

