# 南昌"健康 e键查"便民服务平台

## 项目简介

这是一个基于Spring Boot + Vue3的健康便民服务平台，提供健康地图查询、风险提示、紧急求助、就医服务、健康助手和个人中心等功能。

## 技术栈

### 后端
- Spring Boot 2.7.0
- MyBatis Plus 3.5.2
- PostgreSQL + PostGIS
- Maven

### 前端
- Vue 3
- Element Plus
- Axios
- ECharts
- Vue Router

## 数据库配置

1. 创建PostgreSQL数据库
2. 执行提供的SQL文件：
   - 风险等级.txt (社区基础信息和病例数据)
   - 疾病sql.txt (知识卡片数据)
   - 卫生所.txt (社区卫生站数据)
   - 医院.txt (医院信息数据)

3. 修改 `src/main/resources/application.yml` 中的数据库连接信息

## 后端启动

1. 确保已安装JDK 1.8+ 和 Maven
2. 修改数据库配置
3. 运行：
```bash
mvn spring-boot:run
```

后端服务运行在 http://localhost:8080

## 前端启动

1. 进入frontend目录
2. 安装依赖：
```bash
npm install
```

3. 启动开发服务器：
```bash
npm run serve
```

前端服务运行在 http://localhost:3000

## 功能模块

1. **健康地图便民查询模块**
   - 周边医疗资源查询
   - 区域健康风险提示
   - 基础健康数据查看

2. **健康提示与风险告知**
   - 个人行程健康提醒
   - 高发疾病预警推送

3. **紧急求助服务**
   - 一键急救呼叫
   - 应急物资指引

4. **就医服务指引**
   - 就医预约入口
   - 就医路线规划

5. **个人健康助手**
   - 健康知识推送
   - 个人健康记录

6. **个人中心**
   - 账号与信息管理
   - 历史记录查询

## API接口文档

所有API接口前缀为 `/api`

### 健康地图
- GET `/api/health-map/nearby-resources` - 获取附近资源
- GET `/api/health-map/org/{orgId}` - 获取医院详情
- GET `/api/health-map/station/{stationId}` - 获取卫生站详情

### 风险提示
- GET `/api/risk/regional-risk` - 获取区域风险等级
- POST `/api/risk/check-itinerary` - 检查行程风险
- GET `/api/risk/itinerary/{userId}` - 获取用户行程记录

### 紧急求助
- POST `/api/emergency/call-120` - 紧急呼叫120
- GET `/api/emergency/nearby-pharmacies` - 查找附近药店

### 就医服务
- GET `/api/medical-service/hospitals` - 获取医院列表
- GET `/api/medical-service/hospital/{orgId}` - 获取医院详情
- POST `/api/medical-service/plan-route` - 路线规划

### 健康知识
- GET `/api/knowledge/list` - 获取知识卡片列表
- GET `/api/knowledge/{cardId}` - 获取知识卡片详情

### 用户管理
- POST `/api/user/register` - 用户注册
- POST `/api/user/login` - 用户登录
- GET `/api/user/{userId}` - 获取用户信息
- PUT `/api/user/update` - 更新用户信息

### 健康记录
- POST `/api/health-record/add` - 添加健康记录
- GET `/api/health-record/user/{userId}` - 获取用户健康记录

## 注意事项

1. 需要先创建数据库表结构（执行SQL文件）
2. 确保PostgreSQL已安装PostGIS扩展
3. 前端需要配置正确的API地址
4. 部分功能需要浏览器定位权限

## 开发说明

- 后端代码位于 `src/main/java/com/health/healthplatform`
- 前端代码位于 `frontend` 目录
- 数据库SQL文件位于项目根目录

## 许可证

MIT License

