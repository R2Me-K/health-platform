package com.health.healthplatform.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
@Data
@TableName("community_base")  // 与数据库表名完全一致
public class CommunityBase {
    @TableId(type = IdType.AUTO)
    private Integer id;  // 自增主键，对应数据库id
    private String communityName;  // 社区名称，对应community_name
    private String districtName;  // 所属行政区，对应district_name
    private Integer population;  // 常住人口，对应population
    private Double flowIndex;  // 流动指数，对应flow_index
    private Double featureFactor;  // 特征因子，对应feature_factor
    private String geom;  // 社区边界，对应geom（PostGIS Polygon字符串）

    // 扩展字段（前端用）
    private Double riskScore;  // 风险得分
    private String riskLevel;  // 风险等级（高/中/低）
}