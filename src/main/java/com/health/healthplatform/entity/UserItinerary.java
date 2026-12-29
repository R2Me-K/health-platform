package com.health.healthplatform.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("user_itinerary")
public class UserItinerary {
    @TableId(type = IdType.AUTO)
    private Integer itineraryId;
    private Integer userId;
    private String location;
    private LocalDate visitDate;
    private String riskLevel;
    private String riskAlert;
    private LocalDateTime createTime;
}

