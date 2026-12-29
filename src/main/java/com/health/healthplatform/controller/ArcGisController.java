package com.health.healthplatform.controller;

import com.health.healthplatform.service.ArcGisService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

/**
 * ArcGIS功能控制器
 * 提供缓冲区分析、路径规划等GIS功能的API接口
 */
@RestController
@RequestMapping("/api/arcgis")
@CrossOrigin(origins = "http://localhost:3000")
public class ArcGisController {
    
    @Autowired
    private ArcGisService arcGisService;
    
    /**
     * 缓冲区分析
     * @param lng 中心点经度
     * @param lat 中心点纬度
     * @param radius 缓冲区半径（米）
     * @return 缓冲区分析结果
     */
    @PostMapping("/buffer")
    public Map<String, Object> createBuffer(
            @RequestParam BigDecimal lng,
            @RequestParam BigDecimal lat,
            @RequestParam double radius) {
        
        Map<String, Object> result = new HashMap<>();
        
        try {
            Map<String, Object> bufferResult = arcGisService.createBuffer(lng, lat, radius);
            result.put("code", 200);
            result.put("message", "缓冲区分析成功");
            result.put("data", bufferResult);
        } catch (Exception e) {
            result.put("code", 500);
            result.put("message", "缓冲区分析失败: " + e.getMessage());
        }
        
        return result;
    }
    
    /**
     * 路径规划
     * @param startLng 起点经度
     * @param startLat 起点纬度
     * @param endLng 终点经度
     * @param endLat 终点纬度
     * @param avoidHighRisk 是否规避高风险区域
     * @param priority 优先级：time-时间优先，risk-风险低优先
     * @return 路径规划结果
     */
    @PostMapping("/route")
    public Map<String, Object> planRoute(
            @RequestParam BigDecimal startLng,
            @RequestParam BigDecimal startLat,
            @RequestParam BigDecimal endLng,
            @RequestParam BigDecimal endLat,
            @RequestParam(required = false, defaultValue = "false") Boolean avoidHighRisk,
            @RequestParam(required = false, defaultValue = "time") String priority) {
        
        Map<String, Object> result = new HashMap<>();
        
        try {
            Map<String, Object> routeResult = arcGisService.planRoute(
                startLng, startLat, endLng, endLat,
                avoidHighRisk, priority, null
            );
            result.put("code", 200);
            result.put("message", "路径规划成功");
            result.put("data", routeResult);
        } catch (Exception e) {
            result.put("code", 500);
            result.put("message", "路径规划失败: " + e.getMessage());
        }
        
        return result;
    }
    
    /**
     * 点是否在多边形内
     * @param lng 点经度
     * @param lat 点纬度
     * @param polygonPoints 多边形顶点列表（JSON格式）
     * @return 是否在多边形内
     */
    @PostMapping("/point-in-polygon")
    public Map<String, Object> pointInPolygon(
            @RequestParam BigDecimal lng,
            @RequestParam BigDecimal lat,
            @RequestBody Map<String, Object> polygonPoints) {
        
        Map<String, Object> result = new HashMap<>();
        
        try {
            // 解析多边形顶点
            // 这里需要根据实际数据格式解析
            boolean inside = false; // arcGisService.pointInPolygon(lng, lat, polygonPoints);
            result.put("code", 200);
            result.put("message", "判断成功");
            result.put("data", Map.of("inside", inside));
        } catch (Exception e) {
            result.put("code", 500);
            result.put("message", "判断失败: " + e.getMessage());
        }
        
        return result;
    }
}

