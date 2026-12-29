package com.health.healthplatform.service;

import com.health.healthplatform.entity.HealthRecord;
import com.health.healthplatform.mapper.HealthRecordMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class HealthRecordService {
    
    @Autowired
    private HealthRecordMapper healthRecordMapper;
    
    public void addHealthRecord(HealthRecord record) {
        record.setCreateTime(LocalDateTime.now());
        healthRecordMapper.insert(record);
    }
    
    public List<HealthRecord> getUserHealthRecords(Integer userId) {
        return healthRecordMapper.selectList(
            new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<HealthRecord>()
                .eq("user_id", userId)
                .orderByDesc("record_date")
        );
    }
    
    public HealthRecord getHealthRecordById(Integer recordId) {
        return healthRecordMapper.selectById(recordId);
    }
}

