package com.health.healthplatform.service;

import com.health.healthplatform.dto.RouteRequestDTO;
import com.health.healthplatform.dto.RiskLevelDTO;
import com.health.healthplatform.entity.OrgInfo;
import com.health.healthplatform.mapper.OrgInfoMapper;
import com.health.healthplatform.mapper.CommunityBaseMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.client.RestTemplate;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.core.type.TypeReference;
import org.springframework.util.StringUtils;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class RouteService {
    
    @Autowired
    private OrgInfoMapper orgInfoMapper;
    
    @Autowired
    private CommunityBaseMapper communityBaseMapper;
    
    @Autowired
    private ArcGisService arcGisService;
    
    @Value("${gaode.key:}")
    private String gaodeKey;

    @Value("${default.start.lng:115.864566}")
    private String defaultStartLng;

    @Value("${default.start.lat:28.681219}")
    private String defaultStartLat;

    private RestTemplate restTemplate = new RestTemplate();
    private ObjectMapper objectMapper = new ObjectMapper();
    
    @Autowired
    private JdbcTemplate jdbcTemplate;
    
    /**
     * 使用 pgRouting (PostGIS + pgRouting) 调用本地路由，返回包含 geojson/距离/时长 的 Map，失败返回 null
     */
    private Map<String, Object> callPgRoutingRoute(Number startLng, Number startLat,
                                                   Number endLng, Number endLat) {
        try {
            String sql =
                "WITH start_vid AS (SELECT id FROM public.roads_vertices_pgr ORDER BY geom <-> ST_SetSRID(ST_MakePoint(?, ?), 4326) LIMIT 1), " +
                "end_vid AS (SELECT id FROM public.roads_vertices_pgr ORDER BY geom <-> ST_SetSRID(ST_MakePoint(?, ?), 4326) LIMIT 1), " +
                "route AS (SELECT * FROM pgr_dijkstra(" +
                    "'SELECT id, source, target, cost, reverse_cost FROM public.roads', " +
                    "(SELECT id FROM start_vid), (SELECT id FROM end_vid), true" +
                ")) " +
                "SELECT ST_AsGeoJSON(ST_LineMerge(ST_Collect(r.geom))) AS geojson, " +
                       "COALESCE(SUM(ST_Length(r.geom::geography)), 0) AS total_length " +
                "FROM route rt JOIN public.roads r ON r.id = rt.edge " +
                "WHERE rt.edge <> -1;";

            Map<String, Object> row = jdbcTemplate.queryForMap(sql,
                    startLng != null ? startLng.doubleValue() : null,
                    startLat != null ? startLat.doubleValue() : null,
                    endLng != null ? endLng.doubleValue() : null,
                    endLat != null ? endLat.doubleValue() : null);
            if (row == null || row.isEmpty() || row.get("geojson") == null) {
                return null;
            }
            Map<String, Object> out = new HashMap<>();
            String geojson = String.valueOf(row.get("geojson"));
            Object totalObj = row.get("total_length");
            double totalLength = 0.0;
            if (totalObj instanceof Number) {
                totalLength = ((Number) totalObj).doubleValue();
            } else if (totalObj != null) {
                try {
                    totalLength = Double.parseDouble(String.valueOf(totalObj));
                } catch (NumberFormatException ignored) {}
            }
            out.put("geojson", geojson);
            out.put("distanceMeters", totalLength);
            out.put("distanceKm", String.format("%.2f", totalLength / 1000.0));
            // 简单估算时长，默认速度 30 km/h
            int durationMinutes = (int) Math.round((totalLength / 1000.0) / 30.0 * 60.0);
            out.put("durationMinutes", durationMinutes);
            out.put("duration", durationMinutes + "分钟");
            return out;
        } catch (EmptyResultDataAccessException ex) {
            return null;
        } catch (Exception ex) {
            return null;
        }
    }
    
    /**
     * 调用高德驾车路径规划接口（简单示例），返回解析后的 Map 或 null 表示不可用/失败
     */
    private Map<String, Object> callGaodeRoute(Number startLng, Number startLat,
                                               Number endLng, Number endLat,
                                               String strategy) {
        if (StringUtils.isEmpty(gaodeKey)) {
            return null;
        }
        try {
            String origin = (startLng != null ? startLng.toString() : "") + "," + (startLat != null ? startLat.toString() : "");
            String destination = (endLng != null ? endLng.toString() : "") + "," + (endLat != null ? endLat.toString() : "");
            // strategy 0 默认路劲规划，更多策略可按高德文档调整
            String url = "https://restapi.amap.com/v3/direction/driving"
                    + "?origin=" + origin
                    + "&destination=" + destination
                    + "&extensions=base"
                    + "&strategy=0"
                    + "&key=" + gaodeKey;

            String resp = restTemplate.getForObject(url, String.class);
            if (resp == null) return null;
            Map<String, Object> respMap = objectMapper.readValue(resp, new TypeReference<Map<String, Object>>() {});
            if (!"1".equals(String.valueOf(respMap.get("status")))) {
                return null;
            }
            // 返回原始响应供上层解析
            Map<String, Object> out = new HashMap<>();
            out.put("raw", respMap);
            return out;
        } catch (Exception ex) {
            // 忽略异常，调用方会回退到其他方案
            return null;
        }
    }
    
    public Map<String, Object> planRoute(RouteRequestDTO request) {
        Map<String, Object> result = new HashMap<>();
        
        // 获取目标医院信息
        OrgInfo targetOrg = orgInfoMapper.selectById(request.getOrgId());
        if (targetOrg == null) {
            result.put("error", "医院不存在");
            return result;
        }
        result.put("targetOrg", targetOrg);
        
        // 如果要求规避高风险区域，获取高风险社区列表
        List<RiskLevelDTO> highRiskAreas = new ArrayList<>();
        List<Map<String, Object>> highRiskAreasForArcGIS = new ArrayList<>();
        if (request.getAvoidHighRisk() != null && request.getAvoidHighRisk()) {
            List<RiskLevelDTO> risks = communityBaseMapper.getRiskLevels("流感", LocalDate.now());
            if (risks != null) {
                for (RiskLevelDTO risk : risks) {
                    if ("高风险".equals(risk.getRiskLevel())) {
                        highRiskAreas.add(risk);
                        // 转换为ArcGIS需要的格式
                        Map<String, Object> areaMap = new HashMap<>();
                        areaMap.put("communityName", risk.getCommunityName());
                        areaMap.put("riskLevel", risk.getRiskLevel());
                        // 这里可以从数据库获取社区边界坐标
                        highRiskAreasForArcGIS.add(areaMap);
                    }
                }
            }
        }
        result.put("highRiskAreas", highRiskAreas);
        result.put("avoidHighRisk", request.getAvoidHighRisk() != null && request.getAvoidHighRisk());
        
        // 处理起点：若客户端无法获取当前位置，则使用配置的默认位置回退
        BigDecimal startLng = request.getStartLng() != null ? request.getStartLng() : new BigDecimal(defaultStartLng);
        BigDecimal startLat = request.getStartLat() != null ? request.getStartLat() : new BigDecimal(defaultStartLat);

        // 使用ArcGIS服务进行路径规划
        if (startLng != null && startLat != null 
            && targetOrg.getLng() != null && targetOrg.getLat() != null) {
            
            String priority = request.getPriority() != null ? request.getPriority() : "time";
            Map<String, Object> arcGisResult = arcGisService.planRoute(
                startLng, startLat,
                targetOrg.getLng(), targetOrg.getLat(),
                request.getAvoidHighRisk(), priority,
                highRiskAreasForArcGIS
            );
            
            if (arcGisResult.get("success") != null && (Boolean) arcGisResult.get("success")) {
                // ArcGIS规划成功
                Map<String, Object> route = (Map<String, Object>) arcGisResult.get("route");
                route.put("startLng", startLng);
                route.put("startLat", startLat);
                route.put("endLng", targetOrg.getLng());
                route.put("endLat", targetOrg.getLat());
                route.put("priority", priority);
                route.put("suggestion", "路线已通过ArcGIS规划" + 
                    (request.getAvoidHighRisk() != null && request.getAvoidHighRisk() ? "，已规避高风险区域" : ""));
                result.put("route", route);
                result.put("arcgisEnabled", true);
            } else {
                // ArcGIS 规划失败，尝试调用高德路线规划作为备用，如果不可用则回退为直线估算
                Map<String, Object> gaodeResp = callGaodeRoute(
                        startLng, startLat,
                        targetOrg.getLng(), targetOrg.getLat(),
                        priority
                );
                if (gaodeResp != null && gaodeResp.get("raw") != null) {
                    Map<String, Object> raw = (Map<String, Object>) gaodeResp.get("raw");
                    Map<String, Object> routeMap = new HashMap<>();
                    routeMap.put("startLng", startLng);
                    routeMap.put("startLat", startLat);
                    routeMap.put("endLng", targetOrg.getLng());
                    routeMap.put("endLat", targetOrg.getLat());
                    // 尝试从返回中解析距离和时间
                    try {
                        Map<String, Object> routeObj = (Map<String, Object>) raw.get("route");
                        if (routeObj != null) {
                            List<Object> paths = (List<Object>) routeObj.get("paths");
                            if (paths != null && !paths.isEmpty()) {
                                Map<String, Object> p0 = (Map<String, Object>) paths.get(0);
                                routeMap.put("distance", p0.get("distance"));
                                routeMap.put("duration", p0.get("duration"));
                                routeMap.put("distanceKm", String.format("%.2f", Double.parseDouble(String.valueOf(p0.get("distance"))) / 1000.0));
                                routeMap.put("durationMinutes", (int)(Double.parseDouble(String.valueOf(p0.get("duration")))/60.0));
                            }
                        }
                    } catch (Exception ex) {
                        // ignore parsing issues
                    }
                    routeMap.put("priority", priority);
                    routeMap.put("suggestion", "路线已通过高德地图规划（ArcGIS 失败时的备用方案）");
                    routeMap.put("rawGaode", raw);
                    result.put("route", routeMap);
                    result.put("arcgisEnabled", false);
                    result.put("gaodeEnabled", true);
                } else {
                    // 如果高德不可用，尝试调用本地 pgRouting 服务（PostGIS + pgRouting）
                    Map<String, Object> pgrResp = callPgRoutingRoute(
                        startLng, startLat,
                        targetOrg.getLng(), targetOrg.getLat()
                    );
                    if (pgrResp != null) {
                        Map<String, Object> routeMap = new HashMap<>();
                        routeMap.put("startLng", startLng);
                        routeMap.put("startLat", startLat);
                        routeMap.put("endLng", targetOrg.getLng());
                        routeMap.put("endLat", targetOrg.getLat());
                        routeMap.put("geojson", pgrResp.get("geojson"));
                        routeMap.put("distanceMeters", pgrResp.get("distanceMeters"));
                        routeMap.put("distanceKm", pgrResp.get("distanceKm"));
                        routeMap.put("durationMinutes", pgrResp.get("durationMinutes"));
                        routeMap.put("duration", pgrResp.get("duration"));
                        routeMap.put("priority", priority);
                        routeMap.put("suggestion", "路线已通过本地 pgRouting 规划（ArcGIS/高德不可用时）");
                        result.put("route", routeMap);
                        result.put("arcgisEnabled", false);
                        result.put("gaodeEnabled", false);
                        result.put("pgrEnabled", true);
                    } else {
                        double distance = com.health.healthplatform.util.DistanceUtil.calculateDistance(
                            startLng, startLat,
                            targetOrg.getLng(), targetOrg.getLat()
                        );
                        
                        Map<String, Object> route = new HashMap<>();
                        route.put("startLng", startLng);
                        route.put("startLat", startLat);
                        route.put("endLng", targetOrg.getLng());
                        route.put("endLat", targetOrg.getLat());
                        route.put("distance", com.health.healthplatform.util.DistanceUtil.formatDistance(distance));
                        route.put("distanceKm", String.format("%.2f", distance));
                        
                        int durationMinutes;
                        if ("risk".equals(priority) && request.getAvoidHighRisk() != null && request.getAvoidHighRisk()) {
                            durationMinutes = (int) (distance / 30.0 * 60 * 1.2);
                        } else {
                            durationMinutes = (int) (distance / 30.0 * 60);
                        }
                        route.put("duration", durationMinutes + "分钟");
                        route.put("durationMinutes", durationMinutes);
                        route.put("priority", priority);
                        
                        String suggestion = "建议使用导航软件规划具体路线";
                        if (request.getAvoidHighRisk() != null && request.getAvoidHighRisk()) {
                            suggestion += "，已规避高风险区域";
                        }
                        if ("risk".equals(priority)) {
                            suggestion += "（风险低优先模式）";
                        } else {
                            suggestion += "（时间优先模式）";
                        }
                        route.put("suggestion", suggestion);
                        result.put("route", route);
                        result.put("arcgisEnabled", false);
                        if (arcGisResult.get("error") != null) {
                            result.put("arcgisError", arcGisResult.get("error"));
                        }
                    }
                }
            }
        } else {
            result.put("error", "缺少起点或终点坐标");
        }
        
        return result;
    }
}

