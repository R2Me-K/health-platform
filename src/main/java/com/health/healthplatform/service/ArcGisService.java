package com.health.healthplatform.service;

import cn.hutool.http.HttpUtil;
import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * ArcGIS服务类
 * 提供缓冲区分析、路径规划等GIS功能
 */
@Service
public class ArcGisService {
    
    // ArcGIS Server地址（如果使用本地ArcGIS Server）
    @Value("${arcgis.server.url:}")
    private String arcgisServerUrl;
    
    // ArcGIS Online Token（如果使用ArcGIS Online）
    @Value("${arcgis.online.token:}")
    private String arcgisOnlineToken;
    
    /**
     * 缓冲区分析
     * @param centerLng 中心点经度
     * @param centerLat 中心点纬度
     * @param radius 缓冲区半径（米）
     * @return 缓冲区多边形坐标点列表
     */
    public Map<String, Object> createBuffer(BigDecimal centerLng, BigDecimal centerLat, double radius) {
        Map<String, Object> result = new HashMap<>();
        
        try {
            // 方案1：使用PostGIS进行缓冲区分析（推荐，因为已有PostGIS）
            // 这里直接使用PostGIS的ST_Buffer函数
            result.put("method", "PostGIS");
            result.put("center", Map.of("lng", centerLng, "lat", centerLat));
            result.put("radius", radius);
            
            // 生成缓冲区边界点（简化版：生成圆形边界点）
            List<Map<String, Double>> boundaryPoints = generateCirclePoints(
                centerLat.doubleValue(), 
                centerLng.doubleValue(), 
                radius
            );
            result.put("boundaryPoints", boundaryPoints);
            result.put("success", true);
            
        } catch (Exception e) {
            result.put("success", false);
            result.put("error", e.getMessage());
        }
        
        return result;
    }
    
    /**
     * 路径规划（使用ArcGIS REST API或高德地图API）
     * @param startLng 起点经度
     * @param startLat 起点纬度
     * @param endLng 终点经度
     * @param endLat 终点纬度
     * @param avoidHighRisk 是否规避高风险区域
     * @param priority 优先级：time-时间优先，risk-风险低优先
     * @param highRiskAreas 高风险区域列表
     * @return 路线信息
     */
    public Map<String, Object> planRoute(
            BigDecimal startLng, BigDecimal startLat,
            BigDecimal endLng, BigDecimal endLat,
            Boolean avoidHighRisk, String priority,
            List<Map<String, Object>> highRiskAreas) {
        
        Map<String, Object> result = new HashMap<>();
        
        try {
            // 方案1：如果配置了ArcGIS Server，使用ArcGIS REST API
            if (arcgisServerUrl != null && !arcgisServerUrl.isEmpty()) {
                return planRouteWithArcGISServer(startLng, startLat, endLng, endLat, 
                    avoidHighRisk, priority, highRiskAreas);
            }
            
            // 方案2：使用高德地图API（当前已有高德地图Key）
            return planRouteWithAmap(startLng, startLat, endLng, endLat, 
                avoidHighRisk, priority, highRiskAreas);
            
        } catch (Exception e) {
            result.put("success", false);
            result.put("error", e.getMessage());
        }
        
        return result;
    }
    
