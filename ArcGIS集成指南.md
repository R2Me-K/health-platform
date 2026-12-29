# ArcGIS 集成指南

## 📋 概述

本指南介绍如何在健康平台中集成 ArcGIS 功能，实现专业的 GIS 空间分析能力，包括缓冲区分析、路径规划等功能。

## 🎯 集成方案

系统提供了两种 ArcGIS 集成方案：

### 方案1：ArcGIS REST API（推荐）
- **优点**：无需安装 ArcGIS Server，通过 HTTP API 调用
- **适用场景**：使用 ArcGIS Online 或已有 ArcGIS Server
- **成本**：ArcGIS Online 有免费额度，ArcGIS Server 需要许可证

### 方案2：PostGIS + 高德地图 API（当前实现）
- **优点**：完全免费，使用现有 PostGIS 数据库
- **适用场景**：预算有限或已有 PostGIS 环境
- **成本**：免费

## 🚀 快速开始

### 1. 使用当前实现（PostGIS + 高德地图）

当前系统已经实现了基础的 GIS 功能，无需额外配置即可使用：

- **缓冲区分析**：使用 PostGIS 的 ST_Buffer 函数
- **路径规划**：使用高德地图 API（已配置 Key）

### 2. 集成 ArcGIS Server

如果需要使用 ArcGIS Server，按以下步骤配置：

#### 步骤1：配置 application.yml

```yaml
arcgis:
  server:
    url: http://your-arcgis-server:6080/arcgis
  online:
    token: your-arcgis-online-token
```

#### 步骤2：确保 ArcGIS Server 已启动

- 访问 `http://your-arcgis-server:6080/arcgis/rest/services`
- 确认可以看到服务列表

#### 步骤3：配置网络分析服务

ArcGIS Server 需要配置 Network Analysis Service：

1. 在 ArcGIS Server Manager 中发布网络数据集
2. 创建 Route Service
3. 服务 URL 格式：`http://server:6080/arcgis/rest/services/NetworkAnalysis/NAServer/Route`

## 📚 功能说明

### 1. 缓冲区分析

**功能描述**：在指定位置周围创建缓冲区，用于分析影响范围。

**API 接口**：
```
POST /api/arcgis/buffer
参数：
- lng: 中心点经度
- lat: 中心点纬度  
- radius: 缓冲区半径（米）
```

**使用示例**：
```javascript
// 前端调用
const response = await api.post('/api/arcgis/buffer', null, {
  params: {
    lng: 115.89,
    lat: 28.68,
    radius: 1000
  }
})
```

**返回数据**：
```json
{
  "code": 200,
  "message": "缓冲区分析成功",
  "data": {
    "method": "PostGIS",
    "center": {"lng": 115.89, "lat": 28.68},
    "radius": 1000,
    "boundaryPoints": [
      {"lat": 28.689, "lng": 115.89},
      ...
    ]
  }
}
```

### 2. 路径规划

**功能描述**：规划两点之间的最优路径，支持规避高风险区域和优先级选择。

**API 接口**：
```
POST /api/arcgis/route
参数：
- startLng: 起点经度
- startLat: 起点纬度
- endLng: 终点经度
- endLat: 终点纬度
- avoidHighRisk: 是否规避高风险区域（可选）
- priority: 优先级，time-时间优先，risk-风险低优先（可选）
```

**使用示例**：
```javascript
const response = await api.post('/api/arcgis/route', null, {
  params: {
    startLng: 115.89,
    startLat: 28.68,
    endLng: 115.90,
    endLat: 28.69,
    avoidHighRisk: true,
    priority: 'risk'
  }
})
```

**返回数据**：
```json
{
  "code": 200,
  "message": "路径规划成功",
  "data": {
    "success": true,
    "route": {
      "distance": "5.2公里",
      "duration": "15分钟",
      "distanceKm": "5.20",
      "durationMinutes": 15,
      "path": [[115.89, 28.68], [115.90, 28.69], ...]
    }
  }
}
```

### 3. 空间关系判断

**功能描述**：判断点是否在多边形内，用于风险区域判断。

**API 接口**：
```
POST /api/arcgis/point-in-polygon
参数：
- lng: 点经度
- lat: 点纬度
- polygonPoints: 多边形顶点列表
```

## 🔧 前端集成

### 在 HealthMap.vue 中使用

系统已经在 `HealthMap.vue` 中集成了 ArcGIS 分析功能：

