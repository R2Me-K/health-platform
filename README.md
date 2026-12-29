# 南昌"健康 e键查"便民服务平台

## 项目简介

南昌"健康 e键查"便民服务平台是一个综合性的健康服务系统，提供健康地图查询、风险提示、紧急求助、就医服务指引、个人健康助手等功能。

## 技术栈

- **后端框架**: Spring Boot 2.7.18
- **数据库**: PostgreSQL (支持PostGIS扩展)
- **ORM框架**: MyBatis-Plus 3.5.5
- **工具类**: Hutool 5.8.22
- **API文档**: Swagger 2.9.2
- **Java版本**: 11

## 功能模块

### 1. 健康地图便民查询模块
- 周边医疗资源查询（医院、社区卫生服务中心）
- 区域健康风险提示（地图标注当前区域健康风险等级）
- 基础健康数据查看

### 2. 健康提示与风险告知
- 个人行程健康提醒
- 高发疾病预警推送

### 3. 紧急求助服务
- 一键急救呼叫（120）
- 应急物资指引（附近药店）

### 4. 就医服务指引
- 就医预约入口
- 就医路线规划（规避高风险区域）

### 5. 个人健康助手
- 健康知识推送（根据区域高发疾病）
- 个人健康记录

### 6. 个人中心
- 账号与信息管理（注册/登录）
- 历史记录查询

## 数据库设计

### 核心表结构

1. **community_base** - 社区基础信息表
2. **community_disease_cases** - 社区传染病病例表
3. **knowledge_cards** - 疾病知识卡片表
4. **community_health_station** - 社区卫生站表
5. **org_info** - 医疗机构基础信息表
6. **org_equipment** - 医疗机构设备表
7. **org_special_clinic** - 医疗机构特色专科表
8. **users** - 用户表
9. **user_itinerary** - 用户行程表
10. **health_records** - 健康记录表

## API接口

### 健康地图
- `GET /api/health-map/nearby-resources` - 获取附近医疗资源
- `GET /api/health-map/org/{orgId}` - 获取医院详情
- `GET /api/health-map/org/{orgId}/detail` - 获取医院详细信息（含设备和专科）

### 风险提示
- `GET /api/risk/regional-risk` - 获取区域风险等级
- `POST /api/risk/check-itinerary` - 检查行程风险
- `GET /api/risk/itinerary/{userId}` - 获取用户行程记录

### 紧急求助
- `POST /api/emergency/call-120` - 紧急呼叫120
- `GET /api/emergency/nearby-pharmacies` - 查找附近药店

### 就医服务
- `GET /api/medical-service/hospitals` - 获取医院列表
- `GET /api/medical-service/hospital/{orgId}` - 获取医院详情
- `POST /api/medical-service/plan-route` - 规划就医路线

### 健康知识
- `GET /api/knowledge/list` - 获取知识卡片列表
- `GET /api/knowledge/{cardId}` - 获取知识卡片详情
- `GET /api/knowledge/regional/{districtName}` - 根据区域获取知识
- `GET /api/knowledge/seasonal` - 获取季节性知识

### 个人健康助手
- `GET /api/health-assistant/knowledge/push` - 获取健康知识推送
- `GET /api/health-assistant/records/{userId}` - 获取个人健康记录
- `POST /api/health-assistant/records/add` - 添加健康记录

### 用户管理
- `POST /api/user/register` - 用户注册
- `POST /api/user/login` - 用户登录
- `GET /api/user/{userId}` - 获取用户信息
- `PUT /api/user/update` - 更新用户信息

## 配置说明

### application.yml

```yaml
server:
  port: 8081

spring:
  datasource:
    driver-class-name: org.postgresql.Driver
    url: jdbc:postgresql://localhost:5432/health_platform
    username: postgres
    password: your_password
```

## 启动步骤

1. 创建PostgreSQL数据库并执行SQL脚本
2. 修改`application.yml`中的数据库配置
3. 运行`HealthPlaformApplication`主类
4. 访问Swagger文档: `http://localhost:8081/swagger-ui.html`

## 数据库初始化

请按照以下顺序执行SQL脚本：
1. `风险等级.txt` - 创建社区和病例表
2. `疾病sql.txt` - 创建知识卡片表
3. `卫生所.txt` - 创建卫生站表
4. `医院.txt` - 创建医院相关表

## 注意事项

1. 确保PostgreSQL已安装PostGIS扩展
2. 密码加密使用MD5加盐方式（生产环境建议使用BCrypt）
3. 路线规划功能需要集成第三方地图API（如高德地图、百度地图）
4. 紧急呼叫功能需要集成实际的电话服务

## 开发计划

- [x] 基础框架搭建
- [x] 数据库设计和实体类
- [x] Mapper接口和Service层
- [x] Controller层API接口
- [x] 工具类和异常处理
- [ ] 前端界面开发
- [ ] 第三方服务集成（地图API、短信服务等）
- [ ] 单元测试
- [ ] 性能优化

## 作者

健康平台开发团队

## 许可证

MIT License