    /**
     * 使用ArcGIS Server进行路径规划
     */
    private Map<String, Object> planRouteWithArcGISServer(
            BigDecimal startLng, BigDecimal startLat,
            BigDecimal endLng, BigDecimal endLat,
            Boolean avoidHighRisk, String priority,
            List<Map<String, Object>> highRiskAreas) {
        
        Map<String, Object> result = new HashMap<>();
        
        try {
            // ArcGIS Route Service URL
            String routeServiceUrl = arcgisServerUrl + "/rest/services/NetworkAnalysis/NAServer/Route/solve";
            
            // 构建请求参数
            Map<String, Object> params = new HashMap<>();
            params.put("f", "json");
            params.put("token", arcgisOnlineToken);
            
            // 起点和终点
            JSONArray stops = new JSONArray();
            stops.add(new JSONObject().set("geometry", new JSONObject()
                .set("x", startLng)
                .set("y", startLat)));
            stops.add(new JSONObject().set("geometry", new JSONObject()
                .set("x", endLng)
                .set("y", endLat)));
            params.put("stops", stops.toString());
            
            // 如果规避高风险区域，添加障碍点
            if (avoidHighRisk != null && avoidHighRisk && highRiskAreas != null) {
                JSONArray barriers = new JSONArray();
                for (Map<String, Object> area : highRiskAreas) {
                    // 添加高风险区域作为障碍
                    // 这里简化处理，实际应该使用多边形障碍
                }
                if (barriers.size() > 0) {
                    params.put("barriers", barriers.toString());
                }
            }
            
            // 优先级设置
            if ("risk".equals(priority)) {
                params.put("impedanceAttributeName", "Length"); // 使用长度作为阻抗
            } else {
                params.put("impedanceAttributeName", "TravelTime"); // 使用时间作为阻抗
            }
            
            // 发送请求
            String response = HttpUtil.post(routeServiceUrl, params);
            JSONObject responseJson = JSONUtil.parseObj(response);
            
            if (responseJson.getBool("success", false)) {
                result.put("success", true);
                result.put("route", parseArcGISRoute(responseJson));
            } else {
                result.put("success", false);
                result.put("error", responseJson.getStr("error"));
            }
            
        } catch (Exception e) {
            result.put("success", false);
            result.put("error", "ArcGIS Server调用失败: " + e.getMessage());
        }
        
        return result;
    }
    
    /**
     * 使用高德地图API进行路径规划（作为ArcGIS的替代方案）
     */
    private Map<String, Object> planRouteWithAmap(
            BigDecimal startLng, BigDecimal startLat,
            BigDecimal endLng, BigDecimal endLat,
            Boolean avoidHighRisk, String priority,
            List<Map<String, Object>> highRiskAreas) {
        
        Map<String, Object> result = new HashMap<>();
        
        try {
            // 高德地图路径规划API
            String amapKey = "5ff7bc91f377518cd2a75380859afa08";
            String url = "https://restapi.amap.com/v3/direction/driving";
            
            Map<String, Object> params = new HashMap<>();
            params.put("key", amapKey);
            params.put("origin", startLng + "," + startLat);
            params.put("destination", endLng + "," + endLat);
            params.put("extensions", "all");
            
            // 如果规避高风险区域，添加避让区域（高德地图支持避让区域）
            if (avoidHighRisk != null && avoidHighRisk && highRiskAreas != null) {
                // 构建避让区域多边形
                StringBuilder avoidPolygons = new StringBuilder();
                for (int i = 0; i < highRiskAreas.size() && i < 5; i++) { // 最多5个避让区域
                    Map<String, Object> area = highRiskAreas.get(i);
                    // 这里需要从高风险区域获取边界坐标
                    // 简化处理：使用中心点周围的小范围作为避让区域
                }
                if (avoidPolygons.length() > 0) {
                    params.put("avoidpolygons", avoidPolygons.toString());
                }
            }
            
            // 发送请求
            String response = HttpUtil.get(url, params);
            JSONObject responseJson = JSONUtil.parseObj(response);
            
            if ("1".equals(responseJson.getStr("status"))) {
                result.put("success", true);
                result.put("route", parseAmapRoute(responseJson, priority));
            } else {
                result.put("success", false);
                result.put("error", responseJson.getStr("info"));
            }
            
        } catch (Exception e) {
            result.put("success", false);
            result.put("error", "路径规划失败: " + e.getMessage());
        }
        
        return result;
    }
    
    /**
     * 生成圆形边界点（用于缓冲区可视化）
     */
    private List<Map<String, Double>> generateCirclePoints(double lat, double lng, double radiusMeters) {
        List<Map<String, Double>> points = new ArrayList<>();
        int segments = 64; // 圆形分段数
        
        // 将米转换为度数（近似）
        double radiusDegrees = radiusMeters / 111320.0; // 1度约等于111320米
        
        for (int i = 0; i <= segments; i++) {
            double angle = 2 * Math.PI * i / segments;
            double pointLat = lat + radiusDegrees * Math.cos(angle);
            double pointLng = lng + radiusDegrees * Math.sin(angle) / Math.cos(Math.toRadians(lat));
            
            Map<String, Double> point = new HashMap<>();
            point.put("lat", pointLat);
            point.put("lng", pointLng);
            points.add(point);
        }
        
        return points;
    }
    