```vue
<!-- ArcGIS分析面板 -->
<el-collapse-item title="ArcGIS分析" name="arcgis">
  <el-form :model="bufferForm">
    <el-form-item label="分析类型">
      <el-select v-model="bufferForm.analysisType">
        <el-option label="缓冲区分析" value="buffer"></el-option>
        <el-option label="路径规划" value="route"></el-option>
      </el-select>
    </el-form-item>
    <!-- ... -->
  </el-form>
</el-collapse-item>
```

### 调用 ArcGIS API

```javascript
// 缓冲区分析
const performBufferAnalysis = async () => {
  const position = await getCurrentPosition()
  const res = await api.post('/api/arcgis/buffer', null, {
    params: {
      lng: position.coords.longitude,
      lat: position.coords.latitude,
      radius: bufferForm.value.bufferRadius
    }
  })
  
  if (res.data.code === 200) {
    // 在地图上绘制缓冲区
    const boundaryPoints = res.data.data.boundaryPoints
    // 使用 Leaflet 绘制多边形
  }
}
```

## 🗄️ 数据库集成

### 使用 PostGIS 进行空间分析

如果使用 PostGIS，可以在 SQL 中直接进行空间分析：

```sql
-- 创建缓冲区
SELECT ST_Buffer(
  ST_SetSRID(ST_MakePoint(115.89, 28.68), 4326),
  1000  -- 1000米
) AS buffer_geom;

-- 判断点是否在多边形内
SELECT ST_Contains(
  polygon_geom,
  ST_SetSRID(ST_MakePoint(115.89, 28.68), 4326)
) AS is_inside;

-- 计算距离
SELECT ST_Distance(
  ST_SetSRID(ST_MakePoint(115.89, 28.68), 4326),
  ST_SetSRID(ST_MakePoint(115.90, 28.69), 4326)
) * 111320 AS distance_meters;  -- 转换为米
```

## 🔐 ArcGIS Online 配置

### 获取 Token

1. 访问 [ArcGIS Developer](https://developers.arcgis.com/)
2. 注册账号并创建应用
3. 获取 API Key 或 OAuth Token
4. 在 `application.yml` 中配置：

```yaml
arcgis:
  online:
    token: YOUR_TOKEN_HERE
```

### 使用 ArcGIS Online 服务

ArcGIS Online 提供了多种服务：

- **Route Service**: 路径规划
- **Geocoding Service**: 地理编码
- **Geometry Service**: 几何运算
- **Feature Service**: 要素服务

## 🛠️ 高级功能

### 1. 自定义网络数据集

如果需要使用自定义道路网络：

1. 在 ArcGIS Pro 中创建网络数据集
2. 发布到 ArcGIS Server
3. 在代码中指定网络数据集名称

### 2. 多路径规划

可以规划多条路径供用户选择：

```java
// 在 ArcGisService 中添加
public List<Map<String, Object>> planMultipleRoutes(...) {
    // 返回多条路径
}
```

### 3. 实时交通

集成实时交通数据：

```java
// 使用 ArcGIS Traffic Service
params.put("useTraffic", true);
params.put("timeOfDay", new Date());
```

## 📝 注意事项

1. **坐标系**：确保所有坐标使用相同的坐标系（建议 WGS84/EPSG:4326）
2. **性能**：大量空间分析可能影响性能，建议使用缓存
3. **许可证**：ArcGIS Server 需要有效许可证
4. **网络**：确保服务器可以访问 ArcGIS Server 或 ArcGIS Online

## 🐛 故障排除

### 问题1：ArcGIS Server 连接失败

**解决方案**：
- 检查服务器地址和端口
- 确认防火墙规则
- 验证服务是否正常运行

### 问题2：路径规划返回空结果

**解决方案**：
- 检查起点和终点是否在路网范围内
- 确认网络数据集已正确发布
- 检查坐标系统是否匹配

### 问题3：缓冲区分析结果不准确

**解决方案**：
- 确认 PostGIS 扩展已安装
- 检查坐标系统设置
- 验证缓冲区半径单位（米 vs 度）

## 📖 参考资源

- [ArcGIS REST API 文档](https://developers.arcgis.com/rest/)
- [PostGIS 文档](https://postgis.net/documentation/)
- [高德地图 API](https://lbs.amap.com/api/webservice/summary)
- [Leaflet 文档](https://leafletjs.com/)

## 🔄 更新日志

**v1.0.0** (当前版本)
- ✅ 基础缓冲区分析功能
- ✅ 路径规划功能（支持规避高风险区域）
- ✅ PostGIS 集成
- ✅ 高德地图 API 集成
- ✅ ArcGIS REST API 支持（可选）

---

**提示**：当前系统默认使用 PostGIS + 高德地图方案，无需额外配置即可使用。如需使用 ArcGIS Server，请按照本指南进行配置。