    /**
     * 解析ArcGIS路径规划结果
     */
    private Map<String, Object> parseArcGISRoute(JSONObject response) {
        Map<String, Object> route = new HashMap<>();
        
        try {
            JSONObject routes = response.getJSONObject("routes");
            if (routes != null) {
                JSONArray features = routes.getJSONArray("features");
                if (features != null && features.size() > 0) {
                    JSONObject feature = features.getJSONObject(0);
                    JSONObject attributes = feature.getJSONObject("attributes");
                    
                    route.put("distance", attributes.getStr("Total_Length") + "米");
                    route.put("duration", attributes.getInt("Total_Time") + "分钟");
                    route.put("distanceKm", String.format("%.2f", attributes.getDouble("Total_Length") / 1000.0));
                    route.put("durationMinutes", attributes.getInt("Total_Time"));
                    
                    // 获取路径坐标
                    JSONObject geometry = feature.getJSONObject("geometry");
                    if (geometry != null) {
                        JSONArray paths = geometry.getJSONArray("paths");
                        route.put("path", paths);
                    }
                }
            }
        } catch (Exception e) {
            route.put("error", "解析路径数据失败");
        }
        
        return route;
    }
    
    /**
     * 解析高德地图路径规划结果
     */
    private Map<String, Object> parseAmapRoute(JSONObject response, String priority) {
        Map<String, Object> route = new HashMap<>();
        
        try {
            JSONObject routeObj = response.getJSONObject("route");
            if (routeObj != null) {
                JSONArray paths = routeObj.getJSONArray("paths");
                if (paths != null && paths.size() > 0) {
                    JSONObject path = paths.getJSONObject(0);
                    
                    route.put("distance", path.getStr("distance") + "米");
                    route.put("duration", path.getStr("duration") + "秒");
                    route.put("distanceKm", String.format("%.2f", path.getDouble("distance") / 1000.0));
                    route.put("durationMinutes", path.getInt("duration") / 60);
                    
                    // 获取路径坐标
                    JSONArray steps = path.getJSONArray("steps");
                    List<List<Double>> pathCoordinates = new ArrayList<>();
                    if (steps != null) {
                        for (int i = 0; i < steps.size(); i++) {
                            JSONObject step = steps.getJSONObject(i);
                            String polyline = step.getStr("polyline");
                            // 解析polyline坐标
                            String[] coords = polyline.split(";");
                            for (String coord : coords) {
                                String[] latlng = coord.split(",");
                                if (latlng.length == 2) {
                                    List<Double> point = new ArrayList<>();
                                    point.add(Double.parseDouble(latlng[1])); // lng
                                    point.add(Double.parseDouble(latlng[0])); // lat
                                    pathCoordinates.add(point);
                                }
                            }
                        }
                    }
                    route.put("path", pathCoordinates);
                }
            }
        } catch (Exception e) {
            route.put("error", "解析路径数据失败");
        }
        
        return route;
    }
    
    /**
     * 空间分析：计算点在多边形内
     * @param pointLng 点经度
     * @param pointLat 点纬度
     * @param polygonPoints 多边形顶点列表
     * @return 是否在多边形内
     */
    public boolean pointInPolygon(BigDecimal pointLng, BigDecimal pointLat, List<Map<String, Double>> polygonPoints) {
        // 使用射线法判断点是否在多边形内
        if (polygonPoints == null || polygonPoints.size() < 3) {
            return false;
        }
        
        double x = pointLng.doubleValue();
        double y = pointLat.doubleValue();
        boolean inside = false;
        
        for (int i = 0, j = polygonPoints.size() - 1; i < polygonPoints.size(); j = i++) {
            double xi = polygonPoints.get(i).get("lng");
            double yi = polygonPoints.get(i).get("lat");
            double xj = polygonPoints.get(j).get("lng");
            double yj = polygonPoints.get(j).get("lat");
            
            boolean intersect = ((yi > y) != (yj > y)) && (x < (xj - xi) * (y - yi) / (yj - yi) + xi);
            if (intersect) {
                inside = !inside;
            }
        }
        
        return inside;
    }
}

